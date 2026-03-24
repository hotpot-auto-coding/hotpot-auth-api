package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotpot.frank.auth.entity.SysPermission;
import com.hotpot.frank.auth.entity.SysRolePermission;
import com.hotpot.frank.auth.entity.SysUserRole;
import com.hotpot.frank.auth.mapper.SysPermissionMapper;
import com.hotpot.frank.auth.mapper.SysRolePermissionMapper;
import com.hotpot.frank.auth.mapper.SysUserRoleMapper;
import com.hotpot.frank.auth.service.impl.SysPermissionServiceImpl;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SysPermissionServiceTest {

    @Mock
    private SysPermissionMapper sysPermissionMapper;

    @Mock
    private SysUserRoleMapper sysUserRoleMapper;

    @Mock
    private SysRolePermissionMapper sysRolePermissionMapper;

    private SysPermissionServiceImpl sysPermissionService;

    private SysPermission testPermission;

    private SysUserRole userRole;

    private SysRolePermission rolePermission;

    @BeforeEach
    void setUp() throws Exception {
        sysPermissionService = new SysPermissionServiceImpl(sysUserRoleMapper, sysRolePermissionMapper);

        Field baseMapperField = SysPermissionServiceImpl.class.getSuperclass().getDeclaredField("baseMapper");
        baseMapperField.setAccessible(true);
        baseMapperField.set(sysPermissionService, sysPermissionMapper);

        testPermission = new SysPermission();
        testPermission.setId(1L);
        testPermission.setPermissionName("用户查询");
        testPermission.setPermissionCode("system:user:query");
        testPermission.setPermissionType(1);
        testPermission.setParentId(0L);
        testPermission.setSort(1);
        testPermission.setStatus(1);
        testPermission.setDeleted(0);

        userRole = new SysUserRole();
        userRole.setId(1L);
        userRole.setUserId(1L);
        userRole.setRoleId(1L);

        rolePermission = new SysRolePermission();
        rolePermission.setId(1L);
        rolePermission.setRoleId(1L);
        rolePermission.setPermissionId(1L);
    }

    @Test
    void testGetPermissionsByUserId_Success() {
        when(sysUserRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(userRole));
        when(sysRolePermissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(rolePermission));
        when(sysPermissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(testPermission));

        List<SysPermission> permissions = sysPermissionService.getPermissionsByUserId(1L);

        assertNotNull(permissions);
        assertEquals(1, permissions.size());
        assertEquals("用户查询", permissions.get(0).getPermissionName());
        verify(sysUserRoleMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysPermissionMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetPermissionsByUserId_NoRoles() {
        when(sysUserRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<SysPermission> permissions = sysPermissionService.getPermissionsByUserId(1L);

        assertNotNull(permissions);
        assertTrue(permissions.isEmpty());
        verify(sysUserRoleMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, never()).selectList(any(LambdaQueryWrapper.class));
        verify(sysPermissionMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetPermissionsByUserId_NoPermissions() {
        when(sysUserRoleMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(userRole));
        when(sysRolePermissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<SysPermission> permissions = sysPermissionService.getPermissionsByUserId(1L);

        assertNotNull(permissions);
        assertTrue(permissions.isEmpty());
        verify(sysUserRoleMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysRolePermissionMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
        verify(sysPermissionMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetPermissionTree_Success() {
        SysPermission parentPermission = new SysPermission();
        parentPermission.setId(1L);
        parentPermission.setPermissionName("系统管理");
        parentPermission.setParentId(0L);
        parentPermission.setSort(1);
        parentPermission.setDeleted(0);

        SysPermission childPermission = new SysPermission();
        childPermission.setId(2L);
        childPermission.setPermissionName("用户管理");
        childPermission.setParentId(1L);
        childPermission.setSort(1);
        childPermission.setDeleted(0);

        when(sysPermissionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(parentPermission, childPermission));

        List<SysPermission> tree = sysPermissionService.getPermissionTree();

        assertNotNull(tree);
        assertEquals(1, tree.size());
        assertEquals("系统管理", tree.get(0).getPermissionName());
        assertEquals(1, tree.get(0).getChildren().size());
        assertEquals("用户管理", tree.get(0).getChildren().get(0).getPermissionName());
        verify(sysPermissionMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetPermissionTree_Empty() {
        when(sysPermissionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        List<SysPermission> tree = sysPermissionService.getPermissionTree();

        assertNotNull(tree);
        assertTrue(tree.isEmpty());
        verify(sysPermissionMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    void testGetPermissionTree_MultipleLevels() {
        SysPermission rootPermission = new SysPermission();
        rootPermission.setId(1L);
        rootPermission.setPermissionName("系统管理");
        rootPermission.setParentId(0L);
        rootPermission.setSort(1);
        rootPermission.setDeleted(0);

        SysPermission childPermission = new SysPermission();
        childPermission.setId(2L);
        childPermission.setPermissionName("用户管理");
        childPermission.setParentId(1L);
        childPermission.setSort(1);
        childPermission.setDeleted(0);

        SysPermission grandChildPermission = new SysPermission();
        grandChildPermission.setId(3L);
        grandChildPermission.setPermissionName("用户查询");
        grandChildPermission.setParentId(2L);
        grandChildPermission.setSort(1);
        grandChildPermission.setDeleted(0);

        when(sysPermissionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(rootPermission, childPermission, grandChildPermission));

        List<SysPermission> tree = sysPermissionService.getPermissionTree();

        assertNotNull(tree);
        assertEquals(1, tree.size());
        assertEquals("系统管理", tree.get(0).getPermissionName());
        assertEquals(1, tree.get(0).getChildren().size());
        assertEquals("用户管理", tree.get(0).getChildren().get(0).getPermissionName());
        assertEquals(1, tree.get(0).getChildren().get(0).getChildren().size());
        assertEquals("用户查询", tree.get(0).getChildren().get(0).getChildren().get(0).getPermissionName());
    }
}
