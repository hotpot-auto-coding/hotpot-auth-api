package com.hotpot.frank.auth.common.exception;

import com.hotpot.frank.auth.common.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleBusinessException() {
        BusinessException exception = new BusinessException(400, "业务错误信息");

        Result<?> result = globalExceptionHandler.handleBusinessException(exception);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("业务错误信息", result.getMessage());
    }

    @Test
    void testHandleBusinessException_WithDefaultCode() {
        BusinessException exception = new BusinessException("默认业务错误");

        Result<?> result = globalExceptionHandler.handleBusinessException(exception);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("默认业务错误", result.getMessage());
    }

    @Test
    void testHandleValidationException_WithFieldError() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("user", "username", "用户名不能为空");
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldError()).thenReturn(fieldError);

        Result<?> result = globalExceptionHandler.handleValidationException(exception);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("用户名不能为空", result.getMessage());
    }

    @Test
    void testHandleValidationException_WithoutFieldError() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldError()).thenReturn(null);

        Result<?> result = globalExceptionHandler.handleValidationException(exception);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("参数校验失败", result.getMessage());
    }

    @Test
    void testHandleBindException_WithFieldError() {
        BindException exception = mock(BindException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("user", "email", "邮箱格式不正确");
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldError()).thenReturn(fieldError);

        Result<?> result = globalExceptionHandler.handleBindException(exception);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("邮箱格式不正确", result.getMessage());
    }

    @Test
    void testHandleBindException_WithoutFieldError() {
        BindException exception = mock(BindException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldError()).thenReturn(null);

        Result<?> result = globalExceptionHandler.handleBindException(exception);

        assertNotNull(result);
        assertEquals(400, result.getCode());
        assertEquals("参数绑定失败", result.getMessage());
    }

    @Test
    void testHandleException_RuntimeException() {
        RuntimeException exception = new RuntimeException("运行时异常");

        Result<?> result = globalExceptionHandler.handleException(exception);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("系统异常，请联系管理员", result.getMessage());
    }

    @Test
    void testHandleException_NullPointerException() {
        NullPointerException exception = new NullPointerException("空指针异常");

        Result<?> result = globalExceptionHandler.handleException(exception);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("系统异常，请联系管理员", result.getMessage());
    }

    @Test
    void testHandleException_GenericException() {
        Exception exception = new Exception("通用异常");

        Result<?> result = globalExceptionHandler.handleException(exception);

        assertNotNull(result);
        assertEquals(500, result.getCode());
        assertEquals("系统异常，请联系管理员", result.getMessage());
    }
}
