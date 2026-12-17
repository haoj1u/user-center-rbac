package com.ucrbac.module.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "缺少刷新令牌")
        String refreshToken
) {
}
