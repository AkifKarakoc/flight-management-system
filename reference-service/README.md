# reference-service

Kimlik doğrulama, kullanıcı yönetimi ve referans veri (havayolu, havalimanı, uçak) servisi. Port: **8081**.

Genel mimari, roller ve kurulum için [kök README](../README.md)'ye bak.

## Sorumluluklar
- **Kimlik doğrulama:** Kullanıcı adı/şifre ile giriş, JWT üretimi (24 saat geçerli), token doğrulama ve yenileme.
- **Kullanıcı yönetimi:** Yalnızca `SUPER_ADMIN` erişebilir.
- **Referans veri:** Havayolu, havalimanı ve uçak kayıtlarının CRUD işlemleri. Yazma işlemleri `ADMIN` gerektirir, okuma işlemleri giriş yapmış herkese açıktır.
- **Olay yayını:** Referans veri değişikliklerini `reference.events` topic'ine yayınlar. flight-service bu olaylarla kendi önbelleğini temizler.

## Endpoint özeti
Ayrıntılı ve güncel liste için Swagger UI: http://localhost:8081/swagger-ui.html

| Yol | Açıklama | Yetki |
|---|---|---|
| `POST /api/v1/auth/login`, `/validate`, `/refresh` | Giriş, token doğrulama, token yenileme | Herkese açık |
| `/api/v1/users` | Kullanıcı CRUD, role/aktiflik filtreleri, deaktive etme | `SUPER_ADMIN` |
| `/api/v1/airlines` | Havayolu CRUD, IATA ile getirme, arama/filtre, dropdown, deaktive etme | Yazma: `ADMIN` |
| `/api/v1/airports` | Havalimanı CRUD, IATA ile getirme, arama/filtre, deaktive etme | Yazma: `ADMIN` |
| `/api/v1/aircraft` | Uçak CRUD, tescil numarası/model/havayolu ile listeleme, dropdown, deaktive etme | Yazma: `ADMIN` |

## Kullanıcı yönetimi kuralları
- `SUPER_ADMIN` rolü açılışta `DataInitializer` tarafından oluşturulur (`superadmin` kullanıcısı). Sistemde bu rolde kullanıcı yoksa ve `SUPERADMIN_PASSWORD` tanımlı değilse servis başlamaz.
- Bu kullanıcı güncellenemez, deaktive edilemez, silinemez. `SUPER_ADMIN` rolü API üzerinden başka birine atanamaz.
- Kayıt (register) endpoint'i yoktur.
- Açılışta ayrıca `operator`, `viewer` ve flight-service'in kullandığı `flight-service-user` hesapları oluşturulur (şifresi tanımlıysa).

## Çalıştırma
Kök README'deki `dev.ps1` ile veya elle:
```bash
# .env değişkenleri ortamda olmalı (JWT_SECRET, DB_PASSWORD, SUPERADMIN_PASSWORD, ...)
./mvnw spring-boot:run
```
Testler:
```bash
./mvnw test
```
`ReferenceServiceApplicationTests.contextLoads` çalışan bir MySQL gerektirir.

## Yapılandırma
`application.yml` (yerel) ve `application-docker.yml` (Docker profili) içindeki ortam değişkenleri:

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | `localhost`, `3307`, `fms_reference`, `root`, zorunlu | MySQL bağlantısı |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | `localhost`, `6379`, boş | Redis (db 0) |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka |
| `JWT_SECRET` | zorunlu | flight-service ile aynı olmalı |
| `SERVER_PORT` | `8081` | |
| `SUPERADMIN_PASSWORD`, `SERVICE_PASSWORD`, `OPERATOR_PASSWORD`, `VIEWER_PASSWORD` | boş | Açılışta oluşturulacak hesapların şifreleri |

## Veritabanı
Şema `fms_reference`; tablolar: `airlines`, `airports`, `aircraft`, `users`. Liquibase changelog'ları `src/main/resources/db/changelog/v1.0/` altındadır (`006` `SUPER_ADMIN` rolünü ekler ve mevcut `superadmin` kaydını bu role çevirir, `007` Türkiye ağırlıklı demo havalimanı, havayolu ve uçak verisini yükler; `INSERT IGNORE` kullandığı için mevcut kayıtları bozmaz).

## Önbellek
Referans veri okumaları Redis'te önbelleğe alınır (`@Cacheable`, `*_v2` önbellek adları). Yazma işlemleri ilgili girdileri temizler.

## Güvenlik
- Durumsuz (stateless) JWT. Erişim reddi ve kimlik doğrulama hataları JSON olarak `403` / `401` döner.
- flight-service, servisler arası çağrılarda `flight-service-user` hesabıyla HTTP Basic kullanır.
- Açık uçlar: `/api/v1/auth/**`, `/actuator/health`, `/actuator/info`, Swagger.
