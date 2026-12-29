package com.fairoptima.service.impl;

import com.fairoptima.dto.request.ExtraServicePatchRequest;
import com.fairoptima.dto.request.ExtraServiceRequest;
import com.fairoptima.dto.response.ExtraServiceResponse;
import com.fairoptima.entity.ExtraService;
import com.fairoptima.exception.BadRequestException;
import com.fairoptima.exception.ResourceNotFoundException;
import com.fairoptima.repository.ExtraServiceRepository;
import com.fairoptima.service.ExtraServiceCatalogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExtraServiceCatalogServiceImpl implements ExtraServiceCatalogService {

    private final ExtraServiceRepository extraServiceRepository;

    public ExtraServiceCatalogServiceImpl(ExtraServiceRepository extraServiceRepository) {
        this.extraServiceRepository = extraServiceRepository;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_catalog:write')")
    public ExtraServiceResponse create(ExtraServiceRequest request) {
        checkNameUnique(request.name(), null);
        ExtraService service = new ExtraService();
        apply(service, request);
        return toResponse(extraServiceRepository.save(service));
    }

    @Override
    @Transactional(readOnly = true)
    public ExtraServiceResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtraServiceResponse> getAll() {
        return extraServiceRepository.findAll().stream().map(ExtraServiceCatalogServiceImpl::toResponse).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_catalog:write')")
    public ExtraServiceResponse update(Long id, ExtraServiceRequest request) {
        ExtraService service = findOrThrow(id);
        checkNameUnique(request.name(), id);
        apply(service, request);
        return toResponse(extraServiceRepository.update(service));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_catalog:write')")
    public ExtraServiceResponse patch(Long id, ExtraServicePatchRequest request) {
        ExtraService service = findOrThrow(id);
        if (request.name() != null) {
            checkNameUnique(request.name(), id);
            service.setName(request.name());
        }
        if (request.description() != null) service.setDescription(request.description());
        if (request.dailyPrice() != null) service.setDailyPrice(request.dailyPrice());
        if (request.active() != null) service.setActive(request.active());
        return toResponse(extraServiceRepository.update(service));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAuthority('SCOPE_catalog:delete')")
    public void delete(Long id) {
        ExtraService service = findOrThrow(id);
        if (extraServiceRepository.countReservationsByServiceId(id) > 0) {
            throw new BadRequestException("Rezervasyonlarda kullanılan ek hizmet silinemez; pasif yapabilirsiniz (active=false).");
        }
        extraServiceRepository.delete(service);
    }

    private ExtraService findOrThrow(Long id) {
        return extraServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ek hizmet", id));
    }

    private void checkNameUnique(String name, Long selfId) {
        extraServiceRepository.findByName(name).ifPresent(existing -> {
            if (!existing.getId().equals(selfId)) {
                throw BadRequestException.forField("name", "Bu ek hizmet adı zaten kullanımda: " + name);
            }
        });
    }

    private void apply(ExtraService service, ExtraServiceRequest request) {
        service.setName(request.name());
        service.setDescription(request.description());
        service.setDailyPrice(request.dailyPrice());
        service.setActive(request.active());
    }

    static ExtraServiceResponse toResponse(ExtraService s) {
        return new ExtraServiceResponse(s.getId(), s.getName(), s.getDescription(), s.getDailyPrice(), s.isActive());
    }
}
