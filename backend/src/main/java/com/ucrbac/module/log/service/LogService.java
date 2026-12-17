package com.ucrbac.module.log.service;

import com.ucrbac.common.PageResult;
import com.ucrbac.module.log.dto.LoginLogQuery;
import com.ucrbac.module.log.dto.OperationLogQuery;
import com.ucrbac.module.log.vo.LoginLogVO;
import com.ucrbac.module.log.vo.OperationLogVO;

public interface LogService {

    PageResult<LoginLogVO> pageLoginLogs(LoginLogQuery query);

    PageResult<OperationLogVO> pageOperationLogs(OperationLogQuery query);
}
