package com.fairoptima.controller;

import com.fairoptima.dto.CurrentUserResponse;
import com.fairoptima.security.AppUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Current User", description = "Giris yapan kullanici bilgisi")
public class MeController {

    @GetMapping
    @Operation(summary = "Giris yapan kullanicinin bilgileri",
            description = "Kullanici adi, roller ve varsa bagli oldugu sirketin kimligi")
    public CurrentUserResponse me(Authentication authentication) {
        Long companyId = null;
        if (authentication.getPrincipal() instanceof AppUserPrincipal principal) {
            companyId = principal.getCompanyId();
        }
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();
        return new CurrentUserResponse(authentication.getName(), roles, companyId);
    }
}