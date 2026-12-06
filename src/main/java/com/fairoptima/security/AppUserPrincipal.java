package com.fairoptima.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * Spring Security kullanicisina, kullanicinin bagli oldugu sirketin kimligini ekler.
 */
public class AppUserPrincipal extends User {

    private final Long companyId;

    public AppUserPrincipal(String username, String password, boolean enabled,
                            Collection<? extends GrantedAuthority> authorities, Long companyId) {
        super(username, password, enabled, true, true, true, authorities);
        this.companyId = companyId;
    }

    public Long getCompanyId() {
        return companyId;
    }
}