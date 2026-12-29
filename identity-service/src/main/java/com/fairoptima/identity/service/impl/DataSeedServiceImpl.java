package com.fairoptima.identity.service.impl;

import com.fairoptima.identity.entity.AppUser;
import com.fairoptima.identity.entity.Permission;
import com.fairoptima.identity.entity.Role;
import com.fairoptima.identity.repository.RoleRepository;
import com.fairoptima.identity.repository.UserRepository;
import com.fairoptima.identity.service.DataSeedService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Boş veritabanına rolleri, yetkileri ve değerlendirme hesaplarını ekler. */
@Service
public class DataSeedServiceImpl implements DataSeedService {

    private static final Logger log = LoggerFactory.getLogger(DataSeedServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeedServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void seedIfEmpty() {
        if (roleRepository.count() > 0) {
            return;
        }
        Map<String, Permission> permissions = new HashMap<>();
        // record:read-all / write-all yoksa kullanıcı yalnızca kendi kayıtlarına erişir
        Role readonly = role("READONLY", permissions,
                "catalog:read", "company:read", "reservation:read", "record:read-all");
        Role company = role("COMPANY", permissions,
                "catalog:read", "company:read", "company:profile", "company:write",
                "reservation:read", "reservation:write", "reservation:delete", "ai:use");
        Role staff = role("STAFF", permissions,
                "catalog:read", "catalog:write", "company:read", "company:profile",
                "reservation:read", "reservation:approve", "record:read-all", "ai:use", "docs:staff");
        Role admin = role("ADMIN", permissions,
                "catalog:read", "catalog:write", "catalog:delete",
                "company:read", "company:profile", "company:write", "company:delete",
                "reservation:read", "reservation:write", "reservation:approve", "reservation:delete",
                "record:read-all", "record:write-all", "ai:use", "docs:staff");

        // UUID'ler sabit: ana API'nin örnek şirketleri bu kimliklere bağlanır
        user("00000000-0000-4000-8000-000000000001", "admin", true, admin);
        user("00000000-0000-4000-8000-000000000002", "company", true, company);
        user("00000000-0000-4000-8000-000000000003", "company2", true, company);
        user("00000000-0000-4000-8000-000000000004", "staff", true, staff);
        user("00000000-0000-4000-8000-000000000005", "reader", true, readonly);
        user("00000000-0000-4000-8000-000000000006", "passive", false, company);
        log.info("Roller, yetkiler ve degerlendirme hesaplari olusturuldu");
    }

    private Role role(String name, Map<String, Permission> known, String... permissionNames) {
        Set<Permission> permissions = Stream.of(permissionNames)
                .map(p -> known.computeIfAbsent(p, this::permission))
                .collect(Collectors.toSet());
        Role role = new Role(name, permissions);
        roleRepository.save(role);
        return role;
    }

    private Permission permission(String name) {
        Permission permission = new Permission(name);
        roleRepository.save(permission);
        return permission;
    }

    // Değerlendirme parolası: kullanıcı adı + "123" (README'de yazılıdır)
    private void user(String id, String username, boolean enabled, Role role) {
        userRepository.save(new AppUser(id, username, passwordEncoder.encode(username + "123"), enabled, Set.of(role)));
    }
}
