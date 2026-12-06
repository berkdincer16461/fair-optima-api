package com.fairoptima.security;

import com.fairoptima.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CurrentUserTest {

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void login(Long companyId, String... roles) {
        List<SimpleGrantedAuthority> authorities = Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList();
        AppUserPrincipal principal = new AppUserPrincipal("user", "secret", true, authorities, companyId);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, authorities));
    }

    @Test
    void noAuthentication_isAllowed() {
        assertDoesNotThrow(() -> CurrentUser.assertOwnsCompany(5L));
    }

    @Test
    void admin_canActOnAnyCompany() {
        login(null, "ROLE_ADMIN");
        assertDoesNotThrow(() -> CurrentUser.assertOwnsCompany(5L));
    }

    @Test
    void companyUser_ownCompany_isAllowed() {
        login(5L, "ROLE_COMPANY");
        assertDoesNotThrow(() -> CurrentUser.assertOwnsCompany(5L));
    }

    @Test
    void companyUser_otherCompany_throwsForbidden() {
        login(5L, "ROLE_COMPANY");
        assertThrows(ForbiddenException.class, () -> CurrentUser.assertOwnsCompany(6L));
    }

    @Test
    void companyUser_withoutCompany_throwsForbidden() {
        login(null, "ROLE_COMPANY");
        assertThrows(ForbiddenException.class, () -> CurrentUser.assertOwnsCompany(5L));
    }
}