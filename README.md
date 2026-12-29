# FairOptima

**Kariyer Fuarı Stant ve Kaynak Optimizasyon Sistemi**

Kariyer fuarlarında şirketleri, salonları, stantları, rezervasyonları ve ek hizmetleri yöneten REST API. Şirketlere yerel bir yapay zekâ modeliyle stant tipi önerir ve fuar belgelerine dayanarak soru yanıtlar.

YZMSEC319 Sunucu Uygulama Geliştirme, final projesi.
**Takım:** Berk Dinçer (2407231068), Ayşegül Aslan (2407231041)

| Belge | İçerik |
|---|---|
| [ER diyagramı](docs/er-diyagrami.md) | Tablolar, anahtarlar, ilişki türleri, ara tablolar |
| [İzin tablosu](docs/izin-tablosu.md) | İşlem, kayıt ve belge düzeyinde erişim |
| [RAG değerlendirmesi](docs/rag-degerlendirme.md) | 12 soru, gerçek yanıtlar, yorumlar |
| [Bilgi tabanı](src/main/resources/knowledge/) | RAG'in kullandığı 6 belge |

## Mimari

```mermaid
flowchart LR
    I["İstemci (Postman, Swagger)"] -->|"1. POST /auth/login"| K["Kimlik servisi :8082"]
    I -->|"2. Bearer token"| A["Ana API :8081"]
    A -->|"açık anahtar (JWKS)"| K
    K --> M[("MySQL")]
    A --> M
    A -->|"Spring AI"| O["Ollama :11434 (bilgisayarda)"]
```

- **Kimlik servisi** (`identity-service/`): kullanıcı, parola (Argon2id), rol ve izinler. RS256 imzalı, 15 dakikalık JWT üretir.
- **Ana API** (kök klasör): iş kuralları. Parolayı ve özel anahtarı görmez, token'ı açık anahtarla doğrular.
- **Katmanlar:** Controller → Service → Repository (`EntityManager`, elle yazılmış). Spring Data JPA ve Spring Data REST kullanılmaz.

## Ön koşullar ve sürümler

| Yazılım | Sürüm | Ne için |
|---|---|---|
| Docker Desktop | Denenen: Engine 29.10.2 | Sistemi çalıştırmak |
| Ollama | Denenen: 0.40.26 | Yalnızca yapay zekâ işlevleri |
| JDK 21 | Eclipse Temurin önerilir | Yalnızca Docker'sız çalıştırma ve testler |
| Postman | Güncel | Koleksiyonu çalıştırmak |

Projede kullanılanlar: Java 21, Spring Boot 4.1.2, Spring AI 2.0.4, springdoc-openapi 3.0.3, MySQL 8.4, `qwen3:1.7b`, `qwen3-embedding:0.6b`.

Boş disk: imajlar yaklaşık 1,7 GB, modeller 2 GB, derleme önbelleği birkaç GB yer tutar.

## Çalıştırma

### 1. Ayar dosyası

```powershell
copy .env.example .env
```

`.env` içindeki üç MySQL parolasını değiştirin (yalnızca harf ve rakam). `.env` depoya girmez.

### 2. Modelleri indirme (yapay zekâ işlevleri için)

[Ollama](https://ollama.com)'yı kurup açın, sonra:

```powershell
ollama pull qwen3:1.7b
ollama pull qwen3-embedding:0.6b
```

Ollama olmadan da sistem açılır ve bütün CRUD işlemleri çalışır; yalnızca `/api/ai` uçları 503 döner.

### 3. Başlatma

```powershell
docker compose up --build
```

MySQL, kimlik servisi ve ana API sırayla açılır. `docker compose ps` üçünü de `healthy` gösterince sistem hazırdır. Boş MySQL'de tablolar (`docker/mysql/init/`) ve örnek veriler kendiliğinden oluşur.

### 4. Belge dizini

RAG belgeleri ilk açılışta kendiliğinden dizinlenir ve `rag-index` hacmine kaydedilir. İçeriği değişmeyen belge yeniden işlenmez. Ollama o sırada kapalıysa dizin ilk soruda oluşturulur. Elle güncellemek için ADMIN ile `POST /api/ai/documents/index`.

### Durdurma

```powershell
docker compose down       # veriler, imza anahtarı ve belge dizini korunur
docker compose down -v    # hepsi SİLİNİR, sıfırdan başlanır
```

MySQL parolaları yalnızca ilk kurulumda işlenir. Sonradan değiştirirseniz `down -v` gerekir.

## Adresler

| Amaç | Adres | Erişim |
|---|---|---|
| Token alma | `POST http://localhost:8082/auth/login` | Açık |
| Açık anahtarlar | `http://localhost:8082/auth/jwks` | Açık |
| Ana API | `http://localhost:8081/api/...` | Bearer token |
| Swagger UI | `http://localhost:8081/swagger-ui/index.html` | Açık (prod'da `SWAGGER_ENABLED=true` ise) |
| Sağlık | `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` (iki serviste) | Durum açık, ayrıntılar ana API'de ADMIN |
| Bilgi | `/actuator/info` (iki serviste) | Açık |
| Ölçümler | `http://localhost:8081/actuator/metrics` | ADMIN |

Portlar yalnızca bu bilgisayardan erişilebilir (`127.0.0.1`). MySQL dışarıya açılmaz.

## Değerlendirme hesapları

`APP_SEED_ENABLED=true` iken oluşturulur (`.env.example` içinde açıktır). Herkesçe bilinen deneme parolalarıdır, gerçek kullanımda kapatılmalıdır.

| Kullanıcı | Parola | Rol | Ne gösterir |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Tüm işlemler ve kayıtlar |
| `staff` | `staff123` | STAFF | Katalog yazma, rezervasyon onayı, STAFF belgeleri |
| `company` | `company123` | COMPANY | Yalnızca kendi kayıtları (Demo Teknoloji A.S.) |
| `company2` | `company2123` | COMPANY | Aynı rol, başka sahip (Ornek Enerji A.S.) |
| `reader` | `reader123` | READONLY | Yalnızca okuma, yapay zekâ yok |
| `passive` | `passive123` | COMPANY | Pasif hesap, giriş 401 |

## Token alma

```powershell
$r = Invoke-RestMethod -Method Post http://localhost:8082/auth/login -ContentType application/json -Body '{"username":"company","password":"company123"}'
Invoke-RestMethod http://localhost:8081/api/me -Headers @{ Authorization = "Bearer $($r.accessToken)" }
```

**Swagger UI:** Yukarıdaki `$r.accessToken` değerini **Authorize** penceresine yapıştırın (başına `Bearer` yazmadan).

**Postman:** `FairOptima.postman_collection.json` dosyasını içe aktarın. Token'lar girişten koleksiyon değişkenlerine otomatik yazılır ve süresi dolunca yenilenir. 141 istek, 8 klasör: giriş, katalog, şirket ve profil, rezervasyon ve ek hizmet, stant önerisi, belge soruları, izleme, temizlik. Klasörleri sırayla çalıştırın; son klasör oluşturulan kayıtları siler. Dosyada gerçek token yoktur.

## API uçları

| Yol | Açıklama |
|---|---|
| `/api/fairs`, `/api/halls`, `/api/booth-types`, `/api/booths`, `/api/extra-services` | Katalog (CRUD, PATCH) |
| `/api/fairs/{id}/booths/available` | Müsait stantlar |
| `/api/companies`, `/api/companies/{id}/profile` | Şirket ve profili (OneToOne) |
| `/api/reservations` | Rezervasyon; `/{id}/approve`, `/reject`, `/cancel` |
| `/api/reservations/{id}/extra-services/{hizmetId}` | Ek hizmet bağlama ve çözme (ManyToMany, PUT ve DELETE) |
| `/api/pricing/quote`, `/api/me`, `/api/system/info` | Fiyat teklifi, token sahibi, sistem bilgisi |
| `POST /api/ai/booth-suggestions` | İhtiyaç metninden stant tipi önerisi |
| `POST /api/ai/questions` | Belgelere dayalı, kaynaklı yanıt |
| `POST /api/ai/documents/index` | Belge dizinini güncelleme (ADMIN) |

Tüm hatalar aynı JSON modeliyle döner:

```json
{
  "status": 400, "error": "Bad Request", "message": "Geçersiz istek: ...",
  "timestamp": "2026-12-29T15:00:00", "fieldErrors": [ { "field": "contactEmail", "message": "..." } ]
}
```

| Kod | Ne zaman |
|---|---|
| 400 / 405 / 415 | Doğrulama veya iş kuralı / yanlış metot / yanlış içerik tipi |
| 401 / 403 | Token yok veya geçersiz / işlem izni yok |
| 404 | Kayıt yok **veya başkasına ait** |
| 429 / 502 / 504 | Yapay zekâ kotası / geçersiz model çıktısı / zaman aşımı |
| 503 | Veritabanı, kimlik servisi veya model erişilemez |

## Profiller

Aynı paket, `SPRING_PROFILES_ACTIVE` ile derlenmeden geçiş yapar.

| Konu | `dev` (varsayılan) | `prod` (Compose varsayılanı) |
|---|---|---|
| Bağlantı bilgileri | Yerel varsayılanlar var | Zorunlu, eksikse uygulama açılmaz |
| Hibernate | `update` | `validate`, şemayı SQL dosyaları kurar |
| SQL logu | Açık | Kapalı |
| Örnek veri, Swagger | Açık | Kapalı, değişkenle açılır |

Kimlik ve yetki denetimleri iki profilde de aynıdır. Compose'da dev denemek için:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"; docker compose up -d
Remove-Item Env:SPRING_PROFILES_ACTIVE; docker compose up -d   # prod'a dönüş
```

**Docker'sız çalıştırma:** MySQL 8 gerekir (varsayılan: `localhost:3308`, `root`, boş parola; `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` ile değişir). İki ayrı terminalde:

```powershell
cd identity-service; .\mvnw spring-boot:run
.\mvnw spring-boot:run
```

**Testler:** `.\mvnw test` (çalışan bir MySQL ister).

**Ortam değişkenleri:** Tam liste ve örnek değerler [.env.example](.env.example) içindedir.

## Teknik kararlar

**İlişkiler ve cascade.** Rezervasyon ile ek hizmet ManyToMany'dir ve cascade yoktur: rezervasyon silinince hizmet kalmalıdır. Şirket ile profil OneToOne'dır, `CascadeType.ALL` ve `orphanRemoval` kullanır: profil şirketsiz anlamsızdır. Fuar, salon ve stant arasında cascade yoktur; yanlışlıkla zincirleme silmek yerine 400 ile engellenir.

**Veri yükleme.** Bütün ilişkiler `LAZY`. Listeler gereken ilişkileri `JOIN FETCH` ile tek sorguda alır, N+1 sorunu oluşmaz.

**Güvenlik.** Parolanın kendisi değil Argon2id özeti saklanır. RS256 seçildi: ana API yalnızca doğrulayabilir, token üretemez. İzinler role değil kapsama (scope) bakar. Sahiplik kısıtı sorgunun içindedir; başkasının kaydı için 403 değil 404 döner, böylece kaydın varlığı sızmaz.

**CORS.** Yalnızca `CORS_ALLOWED_ORIGINS` içindeki adreslere açıktır, `*` kullanılmaz.

**CSRF.** Kapalıdır. CSRF, tarayıcının çerezi kendiliğinden göndermesine dayanır; burada token `Authorization` başlığında elle gönderilir ve oturum tutulmaz.

**Model.** `qwen3:1.7b` 4 GB'lık ekran kartına sığar ve veriler bilgisayardan çıkmaz. Stant önerisinde düşünme adımı kapalıdır (3-4 saniye), belge sorularında tutarlılık için açıktır (5-10 saniye). Ollama ekran kartını doğrudan kullansın diye Compose dışında çalışır.

**Arama ayarları.** Parça 500 karakter: her bölüm tek konu, çoğu bölünmeden sığar. Örtüşme 100 karakter: uzun bölüm bölününce bağlam kopmaz. topK 4. Benzerlik eşiği 0,54, 40 soruyla ölçülerek seçildi.

**Vektör deposu.** 33 parça için `SimpleVectorStore` yeterlidir, ek sunucu gerektirmez.

**Sürümler.** Spring AI 2.0.4 kullanılır; 2.1 sürümü Spring Boot 4.2 ister.

**Readiness.** Veritabanı dahildir, model değildir. Veritabanı kapanınca readiness 503 olur ama liveness 200 kalır: süreç sağlamdır, yeniden başlatmak çözüm değildir. Model kapanınca ikisi de 200 kalır.

## Riskler ve önlemler

| Risk | Önlem |
|---|---|
| Gizli bilginin depoya veya imaja girmesi | `.gitignore`, izin listeli `.dockerignore`, `.env.example` |
| Özel anahtarın çalınması | İlk açılışta kimlik servisi üretir, yalnızca onun `identity-keys` hacminde durur. Yenilemek için hacim silinir; eski token'lar geçersiz olur |
| Çalınan token | 15 dakikalık ömür, sıkı issuer, audience ve imza denetimi. Erken iptal desteklenmez |
| Başkasının kaydına erişim | Sorgu içinde sahip kısıtı, 404 |
| Modelin uydurması | Yapılandırılmış çıktı, alan ve iş kuralı denetimi, belgeden kanıt cümlesi. Model çıktısı hiçbir kaydı değiştirmez |
| İstem enjeksiyonu | Yetki token'dan gelir, yasak parça modele hiç verilmez, talimat içeren satır dizine alınmaz |
| Modelin yavaşlaması veya kapanması | Zaman aşımı, kullanıcı başına dakikada 10 çağrı, 503 ve 504. CRUD etkilenmez |
| Hassas verinin loga yazılması | Yalnızca metot, yol, durum, süre ve izleme kimliği (`X-Request-Id`) yazılır |

**Bilinen sınırlar:** Küçük model aynı soruya farklı yanıt verebilir ve bazen bildiği soruya "bulamadım" der. Kota sayacı bellektedir, tek uygulama kopyası varsayılır. Sistem yerel kullanım içindir: HTTPS yoktur, gerçek ortamda önüne eklenmelidir.
