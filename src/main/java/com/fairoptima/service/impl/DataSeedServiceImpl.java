package com.fairoptima.service.impl;

import com.fairoptima.entity.Booth;
import com.fairoptima.entity.BoothType;
import com.fairoptima.entity.Company;
import com.fairoptima.entity.ExtraService;
import com.fairoptima.entity.Fair;
import com.fairoptima.entity.Hall;
import com.fairoptima.entity.enums.BoothStatus;
import com.fairoptima.entity.enums.FairStatus;
import com.fairoptima.repository.BoothRepository;
import com.fairoptima.repository.BoothTypeRepository;
import com.fairoptima.repository.CompanyRepository;
import com.fairoptima.repository.ExtraServiceRepository;
import com.fairoptima.repository.FairRepository;
import com.fairoptima.repository.HallRepository;
import com.fairoptima.service.DataSeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Boş veritabanına örnek katalog ve değerlendirme hesaplarının şirketlerini ekler. Kullanıcılar kimlik servisindedir. */
@Service
public class DataSeedServiceImpl implements DataSeedService {

    private static final Logger log = LoggerFactory.getLogger(DataSeedServiceImpl.class);

    // Kimlik servisindeki DataSeedServiceImpl ile aynı sabit UUID'ler
    private static final String COMPANY_USER = "00000000-0000-4000-8000-000000000002";
    private static final String COMPANY2_USER = "00000000-0000-4000-8000-000000000003";

    private final CompanyRepository companyRepository;
    private final FairRepository fairRepository;
    private final HallRepository hallRepository;
    private final BoothTypeRepository boothTypeRepository;
    private final BoothRepository boothRepository;
    private final ExtraServiceRepository extraServiceRepository;

    public DataSeedServiceImpl(CompanyRepository companyRepository, FairRepository fairRepository,
                               HallRepository hallRepository, BoothTypeRepository boothTypeRepository,
                               BoothRepository boothRepository, ExtraServiceRepository extraServiceRepository) {
        this.companyRepository = companyRepository;
        this.fairRepository = fairRepository;
        this.hallRepository = hallRepository;
        this.boothTypeRepository = boothTypeRepository;
        this.boothRepository = boothRepository;
        this.extraServiceRepository = extraServiceRepository;
    }

    @Override
    @Transactional
    public void seedIfEmpty() {
        createCompanyIfMissing(COMPANY_USER, "Demo Teknoloji A.S.", "Yazilim", "demo@teknoloji.com");
        createCompanyIfMissing(COMPANY2_USER, "Ornek Enerji A.S.", "Enerji", "info@ornekenerji.com");
        if (boothTypeRepository.findAll().isEmpty() && fairRepository.findAll().isEmpty()) {
            createCatalog();
        }
    }

    private void createCatalog() {
        BoothType mini = boothType("Mini Stant", "0.80", 1.0, 1);
        BoothType standard = boothType("Standart Stant", "1.00", 3.0, 2);
        BoothType corner = boothType("Kose Stant", "1.30", 4.0, 3);
        BoothType tech = boothType("Teknoloji Stanti", "1.60", 10.0, 8);
        BoothType island = boothType("Ada Stant", "2.00", 15.0, 6);

        Fair fair = fairRepository.save(new Fair("Bahar Kariyer Fuari 2027", "Teknoloji ve Muhendislik",
                LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 15), "Trabzon", FairStatus.ACTIVE));
        Hall hallA = hall(fair, "Salon A", 800.0, 150.0, 80);
        Hall hallB = hall(fair, "Salon B", 400.0, 60.0, 30);

        booth(hallA, standard, "A-1", 12.0, "1000.00");
        booth(hallA, tech, "A-2", 24.0, "2500.00");
        booth(hallA, island, "A-3", 48.0, "5000.00");
        booth(hallB, mini, "B-1", 6.0, "500.00");
        booth(hallB, corner, "B-2", 15.0, "1400.00");

        extraService("Ses sistemi", "Hoparlor ve kablosuz mikrofon", "750.00");
        extraService("Ikram paketi", "Gunluk 50 kisilik cay, kahve ve kurabiye", "1200.00");
        extraService("LED ekran", "55 inc ekran ve ayakli stand", "900.00");
        log.info("Ornek katalog eklendi");
    }

    private BoothType boothType(String name, String multiplier, double powerKw, int ports) {
        return boothTypeRepository.save(new BoothType(name, new BigDecimal(multiplier), powerKw, ports));
    }

    private Hall hall(Fair fair, String name, double area, double powerKw, int ports) {
        Hall hall = new Hall(name, area, powerKw, ports, fair);
        fair.addHall(hall);
        return hallRepository.save(hall);
    }

    private void booth(Hall hall, BoothType type, String code, double area, String price) {
        Booth booth = new Booth(code, area, new BigDecimal(price), type.getDefaultPowerKw(),
                type.getDefaultNetworkPorts(), BoothStatus.AVAILABLE, hall, type);
        hall.addBooth(booth);
        type.addBooth(booth);
        boothRepository.save(booth);
    }

    private void extraService(String name, String description, String dailyPrice) {
        ExtraService service = new ExtraService();
        service.setName(name);
        service.setDescription(description);
        service.setDailyPrice(new BigDecimal(dailyPrice));
        extraServiceRepository.save(service);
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
