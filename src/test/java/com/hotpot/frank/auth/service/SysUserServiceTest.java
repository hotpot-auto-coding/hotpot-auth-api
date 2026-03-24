package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotpot.frank.auth.common.exception.BusinessException;
import com.hotpot.frank.auth.dto.LoginDTO;
import com.hotpot.frank.auth.dto.RegisterDTO;
import com.hotpot.frank.auth.entity.SysUser;
import com.hotpot.frank.auth.mapper.SysUserMapper;
import com.hotpot.frank.auth.mapper.SysUserRoleMapper;
import com.hotpot.frank.auth.mapper.SysRoleMapper;
import com.hotpot.frank.auth.security.LoginUser;
import com.hotpot.frank.auth.service.impl.SysUserServiceImpl;
import com.hotpot.frank.auth.utils.JwtUtil;
import com.hotpot.frank.auth.vo.LoginVO;
import com.hotpot.frank.auth.vo.UserInfoVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysUserServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private SysUserRoleMapper sysUserRoleMapper;

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private SysUserServiceImpl sysUserService;

    private SysUser testUser;

    private LoginUser loginUser;

    @BeforeEach
    void setUp() throws Exception {
        Field baseMapperField = SysUserServiceImpl.class.getSuperclass().getDeclaredField("baseMapper");
        baseMapperField.setAccessible(true);
        baseMapperField.set(sysUserService, sysUserMapper);

        testUser = new SysUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);
        testUser.setEnabled(1);
        testUser.setAccountNonExpired(1);
        testUser.setAccountNonLocked(1);
        testUser.setCredentialsNonExpired(1);
        testUser.setDeleted(0);
        testUser.setLoginCount(0);

        loginUser = new LoginUser(testUser, java.util.List.of("system:user:query"));
    }

    @Test
    void testGetByUsername() {
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        SysUser result = sysUserService.getByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(sysUserMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetByUsername_NotFound() {
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SysUser result = sysUserService.getByUsername("nonexistent");

        assertNull(result);
        verify(sysUserMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetByEmail() {
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        SysUser result = sysUserService.getByEmail("test@example.com");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(sysUserMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetByPhone() {
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        SysUser result = sysUserService.getByPhone("13800138000");

        assertNotNull(result);
        assertEquals("13800138000", result.getPhone());
        verify(sysUserMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetUserInfo() {
        when(sysUserMapper.selectById(1L)).thenReturn(testUser);
        lenient().when(sysUserService.getRolesByUserId(1L)).thenReturn(java.util.List.of("ROLE_USER"));
        lenient().when(sysUserService.getPermissionsByUserId(1L)).thenReturn(java.util.List.of("system:user:query"));

        UserInfoVO userInfo = sysUserService.getUserInfo(1L);

        assertNotNull(userInfo);
        assertEquals(1L, userInfo.getId());
        assertEquals("testuser", userInfo.getUsername());
        assertEquals("测试用户", userInfo.getNickname());
        assertEquals("test@example.com", userInfo.getEmail());
        assertEquals("13800138000", userInfo.getPhone());
    }

    @Test
    void testGetUserInfo_NotFound() {
        when(sysUserMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> sysUserService.getUserInfo(999L));
    }

    @Test
    void testLogin_Success() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(loginUser);
        when(jwtUtil.generateAccessToken(1L, "testuser")).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(1L, "testuser")).thenReturn("refresh-token");
        when(jwtUtil.getExpirationFromToken("access-token")).thenReturn(7200L);

        LoginVO loginVO = sysUserService.login(loginDTO);

        assertNotNull(loginVO);
        assertEquals("access-token", loginVO.getAccessToken());
        assertEquals("refresh-token", loginVO.getRefreshToken());
        assertEquals(7200L, loginVO.getExpiresIn());
        assertNotNull(loginVO.getUserInfo());
        assertEquals("testuser", loginVO.getUserInfo().getUsername());
        verify(sysUserMapper, times(1)).updateById(any(SysUser.class));
    }

    @Test
    void testRegister_Success() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password123");
        registerDTO.setNickname("新用户");

        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(sysUserMapper.insert(any(SysUser.class))).thenReturn(1);

        sysUserService.register(registerDTO);

        verify(sysUserMapper, times(1)).insert(any(SysUser.class));
    }

    @Test
    void testRegister_PasswordMismatch() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password456");

        assertThrows(BusinessException.class, () -> sysUserService.register(registerDTO));
    }

    @Test
    void testRegister_UsernameExists() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("existinguser");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password123");

        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        assertThrows(BusinessException.class, () -> sysUserService.register(registerDTO));
    }

    @Test
    void testRegister_EmailExists() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password123");
        registerDTO.setEmail("test@example.com");

        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(null)
                .thenReturn(testUser);

        assertThrows(BusinessException.class, () -> sysUserService.register(registerDTO));
    }

    @Test
    void testRegister_PhoneExists() {
        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("newuser");
        registerDTO.setPassword("password123");
        registerDTO.setConfirmPassword("password123");
        registerDTO.setPhone("13800138000");

        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(null)
                .thenReturn(testUser);

        assertThrows(BusinessException.class, () -> sysUserService.register(registerDTO));
    }

    @Test
    void testLogout() {
        sysUserService.logout("token");
    }

    @Test
    void testRefreshToken_Success() {
        when(jwtUtil.isTokenExpired("refresh-token")).thenReturn(false);
        when(jwtUtil.getUsernameFromToken("refresh-token")).thenReturn("testuser");
        when(jwtUtil.getUserIdFromToken("refresh-token")).thenReturn(1L);
        when(sysUserMapper.selectById(1L)).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(1L, "testuser")).thenReturn("new-access-token");
        when(jwtUtil.generateRefreshToken(1L, "testuser")).thenReturn("new-refresh-token");
        when(jwtUtil.getExpirationFromToken("new-access-token")).thenReturn(7200L);

        LoginVO loginVO = sysUserService.refreshToken("refresh-token");

        assertNotNull(loginVO);
        assertEquals("new-access-token", loginVO.getAccessToken());
        assertEquals("new-refresh-token", loginVO.getRefreshToken());
    }

    @Test
    void testRefreshToken_Expired() {
        when(jwtUtil.isTokenExpired("expired-token")).thenReturn(true);

        assertThrows(BusinessException.class, () -> sysUserService.refreshToken("expired-token"));
    }

    @Test
    void testRefreshToken_UserNotFound() {
        when(jwtUtil.isTokenExpired("refresh-token")).thenReturn(false);
        when(jwtUtil.getUsernameFromToken("refresh-token")).thenReturn("nonexistent");
        when(jwtUtil.getUserIdFromToken("refresh-token")).thenReturn(999L);
        when(sysUserMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> sysUserService.refreshToken("refresh-token"));
    }
}
