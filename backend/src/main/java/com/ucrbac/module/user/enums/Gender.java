package com.ucrbac.module.user.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 性别，对应 sys_user.gender。
 */
@Getter
@RequiredArgsConstructor
public enum Gender implements IEnum<Integer> {

    UNKNOWN(0, "未知"),
    MALE(1, "男"),
    FEMALE(2, "女");

    @EnumValue
    @JsonValue
    private final int code;
    private final String label;

    @Override
    public Integer getValue() {
        return code;
    }
}
