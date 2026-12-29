package com.arkanoid.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 20) String username,
        @NotBlank @Size(max = 72) String password, // BCrypt chỉ nhận tối đa 72 byte
        @NotBlank @Size(max = 30) String nickname
) {
}
