package com.fairoptima.service.impl;

import com.fairoptima.dto.CompanyPatchRequest;
import com.fairoptima.dto.CompanyRequest;
import com.fairoptima.dto.CompanyResponse;
import com.fairoptima.dto.request.CompanyProfilePatchRequest;
import com.fairoptima.dto.request.CompanyProfileRequest;
import com.fairoptima.dto.response.CompanyProfileResponse;
import com.fairoptima.entity.Company;
import com.fairoptima.entity.CompanyProfile;
import com.fairoptima.exception.BadRequestException;
import com.fairoptima.exception.ResourceNotFoundException;
import com.fairoptima.repository.CompanyRepository;
import com.fairoptima.repository.ReservationRepository;
import com.fairoptima.security.CurrentUser;
import com.fairoptima.service.CompanyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final ReservationRepository reservationRepository; // Yeni eklendi

    // Constructor güncellendi
    public CompanyServiceImpl(CompanyRepository companyRepository, ReservationRepository reservationRepository) {
        this.companyRepository = companyRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Company company = new Company();
        company.setOwnerSubject(CurrentUser.subject());
        apply(company, request);
        return toResponse(companyRepository.save(company));
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAll(String sector) {
        List<Company> companies = (sector == null || sector.isBlank())
                ? companyRepository.findAll()
                : companyRepository.findBySector(sector);
        return companies.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = findOwnedOrThrow(id);
        apply(company, request);
        return toResponse(companyRepository.update(company));
    }

    @Override
    @Transactional
    public CompanyResponse patch(Long id, CompanyPatchRequest request) {
        Company company = findOwnedOrThrow(id);
        if (request.name() != null) company.setName(request.name());
        if (request.sector() != null) company.setSector(request.sector());
        if (request.contactEmail() != null) company.setContactEmail(request.contactEmail());
        if (request.website() != null) company.setWebsite(request.website());
        if (request.description() != null) company.setDescription(request.description());
        return toResponse(companyRepository.update(company));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Company company = findOrThrow(id);
        
        // İş Kuralı: Şirketin aktif rezervasyonu varsa silinmesini engelle
        if (reservationRepository.countByCompanyId(id) > 0) {
            throw new BadRequestException("Bu şirkete ait rezervasyonlar bulunduğu için şirket silinemez.");
        }
        
        companyRepository.delete(company);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyProfileResponse getProfile(Long companyId) {
        return toProfileResponse(companyId, findProfileOrThrow(findOwnedOrThrow(companyId)));
    }

    // Profil yoksa oluşturur, varsa tamamen günceller. persist çağrısı yok: cascade profili kendisi kaydeder.
    @Override
    @Transactional
    public CompanyProfileResponse saveProfile(Long companyId, CompanyProfileRequest request) {
        Company company = findOwnedOrThrow(companyId);
        checkTaxNumberUnique(request.taxNumber(), companyId);

        CompanyProfile profile = company.getProfile() != null ? company.getProfile() : new CompanyProfile();
        profile.setTaxNumber(request.taxNumber());
        profile.setPhone(request.phone());
        profile.setAddress(request.address());
        profile.setEmployeeCount(request.employeeCount());
        company.setProfile(profile);
        return toProfileResponse(companyId, companyRepository.update(company).getProfile());
    }

    @Override
    @Transactional
    public CompanyProfileResponse patchProfile(Long companyId, CompanyProfilePatchRequest request) {
        Company company = findOwnedOrThrow(companyId);
        CompanyProfile profile = findProfileOrThrow(company);
        if (request.taxNumber() != null) {
            checkTaxNumberUnique(request.taxNumber(), companyId);
            profile.setTaxNumber(request.taxNumber());
        }
        if (request.phone() != null) profile.setPhone(request.phone());
        if (request.address() != null) profile.setAddress(request.address());
        if (request.employeeCount() != null) profile.setEmployeeCount(request.employeeCount());
        return toProfileResponse(companyId, companyRepository.update(company).getProfile());
    }

    // Yalnızca ilişki koparılır; sahipsiz kalan profil satırını orphanRemoval siler, şirket kalır.
    @Override
    @Transactional
    public void deleteProfile(Long companyId) {
        Company company = findOwnedOrThrow(companyId);
        findProfileOrThrow(company);
        company.setProfile(null);
        companyRepository.update(company);
    }

    private CompanyProfile findProfileOrThrow(Company company) {
        if (company.getProfile() == null) {
            throw new ResourceNotFoundException("Şirket profili bulunamadı (şirket ID: " + company.getId() + ")");
        }
        return company.getProfile();
    }

    private void checkTaxNumberUnique(String taxNumber, Long selfId) {
        companyRepository.findByTaxNumber(taxNumber).ifPresent(other -> {
            if (!other.getId().equals(selfId)) {
                throw BadRequestException.forField("taxNumber", "Bu vergi numarası başka bir şirkette kayıtlı");
            }
        });
    }

    private CompanyProfileResponse toProfileResponse(Long companyId, CompanyProfile p) {
        return new CompanyProfileResponse(companyId, p.getTaxNumber(), p.getPhone(), p.getAddress(), p.getEmployeeCount());
    }

    @Override
    @Transactional(readOnly = true)
    public Long findOwnCompanyId() {
        return companyRepository.findByOwnerSubject(CurrentUser.subject()).stream()
                .map(Company::getId).findFirst().orElse(null);
    }

    private Company findOwnedOrThrow(Long id) {
        Company company = findOrThrow(id);
        CurrentUser.assertOwns(company.getOwnerSubject());
        return company;
    }

    private Company findOrThrow(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Şirket", id));
    }

    private void apply(Company c, CompanyRequest r) {
        c.setName(r.name());
        c.setSector(r.sector());
        c.setContactEmail(r.contactEmail());
        c.setWebsite(r.website());
        c.setDescription(r.description());
    }

    private CompanyResponse toResponse(Company c) {
        return new CompanyResponse(
                c.getId(),
                c.getName(),
                c.getSector(),
                c.getContactEmail(),
                c.getWebsite(),
                c.getDescription(),
                c.getCreatedAt()
        );
    }
}