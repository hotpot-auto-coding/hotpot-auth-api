package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotpot.frank.auth.entity.SysRole;
import com.hotpot.frank.auth.entity.SysRolePermission;
import com.hotpot.frank.auth.entity.SysUserRole;
import com.hotpot.frank.auth.mapper.SysRoleMapper;
import com.hotpot.frank.auth.mapper.SysRolePermissionMapper;
import com.hotpot.frank.auth.mapper.SysUserRoleMapper;
import com.hotpot.frank.auth.service.impl.SysRoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysRoleServiceTest {

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private SysUserRoleMapper sysUserRoleMapper;

    @Mock
    private SysRolePermissionMapper sysRolePermissionMapper;

    private SysRoleServiceImpl sysRoleService;

    private SysRole testRole;

    private SysUserRole userRole;

    @BeforeEach
    void setUp() throws Exception {
        sysRoleService = new SysRoleServiceImpl(sysUserRoleMapper, sysRolePermissionMapper);

        Field baseMapperField = SysRoleServiceImpl.class.getSuperclass().getDeclaredField("baseMapper");
        baseMapperField.setAccessible(true);
        baseMapperField.set(sysRoleService, sysRoleMapper);

        testRole = new SysRole();
        testRole.setId(1L);
        testRole.setRoleName("ROLE_USER");
        testRole.setRoleCode("ROLE_USER");
        testRole.setDescription("普通用户");
        testRole.setSort(1);
        testRole.setStatus(1);

        userRole = new SysUserRole();
        userRole.setId(1L);
        userRole.setUserId(1L);
        userRole.setRoleId(1L);
    }

    @Test
    void testGetRolesByUserId_Success() {
        when(sysUserRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(userRole));
        when(sysRoleMapper.selectById(1L)).thenReturn(testRole);

        List<SysRole> roles = sysRoleService.getRolesByUserId(1L);

        assertNotNull(roles);
        assertEquals(1, roles.size());
        assertEquals("ROLE_USER", roles.get(0).getRoleName());
        verify(sysUserRoleMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysRoleMapper, times(1)).selectById(1L);
    }

    @Test
    void testGetRolesByUserId_Empty() {
        when(sysUserRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<SysRole> roles = sysRoleService.getRolesByUserId(1L);

        assertNotNull(roles);
        assertTrue(roles.isEmpty());
        verify(sysUserRoleMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysRoleMapper, never()).selectById(anyLong());
    }

    @Test
    void testAssignPermissions_Success() {
        when(sysRolePermissionMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);
        when(sysRolePermissionMapper.insert(any(SysRolePermission.class))).thenReturn(1);

        sysRoleService.assignPermissions(1L, List.of(1L, 2L, 3L));

        verify(sysRolePermissionMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, times(3)).insert(any(SysRolePermission.class));
    }

    @Test
    void testAssignPermissions_EmptyList() {
        when(sysRolePermissionMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        sysRoleService.assignPermissions(1L, List.of());

        verify(sysRolePermissionMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, never()).insert(any(SysRolePermission.class));
    }

    @Test
    void testAssignPermissions_NullList() {
        when(sysRolePermissionMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        sysRoleService.assignPermissions(1L, null);

        verify(sysRolePermissionMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, never()).insert(any(SysRolePermission.class));
    }
}
