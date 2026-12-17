package com.ucrbac.module.log.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogVO {

    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String action;
    private String method;
    private String uri;
    private String params;
    private String ip;
    private Long durationMs;
    /** 1 成功 0 失败 */
    private Integer success;
    private String errorMsg;
    private LocalDateTime createdAt;
}
