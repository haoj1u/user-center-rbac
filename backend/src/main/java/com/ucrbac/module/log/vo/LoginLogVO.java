package com.ucrbac.module.log.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LoginLogVO {

    private Long id;
    private Long userId;
    private String username;
    private String ip;
    private String userAgent;
    /** 1 成功 0 失败 */
    private Integer success;
    private String message;
    private LocalDateTime createdAt;
}
