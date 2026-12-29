package com.fairoptima.security;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

/** Servis testlerini ADMIN kimliğiyle çalıştırır; kimliksiz çağrılar artık reddedilir. */
public class AdminLoginExtension implements BeforeEachCallback, AfterEachCallback {

    public static void login(String subject, String... authorities) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                subject, null, AuthorityUtils.createAuthorityList(authorities)));
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        login("admin-sub", "SCOPE_record:read-all", "SCOPE_record:write-all");
    }

    @Override
    public void afterEach(ExtensionContext context) {
        SecurityContextHolder.clearContext();
    }
}
