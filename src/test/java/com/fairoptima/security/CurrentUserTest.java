package com.fairoptima.security;

import com.fairoptima.exception.ForbiddenException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

class CurrentUserTest {

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void noAuthentication_isRejected() {
        assertThrows(ForbiddenException.class, () -> CurrentUser.assertOwns("a"));
    }

    @Test
    void admin_canActOnAnyRecord() {
        AdminLoginExtension.login("x", "ROLE_ADMIN");
        assertDoesNotThrow(() -> CurrentUser.assertOwns("a"));
    }

    @Test
    void owner_isAllowed() {
        AdminLoginExtension.login("a", "ROLE_COMPANY");
        assertDoesNotThrow(() -> CurrentUser.assertOwns("a"));
    }

    @Test
    void otherUserWithSameRole_isRejected() {
        AdminLoginExtension.login("b", "ROLE_COMPANY");
        assertThrows(ForbiddenException.class, () -> CurrentUser.assertOwns("a"));
    }

    @Test
    void recordWithoutOwner_isRejected() {
        AdminLoginExtension.login("b", "ROLE_COMPANY");
        assertThrows(ForbiddenException.class, () -> CurrentUser.assertOwns(null));
    }
}
