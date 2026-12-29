package com.fairoptima.dto;

import java.util.List;

/** companyId: kullanıcının sahibi olduğu ilk şirket, yoksa null. */
public record CurrentUserResponse(
        String userId,
        String username,
        List<String> roles,
        List<String> scopes,
        Long companyId
) {}
