package com.ucrbac.module.user.dto;

import com.ucrbac.module.user.enums.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusDTO(
        @NotNull(message = "状态不能为空")
        UserStatus status
) {
}
