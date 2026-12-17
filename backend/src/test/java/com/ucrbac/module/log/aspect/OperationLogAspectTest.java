package com.ucrbac.module.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ucrbac.common.annotation.OperationLog;
import com.ucrbac.module.profile.dto.ChangePasswordDTO;
import com.ucrbac.module.profile.dto.ProfileUpdateDTO;
import com.ucrbac.module.user.enums.Gender;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OperationLogAspectTest {

    private final OperationLogAspect aspect =
            new OperationLogAspect(null, new ObjectMapper().registerModule(new JavaTimeModule()));

    @Test
    void maskSensitiveFields() {
        String json = aspect.serializeArgs(new Object[]{
                new ChangePasswordDTO("Old@123456", "New@123456"),
                new ProfileUpdateDTO("小明", "13800138000", "a@b.com", null, Gender.MALE,
                        LocalDate.of(1990, 1, 1), "hello")
        });

        assertNotNull(json);
        assertTrue(json.contains("\"***\""));
        assertFalse(json.contains("Old@123456"));
        assertFalse(json.contains("New@123456"));
        assertTrue(json.contains("13800138000"));
        assertTrue(json.contains("小明"));
    }

    @Test
    void skipNullArgs() {
        assertNull(aspect.serializeArgs(null));
        assertNull(aspect.serializeArgs(new Object[]{null}));
    }

    /** 验证 @annotation(operationLog) 切点绑定与环绕通知在真实代理下可正常执行 */
    @Test
    void adviceBindsAnnotationAndProceeds() {
        AspectJProxyFactory factory = new AspectJProxyFactory(new DummyService());
        factory.addAspect(aspect);
        DummyService proxy = factory.getProxy();

        assertEquals("ok", proxy.create());
    }

    static class DummyService {

        @OperationLog(module = "测试模块", action = "测试动作")
        public String create() {
            return "ok";
        }
    }
}
