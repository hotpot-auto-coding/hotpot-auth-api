package com.hotpot.frank.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SwaggerConfigTest {

    @InjectMocks
    private SwaggerConfig swaggerConfig;

    @Test
    void testCustomOpenAPI() {
        // 执行测试方法
        OpenAPI openAPI = swaggerConfig.customOpenAPI();

        // 验证返回对象不为空
        assertNotNull(openAPI);

        // 验证Info部分
        Info info = openAPI.getInfo();
        assertNotNull(info);
        assertEquals("Hotpot Auth API", info.getTitle());
        assertEquals("1.0.0", info.getVersion());
        assertEquals("Hotpot Auth 后端认证服务API文档", info.getDescription());

        // 验证Contact部分
        Contact contact = info.getContact();
        assertNotNull(contact);
        assertEquals("Hotpot Team", contact.getName());
        assertEquals("support@hotpot.com", contact.getEmail());

        // 验证License部分
        License license = info.getLicense();
        assertNotNull(license);
        assertEquals("Apache 2.0", license.getName());
        assertEquals("https://www.apache.org/licenses/LICENSE-2.0.html", license.getUrl());

        // 验证SecurityRequirements
        assertNotNull(openAPI.getSecurity());
        assertFalse(openAPI.getSecurity().isEmpty());
        SecurityRequirement securityRequirement = openAPI.getSecurity().get(0);
        assertNotNull(securityRequirement);
        assertTrue(securityRequirement.containsKey("Bearer Authentication"));

        // 验证Components中的SecuritySchemes
        assertNotNull(openAPI.getComponents());
        assertNotNull(openAPI.getComponents().getSecuritySchemes());
        assertTrue(openAPI.getComponents().getSecuritySchemes().containsKey("Bearer Authentication"));

        // 验证SecurityScheme配置
        SecurityScheme securityScheme = openAPI.getComponents().getSecuritySchemes().get("Bearer Authentication");
        assertNotNull(securityScheme);
        assertEquals(SecurityScheme.Type.HTTP, securityScheme.getType());
        assertEquals("bearer", securityScheme.getScheme());
        assertEquals("JWT", securityScheme.getBearerFormat());
        assertEquals("请输入JWT Token，格式：Bearer {token}", securityScheme.getDescription());
    }

    @Test
    void testSwaggerConfig_InstanceCreation() {
        // 验证SwaggerConfig实例可以正常创建
        SwaggerConfig newInstance = new SwaggerConfig();
        assertNotNull(newInstance);
    }

    @Test
    void testCustomOpenAPI_ReturnsDifferentInstances() {
        // 验证每次调用都返回新的实例
        OpenAPI instance1 = swaggerConfig.customOpenAPI();
        OpenAPI instance2 = swaggerConfig.customOpenAPI();

        assertNotNull(instance1);
        assertNotNull(instance2);
        assertNotSame(instance1, instance2);

        // 验证两个实例的配置相同
        assertEquals(instance1.getInfo().getTitle(), instance2.getInfo().getTitle());
        assertEquals(instance1.getInfo().getVersion(), instance2.getInfo().getVersion());
    }
}
