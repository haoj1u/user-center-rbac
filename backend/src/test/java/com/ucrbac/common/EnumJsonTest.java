package com.ucrbac.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucrbac.common.enums.EnableStatus;
import com.ucrbac.module.permission.enums.PermissionType;
import com.ucrbac.module.role.enums.DataScope;
import com.ucrbac.module.user.enums.Gender;
import com.ucrbac.module.user.enums.UserStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 校验所有业务枚举按码值（smallint）序列化 / 反序列化，前端传数字即可。
 */
class EnumJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void serializeEnumsAsCode() throws Exception {
        assertEquals("1", mapper.writeValueAsString(UserStatus.ENABLED));
        assertEquals("0", mapper.writeValueAsString(UserStatus.DISABLED));
        assertEquals("1", mapper.writeValueAsString(Gender.MALE));
        assertEquals("1", mapper.writeValueAsString(EnableStatus.ENABLED));
        assertEquals("3", mapper.writeValueAsString(DataScope.SELF));
        assertEquals("2", mapper.writeValueAsString(PermissionType.MENU));
    }

    @Test
    void deserializeEnumsFromCode() throws Exception {
        assertEquals(UserStatus.DISABLED, mapper.readValue("0", UserStatus.class));
        assertEquals(UserStatus.ENABLED, mapper.readValue("1", UserStatus.class));
        assertEquals(Gender.FEMALE, mapper.readValue("2", Gender.class));
        assertEquals(EnableStatus.DISABLED, mapper.readValue("0", EnableStatus.class));
        assertEquals(DataScope.DEPT, mapper.readValue("2", DataScope.class));
        assertEquals(PermissionType.API, mapper.readValue("4", PermissionType.class));
    }
}
