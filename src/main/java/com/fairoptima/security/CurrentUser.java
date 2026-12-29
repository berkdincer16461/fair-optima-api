package com.fairoptima.security;

import com.fairoptima.exception.ForbiddenException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Doğrulanmış token'daki kullanıcı. Kimlik her zaman sub değerinden alınır, istek gövdesinden asla.
 * Kimlik yoksa işlem reddedilir (varsayılan: kapalı).
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    /** JWT'deki sub: kullanıcının değişmeyen kimliği. */
    public static String subject() {
        return authentication().getName();
    }

    /** ADMIN bütün kayıtlarda, diğerleri yalnızca kendilerine ait kayıtlarda işlem yapabilir. */
    public static void assertOwns(String ownerSubject) {
        if (!hasRole("ADMIN") && !subject().equals(ownerSubject)) {
            throw new ForbiddenException("Yalnızca kendi şirketinize ait kayıtlar üzerinde işlem yapabilirsiniz.");
        }
    }

    private static boolean hasRole(String role) {
        return authentication().getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + role).equals(a.getAuthority()));
    }

    private static Authentication authentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ForbiddenException("Bu işlem için doğrulanmış kullanıcı gerekli.");
        }
        return auth;
    }
}
