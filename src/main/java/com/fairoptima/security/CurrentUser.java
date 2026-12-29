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

    /**
     * Okuma sorgularına eklenecek sahip kısıtı.
     * null: kısıt yok (record:read-all). Dolu: yalnızca bu kişinin kayıtları.
     */
    public static String readFilter() {
        return hasScope("record:read-all") ? null : subject();
    }

    /** Değiştirme sorgularına eklenecek sahip kısıtı. Her kaydı okuyabilen, her kaydı değiştiremez. */
    public static String writeFilter() {
        return hasScope("record:write-all") ? null : subject();
    }

    /** STAFF düzeyindeki belgeler aramaya dahil edilsin mi? */
    public static boolean canReadStaffDocuments() {
        return hasScope("docs:staff");
    }

    private static boolean hasScope(String scope) {
        return authentication().getAuthorities().stream()
                .anyMatch(a -> ("SCOPE_" + scope).equals(a.getAuthority()));
    }

    private static Authentication authentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ForbiddenException("Bu işlem için doğrulanmış kullanıcı gerekli.");
        }
        return auth;
    }
}
