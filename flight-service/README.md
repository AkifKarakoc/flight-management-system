# flight-service

Uçuş ve rota yönetimi, Excel içe/dışa aktarma servisi. Port: **8082**.

Genel mimari, roller ve kurulum için [kök README](../README.md)'ye bak.

## Sorumluluklar
- **Uçuşlar:** Oluşturma, güncelleme, durum değiştirme, silme, tarih/durum/aralık sorguları.
- **Rotalar:** Doğrudan ve aktarmalı rotalar (ara havalimanları JSON olarak saklanır), arama, iki havalimanı arasındaki rotalar, popüler rotalar.
- **Excel:** Uçuşları `.xlsx` olarak içe/dışa aktarma, önizleme (doğrulama) ve şablon üretimi. Import, kullanıcı dostu olması için iç ID'ler yerine IATA kodları ve tescil numaralarını kullanır.
- **Doğrulama:** Uçuş/rota işlemlerinde havayolu, uçak ve havalimanlarını reference-service'ten doğrular.
- **Olaylar:** Uçuş ve rota olaylarını `flight.events` topic'ine yayınlar, `reference.events` topic'ini dinleyip önbelleği temizler.

## Endpoint özeti
Ayrıntılı ve güncel liste için Swagger UI: http://localhost:8082/swagger-ui.html

| Yol | Açıklama | Yetki |
|---|---|---|
| `/api/v1/flights` | Uçuş CRUD, `PATCH /{id}/status` ile durum değiştirme, `/date/{date}`, `/date-range`, `/status/{status}`, `/exists`, önbellek ısıtma | Yazma: `ADMIN`, `OPERATOR` |
| `/api/v1/routes` | Rota CRUD, `/search`, `/between-airports`, `/direct`, `/connecting`, `/popular`, `/exists`, önbellek ısıtma | Yazma: `ADMIN`, `OPERATOR` |
| `/api/v1/excel` | `POST /preview/flights`, `POST /import/flights`, `GET /export/flights`, `GET /template/flights` | Import ve önizleme: `ADMIN`, `OPERATOR` |

Okuma endpoint'leri giriş yapmış herkese açıktır (`VIEWER` dahil).

## İş kuralları
- Geçmiş tarihli uçuş oluşturulamaz veya güncellenemez (`Flight date cannot be in the past`).
- **Durum geçişleri** (`FlightStatus.canTransitionTo`):

| Mevcut | Gidilebilecek |
|---|---|
| `SCHEDULED` | `DELAYED`, `DEPARTED`, `CANCELLED` |
| `DELAYED` | `SCHEDULED`, `DEPARTED`, `CANCELLED` |
| `DEPARTED` | `EN_ROUTE`, `ARRIVED` |
| `EN_ROUTE` | `ARRIVED` |
| `ARRIVED`, `CANCELLED` | (son durum) |

## Çalıştırma
Kök README'deki `dev.ps1` ile veya elle:
```bash
# .env değişkenleri ortamda olmalı (JWT_SECRET, SERVICE_PASSWORD, ...), reference-service ayakta olmalı
./mvnw spring-boot:run
```
Testler:
```bash
./mvnw test
```
`FlightServiceApplicationTests.contextLoads` çalışan bir MySQL gerektirir.

## Yapılandırma

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | `root`, zorunlu | MySQL kullanıcısı. Bağlantı adresi yerelde `jdbc:mysql://localhost:3307/fms_flight` olarak sabittir, değiştirmek için `SPRING_DATASOURCE_URL` ver (Docker bunu böyle yapar). |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | `localhost`, `6379`, boş | Redis (db 1) |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka |
| `JWT_SECRET` | zorunlu | reference-service ile aynı olmalı |
| `REFERENCE_SERVICE_URL` | `http://localhost:8081/api/v1` | reference-service adresi |
| `SERVICE_USERNAME`, `SERVICE_PASSWORD` | `flight-service-user`, zorunlu | reference-service'e Basic Auth bilgileri |

## reference-service ile iletişim
`ReferenceServiceClient` reference-service'i REST ile çağırır ve sonuçları Redis'te önbelleğe alır.
- **Retry:** en fazla 3 deneme, 300 ms'den başlayıp iki katına çıkan bekleme.
- **Devre kesici:** son 10 çağrının en az 5'i değerlendirilir, hata oranı %50'yi aşarsa devre 15 sn açılır. Açıkken istekler `503` döner.
- Sadece ağ/5xx hataları sayılır. `404` normal bir sonuçtur, retry edilmez ve hata sayılmaz.
- Ayarlar `application.yml` → `resilience4j` altındadır.

## Önbellek
İki ayrı mekanizma vardır, ikisi de `CacheConfig` içinde tanımlıdır. TTL'ler `application.yml` → `cache.redis.ttl` altında saniye cinsindendir.

| Ne | Nasıl | TTL |
|---|---|---|
| Uçuş listeleri (`flights_v2`) | `@Cacheable`, JDK serileştirme | 1800 sn |
| Rotalar (`routes_v2`) | `@Cacheable`, JDK serileştirme | 7200 sn |
| reference-service'ten gelen havayolu/havalimanı/uçak (`flight-service:*`) | `RedisTemplate`, JSON | 7200 sn |

**Geçersiz kılma:** Uçuş ve rota yazma işlemleri kendi önbelleklerini temizler. reference-service'te bir kayıt değişince gelen Kafka olayı ilgili referans girdisini siler, ayrıca `flights_v2`'yi (havalimanı değişikliklerinde `routes_v2`'yi de) temizler, çünkü bu yanıtlar referans veriyi gömülü taşır.

## Kafka
- **Dinler:** `reference.events` (grup `flight-service-group`, 3 tüketici thread, manuel onay).
- **Yayınlar:** `flight.events` (`FLIGHT_CREATED`, `FLIGHT_UPDATED`, `FLIGHT_STATUS_CHANGED`, `FLIGHT_DELETED`, rota olayları). Olaylar veritabanı işlemi commit edildikten sonra gönderilir. Şu an projede bu topic'i tüketen bir servis yoktur.

## Veritabanı
Şema `fms_flight`; tablolar: `routes`, `flights`. Liquibase changelog'ları `src/main/resources/db/changelog/` altındadır.

## Güvenlik
JWT ile korunur. Token reference-service tarafından üretilir, bu servis aynı `JWT_SECRET` ile doğrular ve rolü token'dan okur. `SUPER_ADMIN`, rol hiyerarşisi sayesinde `ADMIN` yetkilerine sahiptir. Açık uçlar: `/actuator/health`, Swagger.
