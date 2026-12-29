package com.fairoptima.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "sector", nullable = false, length = 100)
    private String sector;

    @Column(name = "contact_email", nullable = false, length = 150)
    private String contactEmail;

    @Column(name = "website", length = 255)
    private String website;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Kaydı oluşturan kullanıcının JWT sub değeri. Sonradan değiştirilemez (updatable = false). */
    @Column(name = "owner_subject", length = 36, updatable = false)
    private String ownerSubject;

    // Sahip taraf Company'dir, bu yüzden LAZY gerçekten çalışır (şirket listesi profilleri yüklemez).
    // Profil şirketsiz anlamsızdır: şirket silinince (cascade) veya ilişki koparılınca (orphanRemoval) silinir.
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", unique = true)
    private CompanyProfile profile;

    public Company() {}

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public CompanyProfile getProfile() { return profile; }
    public void setProfile(CompanyProfile profile) { this.profile = profile; }

    public String getOwnerSubject() { return ownerSubject; }
    public void setOwnerSubject(String ownerSubject) { this.ownerSubject = ownerSubject; }
}
