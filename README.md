# Flight Management System (FMS)

Uçuş, rota ve referans verilerini (havayolu, havalimanı, uçak) yöneten mikroservis tabanlı bir uçuş yönetim sistemi.
Backend Spring Boot 3 (Java 17), frontend Vue 3 + TypeScript, altyapı Docker ile çalışır.

Bu proje bir staj kapsamında, sıfırdan tasarlayıp geliştirdiğim bir çalışmadır. Amacım, gerçek bir operasyon sisteminde karşılaşılan sorunları (servisler arası tutarlılık, yetkilendirme, önbellek, dayanıklılık) küçük ölçekte ama doğru mühendislik pratikleriyle çözmekti.

## Öne çıkanlar

- **İki bağımsız mikroservis:** Kimlik ve referans veri (`reference-service`) ile operasyon (`flight-service`) ayrı şema, ayrı Redis veritabanı ve ayrı dağıtım birimidir.
- **Rol tabanlı yetkilendirme:** JWT ile `SUPER_ADMIN > ADMIN > OPERATOR > VIEWER` hiyerarşisi. Kullanıcı yönetimi yalnızca süper admindedir ve süper admin hesabı API üzerinden değiştirilemez.
- **Olay tabanlı tutarlılık:** Referans veri değişiklikleri Kafka ile yayınlanır, flight-service bunlarla önbelleğini temizler. Olaylar veritabanı işlemi commit edildikten sonra gönderilir.
- **Dayanıklı servis çağrıları:** Retry ve devre kesici (Resilience4j), reference-service çöktüğünde flight-service'in hızlıca `503` dönmesini sağlar.
- **Excel içe/dışa aktarma:** Satır satır doğrulama, önizleme ve hata raporu. IATA kodu ve tescil numarasıyla çalışır.
- **Uçtan uca demo verisi:** Türkiye ağırlıklı havalimanı, havayolu, uçak, rota ve önümüzdeki günlere ait uçuşlar tek komutla yüklenir.
- **Test ve bulunan hatalar:** Örneğin Türkçe locale'de `toUpperCase()`'in Kafka önbellek temizliğini sessizce bozduğu bir hatayı bulup düzelttim ve regresyon testini ekledim.

## Ekran görüntüleri

<!-- Ekran görüntüleri docs/screenshots/ klasörüne eklenince buraya bağlanacak:
![Dashboard](docs/screenshots/dashboard.png)
![Uçuş listesi](docs/screenshots/flights.png)
![Kullanıcı yönetimi](docs/screenshots/users.png)
-->

Projeyi kendin çalıştırıp denemek için [Hızlı başlangıç](#hızlı-başlangıç) bölümüne bak.

## Teknik kararlar

- **Neden iki servis?** Kimlik ve referans veri, uçuş operasyonundan farklı hızda değişir ve farklı yetki kurallarına sahiptir. Ayırmak bağımsız ölçeklenmeyi ve dağıtımı mümkün kılar. Bedeli servisler arası tutarlılık sorunudur, bunu Kafka olayları ve önbellek geçersiz kılma ile çözdüm.
- **Neden Kafka?** flight-service, reference-service'in verisini önbelleğe alır. Referans veri değişince önbelleğin gecikmesiz temizlenmesi için senkron çağrı yerine olay tabanlı bir bildirim seçtim; böylece reference-service, kimin dinlediğini bilmek zorunda kalmaz.
- **Neden ayrı `SUPER_ADMIN` rolü?** İlk sürümde süper admin yalnızca `"superadmin"` kullanıcı adıyla tanınıyordu. Bu hem kırılgan hem güvensizdi. Yetki artık rolden gelir, rol API ile atanamaz ve korumalar servis katmanındadır.
- **Neden Redis'te iki farklı mekanizma?** `@Cacheable` uçuş ve rota yanıtları için (basit ve bildirimsel), elle yönetilen `RedisTemplate` ise başka bir servisten gelen referans veri için (Kafka olaylarıyla girdi bazında silinebilmesi gerekiyor).
- **Neden Liquibase?** Şema değişikliklerini sürümlemek ve iki servisin şemalarını bağımsız yönetmek için. Hibernate `ddl-auto` kapalıdır.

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
- **Sadece denemek için:** Docker ve Node.js 18+ (demo veri betiği için).
- **Geliştirmek için:** ek olarak Java 17 ve Node.js 20.19+ / 22.12+.

### 1. Ortam değişkenleri
```bash
cp .env.example .env
```
`.env.example` **sadece yerel demo için** hazırlanmış, çalışan örnek değerler içerir; hiçbir şeyi düzenlemene gerek yok. Gerçek bir ortamda kendi değerlerini üret (`JWT_SECRET` en az 32 rastgele baytın Base64 hali olmalı, örn. `openssl rand -base64 64`). `.env` git'e girmez.

| Değişken | Açıklama |
|---|---|
| `DB_PASSWORD` | MySQL root şifresi |
| `JWT_SECRET` | JWT imza anahtarı (iki servis aynı değeri kullanır) |
| `SERVICE_PASSWORD` | `flight-service-user` şifresi (flight-service bununla reference-service'e bağlanır) |
| `SUPERADMIN_PASSWORD` | `superadmin` şifresi. Boşsa ve sistemde süper admin yoksa reference-service **başlamaz**. |
| `OPERATOR_PASSWORD`, `VIEWER_PASSWORD` | Örnek kullanıcıların şifreleri |

### 2a. Her şey Docker'da (en kolay)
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
Servisleri başlatmadan önce MySQL'in `healthy` olmasını bekle (`docker ps`); yeni bir veritabanı hacminde ilk açılış bir dakika sürebilir ve bu sürede servisler `Communications link failure` hatasıyla düşer. `dev.ps1` bu beklemeyi kendisi yapar.

`.env` dosyasını yalnızca Docker Compose okur. `mvnw` ile çalıştırırken değişkenleri ortama vermelisin, aksi halde `Could not resolve placeholder 'JWT_SECRET'` hatası alırsın. `dev.ps1` bunu senin yerine yapar.

Tam Docker yığınıyla `dev.ps1`'i aynı anda çalıştırma, portlar çakışır (`docker-compose down` ile önce durdur).

### 3. Demo verisi
Servisler ayaktayken:
```bash
node scripts/seed-demo.mjs
```
- **Referans veri** (21 havalimanı, 9 havayolu, 17 uçak) reference-service ilk açılışta Liquibase ile kendiliğinden yükler (`007-seed-demo-reference-data`). Türkiye ağırlıklıdır: İstanbul, Sabiha Gökçen, Ankara, İzmir, Antalya ve diğer büyük havalimanlarına ek olarak Frankfurt, Londra, Paris, Amsterdam, Dubai ve New York. Uçak tescilleri gerçek değil, demo amaçlıdır (`TC-D01` gibi).
- **Rotalar ve uçuşlar** betikle yüklenir: 27 rota (yurt içi, aktarmalı ve yurt dışı) ve bugünle birlikte önümüzdeki 7 gün için uçuşlar. Bugünün uçuşları saate göre `ARRIVED`, `EN_ROUTE` veya `SCHEDULED` olur, bu yüzden dashboard ilk açılışta dolu görünür. Tarihler bugüne göre üretildiği ve geçmiş tarihli uçuş kabul edilmediği için bu iş migration ile değil betikle yapılır. Betik tekrar çalıştırılabilir, var olan kayıtları atlar. Planlı uçuşların bir kısmı örnek olarak `DELAYED` ve `CANCELLED` yapılır.
- `DAYS=14 node scripts/seed-demo.mjs` ile gün sayısını değiştirebilirsin.

### Demo hesapları
`.env.example`'daki değerlerle:

| Kullanıcı | Şifre | Rol | Ne yapabilir |
|---|---|---|---|
| `superadmin` | `Demo-Super-Admin-1` | SUPER_ADMIN | Her şey, ek olarak kullanıcı yönetimi ("Users" menüsü) |
| `operator` | `Demo-Operator-1` | OPERATOR | Uçuş, rota ve Excel işlemleri; referans veriyi sadece görür |
| `viewer` | `Demo-Viewer-1` | VIEWER | Sadece görüntüleme |

ADMIN rolünü denemek için `superadmin` ile giriş yapıp Users ekranından bir ADMIN kullanıcısı oluştur.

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
