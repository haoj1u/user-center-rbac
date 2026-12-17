package com.ucrbac.module.log.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 登录日志分页查询条件。startDate / endDate 为闭区间日期（yyyy-MM-dd）。
 */
public record LoginLogQuery(
        Integer page,
        Integer size,
        String username,
        String ip,
        /** 1 成功 0 失败 */
        Integer success,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
) {
}
