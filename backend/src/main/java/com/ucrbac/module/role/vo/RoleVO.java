package com.ucrbac.module.role.vo;

import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.role.enums.DataScope;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色信息。permissionIds 仅在详情接口回填，列表接口为 null。
 */
@Data
public class RoleVO {

    private Long id;
    private String code;
    private String name;
    private DataScope dataScope;
    private Integer sort;
    private EnableStatus status;
    private String remark;
    private LocalDateTime createdAt;
    private List<Long> permissionIds;
}
