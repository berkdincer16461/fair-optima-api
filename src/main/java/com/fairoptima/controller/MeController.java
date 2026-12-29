package com.fairoptima.controller;

import com.fairoptima.dto.CurrentUserResponse;
import com.fairoptima.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Current User", description = "Token sahibinin bilgileri")
public class MeController {

    private final CompanyService companyService;

    public MeController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    @Operation(summary = "Token sahibinin bilgileri",
            description = "Kimlik (sub), kullanici adi, roller, kapsamlar ve varsa sahibi oldugu sirketin kimligi")
    public CurrentUserResponse me(JwtAuthenticationToken authentication) {
        return new CurrentUserResponse(
                authentication.getName(),
                authentication.getToken().getClaimAsString("preferred_username"),
                withPrefix(authentication, "ROLE_"),
                withPrefix(authentication, "SCOPE_").stream().map(s -> s.substring("SCOPE_".length())).toList(),
                companyService.findOwnCompanyId());
    }

    private static List<String> withPrefix(JwtAuthenticationToken authentication, String prefix) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith(prefix))
                .sorted()
                .toList();
    }
}
