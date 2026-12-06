package com.fairoptima.service.impl;

import com.fairoptima.entity.AppUser;
import com.fairoptima.entity.Company;
import com.fairoptima.entity.Role;
import com.fairoptima.repository.CompanyRepository;
import com.fairoptima.repository.RoleRepository;
import com.fairoptima.repository.UserRepository;
import com.fairoptima.service.DataSeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class DataSeedServiceImpl implements DataSeedService {

    private static final Logger log = LoggerFactory.getLogger(DataSeedServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeedServiceImpl(UserRepository userRepository,
                               RoleRepository roleRepository,
                               CompanyRepository companyRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void seedIfEmpty() {
        if (roleRepository.count() == 0) {
            log.info("Veritabani bos, varsayilan roller ve kullanicilar olusturuluyor...");

            Role readonly = roleRepository.save(new Role("ROLE_READONLY"));
            Role company = roleRepository.save(new Role("ROLE_COMPANY"));
            Role admin = roleRepository.save(new Role("ROLE_ADMIN"));

            createUserIfNotFound("reader", "reader123", true, Set.of(readonly));
            createUserIfNotFound("company", "company123", true, Set.of(company));
            createUserIfNotFound("admin", "admin123", true, Set.of(admin));
            createUserIfNotFound("passive", "passive123", false, Set.of(company));

            log.info("Varsayilan tohum veriler basariyla eklendi.");
        }
        linkDemoCompanyUser();
    }

    // 'company' kullanicisini bir sirkete baglar (sahiplik kurali icin). Zaten bagliysa bir sey yapmaz.
    private void linkDemoCompanyUser() {
        userRepository.findByUsername("company").ifPresent(user -> {
            if (user.getCompanyId() == null) {
                Company demo = new Company();
                demo.setName("Demo Teknoloji A.S.");
                demo.setSector("Yazilim");
                demo.setContactEmail("demo@teknoloji.com");
                demo.setDescription("company kullanicisina bagli ornek sirket");
                Company saved = companyRepository.save(demo);
                user.setCompanyId(saved.getId());
                log.info("'company' kullanicisi ornek sirkete baglandi (id={})", saved.getId());
            }
        });
    }

    private void createUserIfNotFound(String username, String rawPassword, boolean enabled, Set<Role> roles) {
        if (userRepository.findByUsername(username).isEmpty()) {
            AppUser user = new AppUser(username, passwordEncoder.encode(rawPassword), enabled);
            user.setRoles(roles);
            userRepository.save(user);
        }
    }
}