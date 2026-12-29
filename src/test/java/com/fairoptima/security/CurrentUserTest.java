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
        assertThrows(ForbiddenException.class, CurrentUser::readFilter);
        assertThrows(ForbiddenException.class, CurrentUser::writeFilter);
    }

    @Test
    void ordinaryUser_isLimitedToOwnRecords() {
        AdminLoginExtension.login("a", "SCOPE_reservation:read", "SCOPE_reservation:write");
        assertEquals("a", CurrentUser.readFilter());
        assertEquals("a", CurrentUser.writeFilter());
    }

    @Test
    void readAll_doesNotGrantWriteAll() {
        AdminLoginExtension.login("staff", "SCOPE_record:read-all");
        assertNull(CurrentUser.readFilter());
        assertEquals("staff", CurrentUser.writeFilter());
    }

    @Test
    void writeAll_hasNoOwnerLimit() {
        AdminLoginExtension.login("admin", "SCOPE_record:read-all", "SCOPE_record:write-all");
        assertNull(CurrentUser.writeFilter());
    }
}
