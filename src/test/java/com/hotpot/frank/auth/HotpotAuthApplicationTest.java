package com.hotpot.frank.auth;

import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.*;

class HotpotAuthApplicationTest {

    @Test
    void testApplicationInstanceCreation() {
        // 验证应用类能够正常实例化
        HotpotAuthApplication application = new HotpotAuthApplication();
        assertNotNull(application);
    }

    @Test
    void testMapperScanConfiguration() {
        // 验证MapperScan注解配置正确
        MapperScan mapperScanAnnotation = HotpotAuthApplication.class.getAnnotation(MapperScan.class);
        assertNotNull(mapperScanAnnotation);
        assertEquals("com.hotpot.frank.auth.mapper", mapperScanAnnotation.value()[0]);
    }

    @Test
    void testSpringBootApplicationAnnotation() {
        // 验证SpringBootApplication注解存在
        SpringBootApplication springBootAnnotation = HotpotAuthApplication.class.getAnnotation(SpringBootApplication.class);
        assertNotNull(springBootAnnotation);
    }

    @Test
    void testClassExists() {
        // 验证应用类存在
        assertNotNull(HotpotAuthApplication.class);
    }
}

