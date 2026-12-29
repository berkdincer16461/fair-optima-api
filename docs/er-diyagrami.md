# ER diyagramı

İki mantıksal veritabanı aynı MySQL sunucusundadır. Aralarında yabancı anahtar **yoktur**: ana API kullanıcıyı yalnızca JWT'deki `sub` değeriyle tanır (`companies.owner_subject` = `users.id`).

PK: birincil anahtar, FK: yabancı anahtar, UK: benzersiz. Çizimlerin Mermaid kaynakları [diyagramlar](diyagramlar/) klasöründedir.

## Ana API (`fairoptima_db`)

![Ana API ER diyagramı](diyagramlar/er-ana-api.png)

## Kimlik servisi (`fairoptima_identity_db`)

![Kimlik servisi ER diyagramı](diyagramlar/er-kimlik-servisi.png)

## İlişkiler

| İlişki | Tür | Anahtar veya ara tablo | Silme davranışı |
|---|---|---|---|
| Fair – Hall | OneToMany / ManyToOne | `halls.fair_id` | Salonu olan fuar silinemez (400) |
| Hall – Booth | OneToMany / ManyToOne | `booths.hall_id` | Stantı olan salon silinemez (400) |
| BoothType – Booth | OneToMany / ManyToOne | `booths.booth_type_id` | Kullanılan tip silinemez (400) |
| Booth – Reservation | ManyToOne | `reservations.booth_id` | Rezervasyonu olan stant silinemez (400) |
| Company – Reservation | ManyToOne | `reservations.company_id` | Rezervasyonu olan şirket silinemez (400) |
| Company – CompanyProfile | **OneToOne** | `companies.profile_id` (UK) | Şirket silinince profil de silinir (cascade, orphanRemoval) |
| Reservation – ExtraService | **ManyToMany** | **`reservation_extra_services`** | Rezervasyon silinince yalnızca bağ silinir, hizmet kalır |
| User – Role | ManyToMany | `user_roles` | |
| Role – Permission | ManyToMany | `role_permissions` | |
