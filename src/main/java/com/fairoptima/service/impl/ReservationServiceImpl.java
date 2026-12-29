package com.fairoptima.service.impl;

import com.fairoptima.dto.ReservationDetailResponse;
import com.fairoptima.dto.ReservationPatchRequest;
import com.fairoptima.dto.ReservationRequest;
import com.fairoptima.dto.ReservationResponse;
import com.fairoptima.dto.response.ExtraServiceResponse;
import com.fairoptima.entity.Booth;
import com.fairoptima.entity.Company;
import com.fairoptima.entity.ExtraService;
import com.fairoptima.entity.Fair;
import com.fairoptima.entity.Hall;
import com.fairoptima.entity.Reservation;
import com.fairoptima.entity.enums.BoothStatus;
import com.fairoptima.entity.enums.FairStatus;
import com.fairoptima.entity.enums.ReservationStatus;
import com.fairoptima.exception.BadRequestException;
import com.fairoptima.exception.ResourceNotFoundException;
import com.fairoptima.repository.BoothRepository;
import com.fairoptima.repository.CompanyRepository;
import com.fairoptima.repository.ExtraServiceRepository;
import com.fairoptima.repository.ReservationRepository;
import com.fairoptima.security.CurrentUser;
import com.fairoptima.service.ReservationService;
import com.fairoptima.validation.DateRangeValidator;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final BoothRepository boothRepository;
    private final CompanyRepository companyRepository;
    private final ExtraServiceRepository extraServiceRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  BoothRepository boothRepository,
                                  CompanyRepository companyRepository,
                                  ExtraServiceRepository extraServiceRepository) {
        this.reservationRepository = reservationRepository;
        this.boothRepository = boothRepository;
        this.companyRepository = companyRepository;
        this.extraServiceRepository = extraServiceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAll() {
        return reservationRepository.findAll(CurrentUser.readFilter()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDetailResponse getById(Long id) {
        return mapToDetail(findDetailOrThrow(id, CurrentUser.readFilter()));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationResponse create(ReservationRequest request) {
        Booth booth = boothRepository.findById(request.boothId())
                .orElseThrow(() -> new ResourceNotFoundException("Stant bulunamadı: " + request.boothId()));
        Company company = companyRepository.findAccessibleById(request.companyId(), CurrentUser.writeFilter())
                .orElseThrow(() -> new ResourceNotFoundException("Şirket bulunamadı: " + request.companyId()));

        validateBusinessRules(booth, request.startDate(), request.endDate(), request.requestedPowerKw(), request.requestedNetworkPorts(), null);

        Reservation r = new Reservation();
        r.setBooth(booth);
        r.setCompany(company);
        r.setStartDate(request.startDate());
        r.setEndDate(request.endDate());
        r.setRequestedPowerKw(request.requestedPowerKw());
        r.setRequestedNetworkPorts(request.requestedNetworkPorts());
        r.setStatus(ReservationStatus.PENDING);

        return mapToResponse(reservationRepository.save(r));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation r = findReservationOrThrow(id, CurrentUser.writeFilter());
        
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Sadece PENDING durumundaki rezervasyonlar güncellenebilir.");
        }

        Booth booth = boothRepository.findById(request.boothId())
                .orElseThrow(() -> new ResourceNotFoundException("Stant bulunamadı: " + request.boothId()));
        Company company = companyRepository.findAccessibleById(request.companyId(), CurrentUser.writeFilter())
                .orElseThrow(() -> new ResourceNotFoundException("Şirket bulunamadı: " + request.companyId()));

        validateBusinessRules(booth, request.startDate(), request.endDate(), request.requestedPowerKw(), request.requestedNetworkPorts(), id);

        r.setBooth(booth);
        r.setCompany(company);
        r.setStartDate(request.startDate());
        r.setEndDate(request.endDate());
        r.setRequestedPowerKw(request.requestedPowerKw());
        r.setRequestedNetworkPorts(request.requestedNetworkPorts());

        return mapToResponse(reservationRepository.update(r));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationResponse patch(Long id, ReservationPatchRequest request) {
        Reservation r = findReservationOrThrow(id, CurrentUser.writeFilter());
        
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Sadece PENDING durumundaki rezervasyonlar güncellenebilir.");
        }

        LocalDate newStart = request.startDate() != null ? request.startDate() : r.getStartDate();
        LocalDate newEnd = request.endDate() != null ? request.endDate() : r.getEndDate();
        Double newPower = request.requestedPowerKw() != null ? request.requestedPowerKw() : r.getRequestedPowerKw();
        Integer newPorts = request.requestedNetworkPorts() != null ? request.requestedNetworkPorts() : r.getRequestedNetworkPorts();

        validateBusinessRules(r.getBooth(), newStart, newEnd, newPower, newPorts, id);

        r.setStartDate(newStart);
        r.setEndDate(newEnd);
        r.setRequestedPowerKw(newPower);
        r.setRequestedNetworkPorts(newPorts);

        return mapToResponse(reservationRepository.update(r));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:delete')")
    public void delete(Long id) {
        Reservation r = findReservationOrThrow(id, CurrentUser.writeFilter());
        if (r.getStatus() == ReservationStatus.APPROVED) {
            throw new BadRequestException("Onaylanmış rezervasyon doğrudan silinemez, önce iptal edilmelidir.");
        }
        reservationRepository.delete(r);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:approve')")
    public ReservationResponse approve(Long id) {
        Reservation r = findReservationOrThrow(id, CurrentUser.readFilter());
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Sadece PENDING durumundaki rezervasyon onaylanabilir.");
        }
        
        r.setStatus(ReservationStatus.APPROVED);
        reservationRepository.update(r);

        Booth booth = r.getBooth();
        booth.setStatus(BoothStatus.RESERVED);
        boothRepository.update(booth);

        return mapToResponse(r);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:approve')")
    public ReservationResponse reject(Long id) {
        Reservation r = findReservationOrThrow(id, CurrentUser.readFilter());
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Only PENDING reservations can be rejected.");
        }
        r.setStatus(ReservationStatus.REJECTED);
        reservationRepository.update(r);
        return mapToResponse(r);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationResponse cancel(Long id) {
        Reservation r = findReservationOrThrow(id, CurrentUser.writeFilter());
        ReservationStatus previous = r.getStatus();
        if (previous != ReservationStatus.PENDING && previous != ReservationStatus.APPROVED) {
            throw new BadRequestException("Only PENDING or APPROVED reservations can be cancelled.");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.update(r);

        if (previous == ReservationStatus.APPROVED) {
            Booth booth = r.getBooth();
            if (booth.getStatus() == BoothStatus.RESERVED) {
                booth.setStatus(BoothStatus.AVAILABLE);
                boothRepository.update(booth);
            }
        }
        return mapToResponse(r);
    }

    // Aynı hizmeti iki kez eklemek sonucu değiştirmez (Set), bu yüzden uç nokta PUT'tur.
    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationDetailResponse addExtraService(Long id, Long extraServiceId) {
        Reservation r = findEditableDetail(id);
        ExtraService service = extraServiceRepository.findById(extraServiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Ek hizmet", extraServiceId));
        if (!service.isActive()) {
            throw new BadRequestException("Pasif ek hizmet rezervasyona eklenemez.");
        }
        r.addExtraService(service);
        return mapToDetail(reservationRepository.update(r));
    }

    // Yalnızca ara tablo satırı silinir; hizmet katalogda ve diğer rezervasyonlarda kalır.
    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_reservation:write')")
    public ReservationDetailResponse removeExtraService(Long id, Long extraServiceId) {
        Reservation r = findEditableDetail(id);
        ExtraService service = r.getExtraServices().stream()
                .filter(s -> s.getId().equals(extraServiceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyona bağlı ek hizmet", extraServiceId));
        r.removeExtraService(service);
        return mapToDetail(reservationRepository.update(r));
    }

    private Reservation findEditableDetail(Long id) {
        Reservation r = findDetailOrThrow(id, CurrentUser.writeFilter());
        if (r.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Sadece PENDING durumundaki rezervasyonların ek hizmetleri değiştirilebilir.");
        }
        return r;
    }

    private Reservation findDetailOrThrow(Long id, String ownerSubject) {
        return reservationRepository.findDetailById(id, ownerSubject)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyon bulunamadı: " + id));
    }

    private ReservationDetailResponse mapToDetail(Reservation r) {
        List<ExtraServiceResponse> services = r.getExtraServices().stream()
                .sorted(Comparator.comparing(ExtraService::getId))
                .map(ExtraServiceCatalogServiceImpl::toResponse)
                .toList();
        BigDecimal dailyTotal = services.stream()
                .map(ExtraServiceResponse::dailyPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReservationDetailResponse(
                r.getId(), r.getBooth().getId(), r.getBooth().getBoothCode(),
                r.getCompany().getId(), r.getCompany().getName(),
                r.getStartDate(), r.getEndDate(), r.getStatus(),
                r.getRequestedPowerKw(), r.getRequestedNetworkPorts(), r.getCreatedAt(),
                services, dailyTotal);
    }

    // Kayıt yoksa da, başkasına aitse de aynı 404 döner; varlığı açığa çıkmaz
    private Reservation findReservationOrThrow(Long id, String ownerSubject) {
        return reservationRepository.findAccessibleById(id, ownerSubject)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyon bulunamadı: " + id));
    }

    private void validateBusinessRules(Booth booth, LocalDate start, LocalDate end, Double powerKw, Integer networkPorts, Long excludeId) {
        if (!DateRangeValidator.isOrdered(start, end)) {
            throw BadRequestException.forField("endDate", "Bitiş tarihi başlangıç tarihinden önce olamaz");
        }
        if (booth.getStatus() == BoothStatus.OUT_OF_SERVICE) {
            throw new BadRequestException("Stant kullanım dışı (OUT_OF_SERVICE).");
        }
        
        Fair fair = booth.getHall().getFair();
        if (fair.getStatus() != FairStatus.ACTIVE) {
            throw new BadRequestException("Fuar aktif değil. Sadece aktif fuarlara rezervasyon yapılabilir.");
        }
        if (start.isBefore(fair.getStartDate()) || end.isAfter(fair.getEndDate())) {
            throw new BadRequestException("Rezervasyon tarihleri fuar tarihleri dışında.");
        }

        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.PENDING, ReservationStatus.APPROVED);
        long conflicts = reservationRepository.countConflictingReservations(
                booth.getId(), activeStatuses, start, end, excludeId);
        if (conflicts > 0) {
            throw new BadRequestException("Bu stant için belirtilen tarihlerde çakışan rezervasyon mevcut.");
        }

        Hall hall = booth.getHall();
        Double currentPower = reservationRepository.sumRequestedPowerByHallId(
                hall.getId(), activeStatuses, start, end, excludeId);
        if (currentPower + powerKw > hall.getMaxPowerKw()) {
            throw new BadRequestException("Salonun elektrik kapasitesi yetersiz. Aşım riski.");
        }

        Integer currentPorts = reservationRepository.sumRequestedNetworkPortsByHallId(
                hall.getId(), activeStatuses, start, end, excludeId);
        if (currentPorts + networkPorts > hall.getMaxNetworkPorts()) {
            throw new BadRequestException("Salonun ağ portu kapasitesi yetersiz.");
        }
    }

    private ReservationResponse mapToResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getBooth().getId(),
                r.getBooth().getBoothCode(),
                r.getCompany().getId(),
                r.getCompany().getName(),
                r.getStartDate(),
                r.getEndDate(),
                r.getStatus(),
                r.getRequestedPowerKw(),
                r.getRequestedNetworkPorts(),
                r.getCreatedAt()
        );
    }
}