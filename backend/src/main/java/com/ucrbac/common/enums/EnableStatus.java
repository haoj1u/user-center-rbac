package com.ucrbac.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 通用启用状态：角色、权限等表的 status 字段统一使用。1 启用 0 禁用。
 */
@Getter
@RequiredArgsConstructor
public enum EnableStatus implements IEnum<Integer> {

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
