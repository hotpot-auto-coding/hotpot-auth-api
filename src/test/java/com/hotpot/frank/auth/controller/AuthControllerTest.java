package com.hotpot.frank.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotpot.frank.auth.dto.LoginDTO;
import com.hotpot.frank.auth.dto.RegisterDTO;
import com.hotpot.frank.auth.service.SysUserService;
import com.hotpot.frank.auth.utils.JwtUtil;
import com.hotpot.frank.auth.vo.LoginVO;
import com.hotpot.frank.auth.vo.UserInfoVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private SysUserService sysUserService;

    @Mock
    private JwtUtil jwtUtil;

    private AuthController authController;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    private LoginDTO loginDTO;

    private RegisterDTO registerDTO;

    private LoginVO loginVO;

    @BeforeEach
    void setUp() {
        authController = new AuthController(sysUserService, jwtUtil);
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();

        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("123456");

        registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("123456");
        registerDTO.setConfirmPassword("123456");
        registerDTO.setEmail("newuser@example.com");
        registerDTO.setNickname("新用户");

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(1L);
        userInfo.setUsername("testuser");
        userInfo.setNickname("测试用户");
        userInfo.setEmail("test@example.com");
        userInfo.setPhone("13800138000");
        userInfo.setRoles(List.of("ROLE_USER"));
        userInfo.setPermissions(List.of("system:user:query"));

        loginVO = new LoginVO();
        loginVO.setAccessToken("test-access-token");
        loginVO.setRefreshToken("test-refresh-token");
        loginVO.setExpiresIn(7200L);
        loginVO.setUserInfo(userInfo);
    }

    @Test
    void testGetUserInfo() throws Exception {
        when(sysUserService.getUserInfo(anyLong())).thenReturn(loginVO.getUserInfo());

        mockMvc.perform(get("/auth/user-info")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"));
    }

    @Test
    void testLogin_Success() throws Exception {
        when(sysUserService.login(any(LoginDTO.class))).thenReturn(loginVO);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.expiresIn").exists())
                .andExpect(jsonPath("$.data.userInfo.username").value("testuser"));
    }

    @Test
    void testRegister_Success() throws Exception {
        doNothing().when(sysUserService).register(any(RegisterDTO.class));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("注册成功"));
    }

    @Test
    void testLogout_Success() throws Exception {
        doNothing().when(sysUserService).logout(anyString());

        mockMvc.perform(post("/auth/logout")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("登出成功"));
    }

    @Test
    void testRefreshToken_Success() throws Exception {
        when(sysUserService.refreshToken(anyString())).thenReturn(loginVO);

        mockMvc.perform(post("/auth/refresh-token")
                        .param("refreshToken", "test-refresh-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists());
    }
}
