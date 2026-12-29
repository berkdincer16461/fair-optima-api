# ER diyagramı

İki mantıksal veritabanı aynı MySQL sunucusundadır. Aralarında yabancı anahtar **yoktur**: ana API kullanıcıyı yalnızca JWT'deki `sub` değeriyle tanır (`companies.owner_subject` = `users.id`).

PK: birincil anahtar, FK: yabancı anahtar, UK: benzersiz. Diyagramlar GitHub'da ve VS Code'un Mermaid destekli önizlemesinde çizim olarak görünür.

## Ana API (`fairoptima_db`)

```mermaid
erDiagram
    fairs ||--o{ halls : "salonları"
    halls ||--o{ booths : "stantları"
    booth_types ||--o{ booths : "tipi"
    booths ||--o{ reservations : "rezervasyonları"
    companies ||--o{ reservations : "yapar"
    company_profiles |o--|| companies : "profili"
    reservations ||--o{ reservation_extra_services : ""
    extra_services ||--o{ reservation_extra_services : ""

    fairs {
        bigint id PK
        varchar name
        varchar theme
        date start_date
        date end_date
        varchar location
        enum status
    }
    halls {
        bigint id PK
        bigint fair_id FK
        varchar name
        double area_square_meters
        double max_power_kw
        int max_network_ports
    }
    booth_types {
        bigint id PK
        varchar name UK
        decimal price_multiplier
        double default_power_kw
        int default_network_ports
    }
    booths {
        bigint id PK
        bigint hall_id FK
        bigint booth_type_id FK
        varchar booth_code UK
        double area_square_meters
        decimal base_price
        double required_power_kw
        int network_ports
        enum status
    }
    companies {
        bigint id PK
        bigint profile_id FK, UK
        varchar owner_subject "JWT sub"
        varchar name
        varchar sector
        varchar contact_email
        varchar website
        varchar description
        datetime created_at
    }
    company_profiles {
        bigint id PK
        varchar tax_number UK
        varchar phone
        varchar address
        int employee_count
    }
    reservations {
        bigint id PK
        bigint booth_id FK
        bigint company_id FK
        date start_date
        date end_date
        double requested_power_kw
        int requested_network_ports
        enum status
        datetime created_at
    }
    extra_services {
        bigint id PK
        varchar name UK
        varchar description
        decimal daily_price
        bit active
    }
    reservation_extra_services {
        bigint reservation_id PK, FK
        bigint extra_service_id PK, FK
    }
```

## Kimlik servisi (`fairoptima_identity_db`)

```mermaid
erDiagram
    users ||--o{ user_roles : ""
    roles ||--o{ user_roles : ""
    roles ||--o{ role_permissions : ""
    permissions ||--o{ role_permissions : ""

    users {
        varchar id PK "UUID, JWT sub"
        varchar username UK
        varchar password_hash "Argon2id"
        bit enabled
    }
    roles {
        bigint id PK
        varchar name UK
    }
    permissions {
        bigint id PK
        varchar name UK "JWT scope"
    }
    user_roles {
        varchar user_id PK, FK
        bigint role_id PK, FK
    }
    role_permissions {
        bigint role_id PK, FK
        bigint permission_id PK, FK
    }
```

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
