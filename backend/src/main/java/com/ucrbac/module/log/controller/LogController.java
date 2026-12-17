package com.ucrbac.module.log.controller;

import com.ucrbac.common.PageResult;
import com.ucrbac.common.R;
import com.ucrbac.module.log.dto.LoginLogQuery;
import com.ucrbac.module.log.dto.OperationLogQuery;
import com.ucrbac.module.log.service.LogService;
import com.ucrbac.module.log.vo.LoginLogVO;
import com.ucrbac.module.log.vo.OperationLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "系统管理-日志")
@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @Operation(summary = "登录日志分页列表")
    @PreAuthorize("hasAuthority('system:log:login')")
    @GetMapping("/login-logs")
    public R<PageResult<LoginLogVO>> loginLogs(LoginLogQuery query) {
        return R.ok(logService.pageLoginLogs(query));
    }

    @Operation(summary = "操作日志分页列表")
    @PreAuthorize("hasAuthority('system:log:operation')")
    @GetMapping("/operation-logs")
    public R<PageResult<OperationLogVO>> operationLogs(OperationLogQuery query) {
        return R.ok(logService.pageOperationLogs(query));
    }
}
