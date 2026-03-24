package com.hotpot.frank.auth.security;

import com.hotpot.frank.auth.entity.SysUser;
import com.hotpot.frank.auth.service.SysUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private SysUserService sysUserService;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private String username = "testuser";
    private Long userId = 1L;

    @Test
    void testLoadUserByUsername_UserExists() {
        // 模拟用户数据
        SysUser sysUser = new SysUser();
        sysUser.setId(userId);
        sysUser.setUsername(username);
        sysUser.setPassword("password123");
        sysUser.setEnabled(1);

        // 模拟权限数据
        List<String> permissions = List.of("user:list", "user:create");

        // 设置mock行为
        when(sysUserService.getByUsername(username)).thenReturn(sysUser);
        when(sysUserService.getPermissionsByUserId(userId)).thenReturn(permissions);

        // 执行测试
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // 验证结果
        assertNotNull(userDetails);
        assertTrue(userDetails instanceof LoginUser);
        LoginUser loginUser = (LoginUser) userDetails;
        assertEquals(sysUser, loginUser.getUser());
        assertEquals(permissions, loginUser.getPermissions());
        assertEquals(username, userDetails.getUsername());
        assertEquals(sysUser.getPassword(), userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        
        // 验证mock调用
        verify(sysUserService, times(1)).getByUsername(username);
        verify(sysUserService, times(1)).getPermissionsByUserId(userId);
    }

    @Test
    void testLoadUserByUsername_UserNotFound() {
        // 设置mock行为：用户不存在
        when(sysUserService.getByUsername(username)).thenReturn(null);

        // 执行测试并验证异常
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, 
            () -> userDetailsService.loadUserByUsername(username));

        assertEquals("用户不存在", exception.getMessage());
        
        // 验证mock调用
        verify(sysUserService, times(1)).getByUsername(username);
        verify(sysUserService, never()).getPermissionsByUserId(anyLong());
    }

    @Test
    void testLoadUserByUsername_WithEmptyPermissions() {
        // 模拟用户数据
        SysUser sysUser = new SysUser();
        sysUser.setId(userId);
        sysUser.setUsername(username);
        sysUser.setPassword("password123");
        sysUser.setEnabled(1);

        // 模拟空权限列表
        List<String> emptyPermissions = List.of();

        // 设置mock行为
        when(sysUserService.getByUsername(username)).thenReturn(sysUser);
        when(sysUserService.getPermissionsByUserId(userId)).thenReturn(emptyPermissions);

        // 执行测试
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // 验证结果
        assertNotNull(userDetails);
        assertTrue(userDetails instanceof LoginUser);
        LoginUser loginUser = (LoginUser) userDetails;
        assertEquals(sysUser, loginUser.getUser());
        assertEquals(emptyPermissions, loginUser.getPermissions());
        
        // 验证mock调用
        verify(sysUserService, times(1)).getByUsername(username);
        verify(sysUserService, times(1)).getPermissionsByUserId(userId);
    }
}
