# İzin tablosu

İzinler kimlik servisinin veritabanında rollere bağlıdır ve token'da `scope` olarak taşınır.

## İşlem düzeyi

| İşlem | Gereken kapsam | READONLY | COMPANY | STAFF | ADMIN |
|---|---|:---:|:---:|:---:|:---:|
| Katalog okuma (fuar, salon, stant, stant tipi, ek hizmet, fiyat) | `catalog:read` | ✅ | ✅ | ✅ | ✅ |
| Katalog ekleme ve güncelleme (POST, PUT, PATCH) | `catalog:write` | ❌ | ❌ | ✅ | ✅ |
| Katalog silme | `catalog:delete` | ❌ | ❌ | ❌ | ✅ |
| Şirket okuma | `company:read` | ✅ | ✅ | ✅ | ✅ |
| Şirket profili okuma (vergi no, telefon, adres) | `company:profile` | ❌ | ✅ | ✅ | ✅ |
| Şirket ve profil ekleme, güncelleme; profil silme | `company:write` | ❌ | ✅ | ❌ | ✅ |
| Şirket silme | `company:delete` | ❌ | ❌ | ❌ | ✅ |
| Rezervasyon okuma | `reservation:read` | ✅ | ✅ | ✅ | ✅ |
| Rezervasyon oluşturma, güncelleme, iptal, ek hizmet bağlama | `reservation:write` | ❌ | ✅ | ❌ | ✅ |
| Rezervasyon silme | `reservation:delete` | ❌ | ✅ | ❌ | ✅ |
| Rezervasyon onaylama ve reddetme | `reservation:approve` | ❌ | ❌ | ✅ | ✅ |
| Yapay zekâ işlevleri (5. ve 6. aşama) | `ai:use` | ❌ | ✅ | ✅ | ✅ |
| Actuator yönetim uçları | `ADMIN` rolü | ❌ | ❌ | ❌ | ✅ |

## Kayıt düzeyi (şirket, şirket profili, rezervasyon)

| Rol | Görebildiği kayıtlar | Değiştirebildiği kayıtlar |
|---|---|---|
| READONLY | Tümü (`record:read-all`) | Yok |
| COMPANY | Yalnızca kendisine ait olanlar | Yalnızca kendisine ait olanlar |
| STAFF | Tümü (`record:read-all`) | Yalnızca onay ve ret |
| ADMIN | Tümü (`record:read-all`) | Tümü (`record:write-all`) |

Bir rezervasyonun sahibi, rezervasyonu yapan şirketin sahibidir. Şirketin sahibi, kaydı oluşturan token'ın `sub` değeridir.

## Belge düzeyi (6. aşamada uygulanacak)

| Belge | READONLY | COMPANY | STAFF | ADMIN |
|---|:---:|:---:|:---:|:---:|
| PUBLIC | `ai:use` yok | ✅ | ✅ | ✅ |
| STAFF (`docs:staff`) | ❌ | ❌ | ✅ | ✅ |

## Hata kodları

| Durum | Kod |
|---|---|
| Token yok veya geçersiz | 401 |
| İşlem izni yok | 403 |
| İşlem izni var ama kayıt başkasına ait | 404 (kayıt hiç yokmuş gibi) |
