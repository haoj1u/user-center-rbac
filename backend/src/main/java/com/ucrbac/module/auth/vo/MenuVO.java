package com.ucrbac.module.auth.vo;

import com.ucrbac.module.permission.enums.PermissionType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点，字段名与前端 MenuItem 类型保持一致。
 */
@Data
public class MenuVO {

    private Long id;
    private Long parentId;
    private PermissionType type;
    private String code;
    private String name;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private List<MenuVO> children = new ArrayList<>();
}
