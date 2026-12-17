package com.ucrbac.module.permission.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 权限节点类型，对应 sys_permission.type。
 */
@Getter
@RequiredArgsConstructor
public enum PermissionType implements IEnum<Integer> {

    DIR(1, "目录"),
    MENU(2, "菜单"),
    BUTTON(3, "按钮"),
    API(4, "接口");

    @EnumValue
    @JsonValue
    private final int code;
    private final String label;

    @Override
    public Integer getValue() {
        return code;
    }
}
