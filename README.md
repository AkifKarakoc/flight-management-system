# Flight Management System (FMS)

Uçuş, rota ve referans verilerini (havayolu, havalimanı, uçak) yöneten mikroservis tabanlı bir uçuş yönetim sistemi.
Backend Spring Boot 3 (Java 17), frontend Vue 3 + TypeScript, altyapı Docker ile çalışır.

## Mimari

```
                    ┌──────────────┐
   Tarayıcı ──────▶ │   frontend   │  Vue 3 + nginx (:80) / Vite (:5173)
                    └──────┬───────┘
          /api/v1/auth, users,   │   /api/v1/flights, routes, excel
          airports, airlines,    │
          aircraft               │
             ┌───────────────────┴──────────────────┐
             ▼                                      ▼
   ┌───────────────────┐   REST (Basic Auth)  ┌────────────────┐
   │ reference-service │ ◀─────────────────── │ flight-service │
   │      :8081        │                      │     :8082      │
   └────┬───────┬──────┘   Kafka olayları     └───┬───────┬────┘
        │       │  ───── reference.events ────▶   │       │
        │       │                                 │       └─▶ flight.events (yayın)
        ▼       ▼                                 ▼
  MySQL fms_reference   Redis db0        MySQL fms_flight   Redis db1
```

| Bileşen | Sorumluluk | Port |
|---|---|---|
| [reference-service](reference-service/README.md) | Kimlik doğrulama (JWT), kullanıcı yönetimi, havayolu/havalimanı/uçak verisi | 8081 |
| [flight-service](flight-service/README.md) | Uçuşlar, rotalar, Excel içe/dışa aktarma | 8082 |
| [frontend](frontend/README.md) | Kullanıcı arayüzü | 80 (Docker), 5173 (geliştirme) |
| MySQL | İki servis için ayrı şemalar (`fms_reference`, `fms_flight`) | 3307 (host) |
| Redis | Önbellek (reference-service db 0, flight-service db 1) | 6379 |
| Kafka + Zookeeper | Servisler arası olaylar | 9092, 2181 |
| Kafka UI | Topic ve mesaj izleme | 8080 |

### Servisler arası iletişim
- **Senkron:** flight-service, uçuş doğrularken reference-service'i REST ile çağırır. Kimlik doğrulaması `flight-service-user` hesabıyla HTTP Basic'tir. Çağrılar Resilience4j ile korunur: 3 deneme (artan bekleme) ve devre kesici. Devre açıkken flight-service `503` döner.
- **Asenkron:** reference-service veri değişikliklerini `reference.events` topic'ine yayınlar. flight-service bu olayları dinleyip ilgili önbellek girdilerini temizler. flight-service ayrıca `flight.events` topic'ine uçuş olayları yayınlar (şu an projede bunu tüketen bir servis yok).
- **Kimlik:** Kullanıcı reference-service'e giriş yapar ve JWT alır. İki servis aynı `JWT_SECRET` ile token'ı doğrular.

## Roller

| Rol | Yetki |
|---|---|
| `SUPER_ADMIN` | ADMIN'in tüm yetkileri + **kullanıcı yönetimi**. Açılışta bir kez oluşturulur, API üzerinden atanamaz; değiştirilemez, deaktive edilemez, silinemez. |
| `ADMIN` | Referans veri (havayolu, havalimanı, uçak) ve uçuş/rota işlemleri. Kullanıcı yönetemez. |
| `OPERATOR` | Uçuş, rota ve Excel işlemleri. Referans veriyi sadece okur. |
| `VIEWER` | Sadece görüntüleme. |

Kayıt (register) ekranı yoktur, kullanıcıları yalnızca `SUPER_ADMIN` oluşturur. Rol hiyerarşisi (`SUPER_ADMIN > ADMIN`) iki serviste de tanımlıdır.

Açılışta oluşturulan kullanıcılar (şifreleri `.env`'den gelir): `superadmin` (SUPER_ADMIN), `operator` (OPERATOR), `viewer` (VIEWER) ve servisler arası çağrı için `flight-service-user` (VIEWER). ADMIN kullanıcılarını süper admin arayüzden oluşturur.

## Hızlı başlangıç

### Ön koşullar
Java 17, Node.js 20.19+ veya 22.12+, Docker.

### 1. Ortam değişkenleri
```bash
cp .env.example .env
```
`.env` içindeki değerleri doldur:

| Değişken | Açıklama |
|---|---|
| `DB_PASSWORD` | MySQL root şifresi |
| `JWT_SECRET` | JWT imza anahtarı (iki servis aynı değeri kullanır, uzun ve rastgele olmalı) |
| `SERVICE_PASSWORD` | `flight-service-user` şifresi (flight-service bununla reference-service'e bağlanır) |
| `SUPERADMIN_PASSWORD` | `superadmin` şifresi. Boşsa ve sistemde süper admin yoksa reference-service **başlamaz**. |
| `OPERATOR_PASSWORD`, `VIEWER_PASSWORD` | Örnek kullanıcıların şifreleri |

`.env` git'e girmez.

### 2a. Her şey Docker'da
```bash
docker-compose up --build
```
Arayüz: http://localhost. Kafka UI: http://localhost:8080.

### 2b. Geliştirme (önerilen): altyapı Docker'da, servisler yerelde
Windows PowerShell:
```powershell
./dev.ps1
```
Script `.env`'i yükler, MySQL/Redis/Kafka'yı başlatır ve reference-service, flight-service ve Vite'i ayrı pencerelerde açar. Arayüz: http://localhost:5173.
Seçenekler: `-SkipInfra` (altyapı zaten açıksa), `-NoFrontend`.

Elle çalıştırmak istersen:
```bash
docker-compose -f docker-compose-infra.yml up -d       # sadece altyapı
cd reference-service && ./mvnw spring-boot:run          # .env değişkenleri ortamda olmalı
cd flight-service && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```
`.env` dosyasını yalnızca Docker Compose okur. `mvnw` ile çalıştırırken değişkenleri ortama vermelisin, aksi halde `Could not resolve placeholder 'JWT_SECRET'` hatası alırsın. `dev.ps1` bunu senin yerine yapar.

Tam Docker yığınıyla `dev.ps1`'i aynı anda çalıştırma, portlar çakışır (`docker-compose down` ile önce durdur).

## Veritabanı
Şemalar Liquibase ile servis açılışında otomatik oluşturulur ve güncellenir. Her servisin changelog'u kendi `src/main/resources/db/changelog` klasöründedir. `init-db.sql` iki veritabanını MySQL ilk açılışında oluşturur.

## Testler
```bash
cd reference-service && ./mvnw test
cd flight-service && ./mvnw test
cd frontend && npx vue-tsc --noEmit        # tip kontrolü
```
`contextLoads` testleri çalışan bir MySQL gerektirir.

## Kafka topic'leri

| Topic | Yayıncı | Tüketici | İçerik |
|---|---|---|---|
| `reference.events` | reference-service | flight-service | Havayolu/havalimanı/uçak oluşturma, güncelleme, deaktive etme, silme |
| `flight.events` | flight-service | (yok) | Uçuş oluşturma, güncelleme, durum değişikliği, silme; rota olayları |

Olaylar veritabanı işlemi commit edildikten sonra yayınlanır.

## Güvenlik notları
- Sırlar `.env`'dedir ve git'e girmez. `.env.example` şablondur.
- Yerel geliştirmede CORS `localhost` kaynaklarına açıktır.
- Sistem Türkçe locale'li makinelerde de çalışır (büyük/küçük harf dönüşümleri `Locale.ROOT` ile yapılır).
