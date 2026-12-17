package com.ucrbac.module.role.service;

import com.ucrbac.common.PageResult;
import com.ucrbac.module.role.dto.AssignPermissionsDTO;
import com.ucrbac.module.role.dto.RoleCreateDTO;
import com.ucrbac.module.role.dto.RoleQuery;
import com.ucrbac.module.role.dto.RoleUpdateDTO;
import com.ucrbac.module.role.vo.RoleOptionVO;
import com.ucrbac.module.role.vo.RoleVO;

import java.util.List;

public interface RoleService {

    PageResult<RoleVO> page(RoleQuery query);

    List<RoleOptionVO> listOptions();

    RoleVO detail(Long id);

    Long create(RoleCreateDTO dto);

    void update(Long id, RoleUpdateDTO dto);

    void delete(Long id);

    void assignPermissions(Long id, AssignPermissionsDTO dto);
}
