package com.fairoptima.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Rezervasyona eklenebilen katalog hizmeti (ör. ses sistemi, ikram, ek mobilya). */
@Entity
@Table(name = "extra_services")
public class ExtraService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "daily_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyPrice;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    // Ters taraf: ara tabloyu Reservation.extraServices yönetir. Cascade yok; hizmet rezervasyondan bağımsız yaşar.
    @ManyToMany(mappedBy = "extraServices", fetch = FetchType.LAZY)
    private Set<Reservation> reservations = new HashSet<>();

    public ExtraService() {}

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getDailyPrice() { return dailyPrice; }
    public void setDailyPrice(BigDecimal dailyPrice) { this.dailyPrice = dailyPrice; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** Salt okunur görünüm: ilişki yalnızca Reservation.add/removeExtraService ile değişir. */
    public Set<Reservation> getReservations() { return Collections.unmodifiableSet(reservations); }

    // Yalnızca Reservation'daki eşleme metotları çağırır (paket içi erişim)
    void linkReservation(Reservation reservation) { reservations.add(reservation); }
    void unlinkReservation(Reservation reservation) { reservations.remove(reservation); }
}
