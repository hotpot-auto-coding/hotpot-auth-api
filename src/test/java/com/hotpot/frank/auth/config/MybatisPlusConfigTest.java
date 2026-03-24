package com.hotpot.frank.auth.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MybatisPlusConfigTest {

    @InjectMocks
    private MybatisPlusConfig mybatisPlusConfig;

    @Test
    void testMybatisPlusInterceptor() {
        // 执行测试方法
        MybatisPlusInterceptor interceptor = mybatisPlusConfig.mybatisPlusInterceptor();

        // 验证返回对象不为空
        assertNotNull(interceptor);
    }

    @Test
    void testMybatisPlusConfig_InstanceCreation() {
        // 验证MybatisPlusConfig实例可以正常创建
        MybatisPlusConfig newInstance = new MybatisPlusConfig();
        assertNotNull(newInstance);
    }

    @Test
    void testMybatisPlusInterceptor_ReturnsDifferentInstances() {
        // 验证每次调用都返回新的实例
        MybatisPlusInterceptor instance1 = mybatisPlusConfig.mybatisPlusInterceptor();
        MybatisPlusInterceptor instance2 = mybatisPlusConfig.mybatisPlusInterceptor();

        assertNotNull(instance1);
        assertNotNull(instance2);
        assertNotSame(instance1, instance2);
    }
}
