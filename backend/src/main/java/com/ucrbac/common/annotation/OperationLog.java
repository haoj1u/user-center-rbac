package com.ucrbac.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要记录操作日志（sys_operation_log）的接口方法。
 * 由 OperationLogAspect 在方法结束后异步落库，失败不影响主流程。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /** 模块名，如「用户管理」 */
    String module();

    /** 动作名，如「新增用户」 */
    String action();
}
