package com.ucrbac.module.log.aspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ucrbac.common.WebUtils;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.log.entity.SysOperationLog;
import com.ucrbac.module.log.mapper.SysOperationLogMapper;
import com.ucrbac.security.LoginUser;
import com.ucrbac.security.SecurityUtils;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 操作日志切面：环绕标注了 {@link OperationLog} 的 Controller 方法，结束后写库。
 * 日志写入的任何异常只打 warn，不影响业务返回；参数中的密码 / 令牌类字段统一脱敏为 ***。
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private static final Pattern SENSITIVE_KEY = Pattern.compile("(?i).*(password|secret|token).*");
    private static final String MASK = "***";
    private static final int MAX_PARAMS_LENGTH = 4000;
    private static final int MAX_ERROR_LENGTH = 500;
    private static final int MAX_URI_LENGTH = 200;
    private static final int SUCCESS = 1;
    private static final int FAILURE = 0;

    private final SysOperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String errorMsg = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            success = false;
            errorMsg = truncate(throwable.getMessage(), MAX_ERROR_LENGTH);
            throw throwable;
        } finally {
            try {
                saveLog(joinPoint, operationLog, success, errorMsg, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("保存操作日志失败: {}", e.getMessage());
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperationLog operationLog,
                         boolean success, String errorMsg, long durationMs) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        SysOperationLog entity = new SysOperationLog();
        LoginUser loginUser = SecurityUtils.currentUser();
        if (loginUser != null) {
            entity.setUserId(loginUser.userId());
            entity.setUsername(loginUser.username());
        }
        entity.setModule(operationLog.module());
        entity.setAction(operationLog.action());
        entity.setMethod(request.getMethod());
        entity.setUri(truncate(request.getRequestURI(), MAX_URI_LENGTH));
        entity.setParams(serializeArgs(joinPoint.getArgs()));
        entity.setIp(WebUtils.getClientIp(request));
        entity.setDurationMs(durationMs);
        entity.setSuccess(success ? SUCCESS : FAILURE);
        entity.setErrorMsg(errorMsg);
        operationLogMapper.insert(entity);
    }

    /**
     * 请求参数序列化为 JSON 并脱敏，跳过 Servlet / 上传文件 / 校验结果等不可序列化的参数。
     */
    String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        List<Object> loggable = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null || arg instanceof ServletRequest || arg instanceof ServletResponse
                    || arg instanceof BindingResult || arg instanceof MultipartFile) {
                continue;
            }
            loggable.add(arg);
        }
        if (loggable.isEmpty()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.valueToTree(loggable);
            mask(node);
            return truncate(objectMapper.writeValueAsString(node), MAX_PARAMS_LENGTH);
        } catch (Exception e) {
            log.debug("操作日志参数序列化失败: {}", e.getMessage());
            return null;
        }
    }

    private void mask(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            List<String> fieldNames = new ArrayList<>();
            objectNode.fieldNames().forEachRemaining(fieldNames::add);
            for (String fieldName : fieldNames) {
                if (SENSITIVE_KEY.matcher(fieldName).matches()) {
                    objectNode.put(fieldName, MASK);
                } else {
                    mask(objectNode.get(fieldName));
                }
            }
        } else if (node != null && node.isArray()) {
            node.forEach(this::mask);
        }
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
