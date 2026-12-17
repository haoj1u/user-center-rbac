package com.ucrbac.module.permission.vo;

import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.enums.PermissionType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 权限管理页的树节点。
 */
@Data
public class PermissionTreeVO {

    private Long id;
    private Long parentId;
    private PermissionType type;
    private String code;
    private String name;
    private String path;
    private String component;
    private String icon;
    private String method;
    private Integer sort;
    private Integer visible;
    private EnableStatus status;
    private List<PermissionTreeVO> children = new ArrayList<>();
}
