package com.fairoptima.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Kullanıcı adı boş olamaz")
        @Size(max = 50, message = "Kullanıcı adı en fazla 50 karakter olabilir") String username,

        @NotBlank(message = "Parola boş olamaz")
        @Size(max = 128, message = "Parola en fazla 128 karakter olabilir") String password
) {
    /** Parola yanlışlıkla günlüğe yazılmasın. */
    @Override
    public String toString() {
        return "LoginRequest[username=" + username + ", password=***]";
    }
}
