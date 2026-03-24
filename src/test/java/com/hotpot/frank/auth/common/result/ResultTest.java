package com.hotpot.frank.auth.common.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void testConstructor_Default() {
        Result<String> result = new Result<>();
        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertNull(result.getCode());
        assertNull(result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testConstructor_WithParameters() {
        Integer code = 200;
        String message = "操作成功";
        String data = "test data";

        Result<String> result = new Result<>(code, message, data);

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(code, result.getCode());
        assertEquals(message, result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    void testSuccess_WithoutData() {
        Result<String> result = Result.success();

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testSuccess_WithData() {
        String data = "test data";
        Result<String> result = Result.success(data);

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    void testSuccess_WithMessageAndData() {
        String message = "自定义成功消息";
        String data = "test data";
        Result<String> result = Result.success(message, data);

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(200, result.getCode());
        assertEquals(message, result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    void testError_Default() {
        Result<String> result = Result.error();

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(500, result.getCode());
        assertEquals("操作失败", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testError_WithMessage() {
        String message = "自定义错误消息";
        Result<String> result = Result.error(message);

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(500, result.getCode());
        assertEquals(message, result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testError_WithCodeAndMessage() {
        Integer code = 400;
        String message = "参数错误";
        Result<String> result = Result.error(code, message);

        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertTrue(result.getTimestamp() > 0);
        assertEquals(code, result.getCode());
        assertEquals(message, result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testSuccess_WithDifferentDataTypes() {
        // 测试字符串类型
        Result<String> stringResult = Result.success("string data");
        assertEquals("string data", stringResult.getData());

        // 测试整数类型
        Result<Integer> intResult = Result.success(123);
        assertEquals(123, intResult.getData());

        // 测试布尔类型
        Result<Boolean> booleanResult = Result.success(true);
        assertTrue(booleanResult.getData());
    }

    @Test
    void testError_WithNegativeCode() {
        Integer code = -100;
        String message = "自定义错误";
        Result<String> result = Result.error(code, message);

        assertEquals(code, result.getCode());
        assertEquals(message, result.getMessage());
    }

    @Test
    void testTimestamp_IsSet() {
        Result<String> result1 = Result.success();
        Result<String> result2 = Result.success();

        assertNotNull(result1.getTimestamp());
        assertNotNull(result2.getTimestamp());
        assertTrue(result1.getTimestamp() > 0);
        assertTrue(result2.getTimestamp() > 0);
        // 时间戳应该不同（除非在同一毫秒内创建）
        assertTrue(result2.getTimestamp() >= result1.getTimestamp());
    }
}
