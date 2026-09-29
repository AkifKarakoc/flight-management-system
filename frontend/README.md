# frontend

Flight Management System arayüzü: Vue 3, TypeScript, Vite, Pinia, Vue Router ve Element Plus.

Genel mimari, roller ve kurulum için [kök README](../README.md)'ye bak.

## Ekranlar

| Yol | Ekran | Erişim |
|---|---|---|
| `/login` | Giriş | Herkes |
| `/` | Dashboard | Giriş yapmış herkes |
| `/flights` | Uçuş listesi, filtreler, Excel içe/dışa aktarma | Giriş yapmış herkes (yazma: `ADMIN`, `OPERATOR`) |
| `/flights/create` | Uçuş oluşturma | `ADMIN`, `OPERATOR` |
| `/routes` | Rotalar | Giriş yapmış herkes (yazma: `ADMIN`, `OPERATOR`) |
| `/airlines`, `/airports`, `/aircraft` | Referans veri | Giriş yapmış herkes (yazma: `ADMIN`) |
| `/users` | Kullanıcı yönetimi | Yalnızca `SUPER_ADMIN` |
| `/403`, `404` | Yetki yok / sayfa bulunamadı | |

"Users" menüsü sadece `SUPER_ADMIN` rolüyle giriş yapıldığında görünür.

## Geliştirme
```bash
npm install
npm run dev        # http://localhost:5173
npm run build      # tip kontrolü (vue-tsc) + üretim derlemesi
npm run preview    # üretim derlemesini yerelde önizle
```
Node.js 20.19+ veya 22.12+ gerekir.

Geliştirme sunucusu `/api/v1/*` isteklerini `vite.config.ts` içindeki proxy ile servislere yönlendirir:
- `auth`, `users`, `airports`, `airlines`, `aircraft` → `http://localhost:8081` (reference-service)
- `flights`, `routes`, `excel` → `http://localhost:8082` (flight-service)

Bu yüzden çalışabilmesi için iki servisin de ayakta olması gerekir. Hepsini birlikte başlatmak için kökteki `dev.ps1`'i kullan.

## Docker
`Dockerfile` iki aşamalıdır: Node ile derler, çıktıyı nginx ile sunar (port 80). `nginx.conf`:
- SPA fallback (`index.html`)
- `/api/v1/(airports|airlines|aircraft|auth|users)` → `reference-service:8081`
- `/api/v1/(flights|routes|excel)` → `flight-service:8082` (yükleme sınırı 10 MB)

Yeni bir API yolu eklenirse hem `vite.config.ts` hem `nginx.conf` güncellenmelidir.

## Klasör yapısı
```
src/
├── api/           # axios istemcisi (client.ts) ve uç noktalara göre API modülleri
├── components/    # ortak bileşenler, formlar (AirlineForm, UserForm, ...)
├── composables/   # usePermissions, usePagination, useFlightFilters, useExcelImport
├── directives/    # v-permission
├── router/        # rotalar ve giriş/rol korumaları
├── stores/        # Pinia store'ları (auth, reference, flights, routes, dashboard)
├── types/         # API ve Excel tipleri
├── utils/         # permissions (rol kontrolü), error
└── views/         # sayfalar
```

## Kimlik doğrulama ve yetkiler
- Giriş sonrası JWT `localStorage`'da saklanır ve axios istekleri `Authorization: Bearer ...` ile gider. `401` yanıtı (giriş isteği dışında) oturumu sonlandırıp giriş sayfasına yönlendirir.
- `router/index.ts` her rota geçişinde oturumu ve `meta.roles` / `meta.superAdminOnly` kurallarını kontrol eder, yetkisiz erişimi `/403`'e yönlendirir.
- `utils/permissions.ts` backend rol hiyerarşisini yansıtır: `SUPER_ADMIN`, `ADMIN` yetkilerini de taşır.
- `usePermissions()` (`isAdmin`, `isSuperAdmin`, `canWriteReference`, `canWriteOperations`) ve `v-permission` yönergesi, arayüzde düğmeleri yetkiye göre gösterir/gizler.
- Arayüzdeki kısıtlar yalnızca kullanım kolaylığıdır, gerçek yetkilendirme backend'de yapılır.
