package com.ucrbac.module.log.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ucrbac.common.PageResult;
import com.ucrbac.common.PageUtils;
import com.ucrbac.module.log.dto.LoginLogQuery;
import com.ucrbac.module.log.dto.OperationLogQuery;
import com.ucrbac.module.log.entity.SysLoginLog;
import com.ucrbac.module.log.entity.SysOperationLog;
import com.ucrbac.module.log.mapper.SysLoginLogMapper;
import com.ucrbac.module.log.mapper.SysOperationLogMapper;
import com.ucrbac.module.log.service.LogService;
import com.ucrbac.module.log.vo.LoginLogVO;
import com.ucrbac.module.log.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperationLogMapper operationLogMapper;

    @Override
    public PageResult<LoginLogVO> pageLoginLogs(LoginLogQuery query) {
        LocalDateTime begin = atStartOfDay(query.startDate());
        LocalDateTime endExclusive = nextDayStart(query.endDate());
        Page<SysLoginLog> page = loginLogMapper.selectPage(PageUtils.of(query.page(), query.size()),
                Wrappers.<SysLoginLog>lambdaQuery()
                        .like(StringUtils.hasText(query.username()), SysLoginLog::getUsername, trim(query.username()))
                        .like(StringUtils.hasText(query.ip()), SysLoginLog::getIp, trim(query.ip()))
                        .eq(query.success() != null, SysLoginLog::getSuccess, query.success())
                        .ge(begin != null, SysLoginLog::getCreatedAt, begin)
                        .lt(endExclusive != null, SysLoginLog::getCreatedAt, endExclusive)
                        .orderByDesc(SysLoginLog::getId));
        return PageResult.of(page, this::toLoginLogVO);
    }

    @Override
    public PageResult<OperationLogVO> pageOperationLogs(OperationLogQuery query) {
        LocalDateTime begin = atStartOfDay(query.startDate());
        LocalDateTime endExclusive = nextDayStart(query.endDate());
        Page<SysOperationLog> page = operationLogMapper.selectPage(PageUtils.of(query.page(), query.size()),
                Wrappers.<SysOperationLog>lambdaQuery()
                        .like(StringUtils.hasText(query.username()), SysOperationLog::getUsername, trim(query.username()))
                        .like(StringUtils.hasText(query.module()), SysOperationLog::getModule, trim(query.module()))
                        .eq(query.success() != null, SysOperationLog::getSuccess, query.success())
                        .ge(begin != null, SysOperationLog::getCreatedAt, begin)
                        .lt(endExclusive != null, SysOperationLog::getCreatedAt, endExclusive)
                        .orderByDesc(SysOperationLog::getId));
        return PageResult.of(page, this::toOperationLogVO);
    }

    private LoginLogVO toLoginLogVO(SysLoginLog entity) {
        LoginLogVO vo = new LoginLogVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setUsername(entity.getUsername());
        vo.setIp(entity.getIp());
        vo.setUserAgent(entity.getUserAgent());
        vo.setSuccess(entity.getSuccess());
        vo.setMessage(entity.getMessage());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private OperationLogVO toOperationLogVO(SysOperationLog entity) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setUsername(entity.getUsername());
        vo.setModule(entity.getModule());
        vo.setAction(entity.getAction());
        vo.setMethod(entity.getMethod());
        vo.setUri(entity.getUri());
        vo.setParams(entity.getParams());
        vo.setIp(entity.getIp());
        vo.setDurationMs(entity.getDurationMs());
        vo.setSuccess(entity.getSuccess());
        vo.setErrorMsg(entity.getErrorMsg());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private static LocalDateTime atStartOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    /** 结束日期按「次日零点前」处理，避免漏掉当天 23:59:59.xxx 的记录 */
    private static LocalDateTime nextDayStart(LocalDate date) {
        return date == null ? null : date.plusDays(1).atStartOfDay();
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
