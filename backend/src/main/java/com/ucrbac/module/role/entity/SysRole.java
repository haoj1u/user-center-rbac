package com.ucrbac.module.role.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.role.enums.DataScope;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色实体，对应 sys_role。
 */
@Data
@TableName("sys_role")
public class SysRole {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色编码，内置角色 SUPER_ADMIN / ADMIN / USER，创建后不可修改 */
    private String code;

    private String name;

    private DataScope dataScope;

    private Integer sort;

    private EnableStatus status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
