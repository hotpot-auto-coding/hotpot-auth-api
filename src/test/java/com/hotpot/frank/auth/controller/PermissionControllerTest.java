package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.entity.SysPermission;
import com.hotpot.frank.auth.service.SysPermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PermissionControllerTest {

    @Mock
    private SysPermissionService sysPermissionService;

    @InjectMocks
    private PermissionController permissionController;

    private MockMvc mockMvc;

    private SysPermission testPermission;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(permissionController).build();

        testPermission = new SysPermission();
        testPermission.setId(1L);
        testPermission.setPermissionName("用户查询");
        testPermission.setPermissionCode("system:user:query");
        testPermission.setPermissionType(1);
        testPermission.setPath("/users");
        testPermission.setSort(1);
        testPermission.setStatus(1);
    }

    @Test
    void testList_Success() throws Exception {
        Page<SysPermission> page = new Page<>(1, 10);
        when(sysPermissionService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/permissions")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    void testList_WithSearch() throws Exception {
        Page<SysPermission> page = new Page<>(1, 10);
        when(sysPermissionService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/permissions")
                        .param("current", "1")
                        .param("size", "10")
                        .param("permissionName", "用户"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetTree_Success() throws Exception {
        when(sysPermissionService.getPermissionTree()).thenReturn(List.of(testPermission));

        mockMvc.perform(get("/permissions/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetById_Success() throws Exception {
        when(sysPermissionService.getById(1L)).thenReturn(testPermission);

        mockMvc.perform(get("/permissions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.permissionName").value("用户查询"));
    }

    @Test
    void testCreate_Success() throws Exception {
        when(sysPermissionService.save(any(SysPermission.class))).thenReturn(true);

        mockMvc.perform(post("/permissions")
                        .contentType("application/json")
                        .content("{\"permissionName\":\"用户新增\",\"permissionCode\":\"system:user:add\",\"permissionType\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));

        verify(sysPermissionService, times(1)).save(any(SysPermission.class));
    }

    @Test
    void testUpdate_Success() throws Exception {
        when(sysPermissionService.updateById(any(SysPermission.class))).thenReturn(true);

        mockMvc.perform(put("/permissions/1")
                        .contentType("application/json")
                        .content("{\"permissionName\":\"用户查询更新\",\"permissionCode\":\"system:user:query\",\"permissionType\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));

        verify(sysPermissionService, times(1)).updateById(any(SysPermission.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        when(sysPermissionService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/permissions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        verify(sysPermissionService, times(1)).removeById(1L);
    }
}
