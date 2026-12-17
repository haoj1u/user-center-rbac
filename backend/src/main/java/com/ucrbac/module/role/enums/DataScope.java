package com.ucrbac.module.role.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 数据范围，对应 sys_role.data_scope。当前仅做字段落库与展示，过滤逻辑留待后续扩展。
 */
@Getter
@RequiredArgsConstructor
public enum DataScope implements IEnum<Integer> {

    ALL(1, "全部数据"),
    DEPT(2, "本部门数据"),
    SELF(3, "仅本人数据");

    @EnumValue
    @JsonValue
    private final int code;
    private final String label;

    @Override
    public Integer getValue() {
        return code;
    }
}
