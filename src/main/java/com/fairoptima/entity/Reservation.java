package com.fairoptima.entity;

import com.fairoptima.entity.enums.ReservationStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booth_id", nullable = false)
    private Booth booth;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ReservationStatus status;

    @Column(name = "requested_power_kw", nullable = false)
    private Double requestedPowerKw;

    @Column(name = "requested_network_ports", nullable = false)
    private Integer requestedNetworkPorts;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Sahip taraf: ara tablo satırlarını bu koleksiyon yönetir. Cascade yok, hizmetler katalogda kalır.
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "reservation_extra_services",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "extra_service_id"))
    private Set<ExtraService> extraServices = new HashSet<>();

    public Reservation() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Booth getBooth() {
        return booth;
    }

    public void setBooth(Booth booth) {
        this.booth = booth;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public Double getRequestedPowerKw() {
        return requestedPowerKw;
    }

    public void setRequestedPowerKw(Double requestedPowerKw) {
        this.requestedPowerKw = requestedPowerKw;
    }

    public Integer getRequestedNetworkPorts() {
        return requestedNetworkPorts;
    }

    public void setRequestedNetworkPorts(Integer requestedNetworkPorts) {
        this.requestedNetworkPorts = requestedNetworkPorts;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Salt okunur görünüm; değişiklik için add/removeExtraService kullanılır. */
    public Set<ExtraService> getExtraServices() {
        return Collections.unmodifiableSet(extraServices);
    }

    public void addExtraService(ExtraService extraService) {
        extraServices.add(extraService);
        extraService.linkReservation(this);
    }

    public void removeExtraService(ExtraService extraService) {
        extraServices.remove(extraService);
        extraService.unlinkReservation(this);
    }
}
