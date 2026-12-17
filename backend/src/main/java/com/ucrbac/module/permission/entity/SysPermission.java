package com.ucrbac.module.permission.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.enums.PermissionType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限实体（目录 / 菜单 / 按钮 / 接口），对应 sys_permission。
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父级 ID，0 表示根节点 */
    private Long parentId;

    private PermissionType type;

    /** 权限标识，前端按钮与后端 @PreAuthorize 共用 */
    private String code;

    private String name;

    /** 前端路由路径（目录 / 菜单） */
    private String path;

    /** 前端组件路径（菜单） */
    private String component;

    private String icon;

    /** 接口权限对应的 HTTP 方法（type=接口 时使用） */
    private String method;

    private Integer sort;

    /** 1 显示 0 隐藏 */
    private Integer visible;

    private EnableStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
