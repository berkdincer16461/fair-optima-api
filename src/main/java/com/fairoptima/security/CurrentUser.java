package com.fairoptima.security;

import com.fairoptima.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Sirket sahipligi kontrolu: ROLE_COMPANY kullanicisi yalnizca kendi sirketinin kayitlari uzerinde islem yapabilir.
 * ADMIN muaftir. Guvenlik baglami yoksa (ornegin birim testleri) kontrol atlanir.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static void assertOwnsCompany(Long companyId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return;
        }
        if (hasRole(auth, "ROLE_ADMIN") || !hasRole(auth, "ROLE_COMPANY")) {
            return;
        }
        Long ownCompanyId = null;
        if (auth.getPrincipal() instanceof AppUserPrincipal principal) {
            ownCompanyId = principal.getCompanyId();
        }
        if (ownCompanyId == null || !ownCompanyId.equals(companyId)) {
            throw new ForbiddenException("Yalnizca kendi sirketinize ait kayitlar uzerinde islem yapabilirsiniz.");
        }
    }

    private static boolean hasRole(Authentication auth, String role) {
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}