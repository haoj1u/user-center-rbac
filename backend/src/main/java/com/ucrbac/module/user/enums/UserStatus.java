package com.ucrbac.module.user.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 用户状态，对应 sys_user.status。
 */
@Getter
@RequiredArgsConstructor
public enum UserStatus implements IEnum<Integer> {

    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    @EnumValue
    @JsonValue
    private final int code;
    private final String label;

    @Override
    public Integer getValue() {
        return code;
    }
}
