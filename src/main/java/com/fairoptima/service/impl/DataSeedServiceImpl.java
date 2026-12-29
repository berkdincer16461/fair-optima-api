package com.fairoptima.service.impl;

import com.fairoptima.entity.Company;
import com.fairoptima.repository.CompanyRepository;
import com.fairoptima.service.DataSeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Değerlendirme hesaplarına birer örnek şirket ekler. Kullanıcıların kendisi kimlik servisindedir. */
@Service
public class DataSeedServiceImpl implements DataSeedService {

    private static final Logger log = LoggerFactory.getLogger(DataSeedServiceImpl.class);

    // Kimlik servisindeki DataSeedServiceImpl ile aynı sabit UUID'ler
    private static final String COMPANY_USER = "00000000-0000-4000-8000-000000000002";
    private static final String COMPANY2_USER = "00000000-0000-4000-8000-000000000003";

    private final CompanyRepository companyRepository;

    public DataSeedServiceImpl(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional
    public void seedIfEmpty() {
        createCompanyIfMissing(COMPANY_USER, "Demo Teknoloji A.S.", "Yazilim", "demo@teknoloji.com");
        createCompanyIfMissing(COMPANY2_USER, "Ornek Enerji A.S.", "Enerji", "info@ornekenerji.com");
    }

    private void createCompanyIfMissing(String owner, String name, String sector, String email) {
        if (!companyRepository.findByOwnerSubject(owner).isEmpty()) {
            return;
        }
        Company company = new Company();
        company.setOwnerSubject(owner);
        company.setName(name);
        company.setSector(sector);
        company.setContactEmail(email);
        companyRepository.save(company);
        log.info("Ornek sirket eklendi: {}", name);
    }
}
