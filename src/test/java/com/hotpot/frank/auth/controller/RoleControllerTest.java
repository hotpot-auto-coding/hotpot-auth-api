package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.entity.SysRole;
import com.hotpot.frank.auth.service.SysRoleService;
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
class RoleControllerTest {

    @Mock
    private SysRoleService sysRoleService;

    @InjectMocks
    private RoleController roleController;

    private MockMvc mockMvc;

    private SysRole testRole;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(roleController).build();

        testRole = new SysRole();
        testRole.setId(1L);
        testRole.setRoleName("ROLE_USER");
        testRole.setRoleCode("ROLE_USER");
        testRole.setDescription("普通用户");
        testRole.setSort(1);
        testRole.setStatus(1);
    }

    @Test
    void testList_Success() throws Exception {
        Page<SysRole> page = new Page<>(1, 10);
        when(sysRoleService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/roles")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    void testList_WithSearch() throws Exception {
        Page<SysRole> page = new Page<>(1, 10);
        when(sysRoleService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/roles")
                        .param("current", "1")
                        .param("size", "10")
                        .param("roleName", "USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById_Success() throws Exception {
        when(sysRoleService.getById(1L)).thenReturn(testRole);

        mockMvc.perform(get("/roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.roleName").value("ROLE_USER"));
    }

    @Test
    void testCreate_Success() throws Exception {
        when(sysRoleService.save(any(SysRole.class))).thenReturn(true);

        mockMvc.perform(post("/roles")
                        .contentType("application/json")
                        .content("{\"roleName\":\"ROLE_ADMIN\",\"roleCode\":\"ROLE_ADMIN\",\"description\":\"管理员\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));

        verify(sysRoleService, times(1)).save(any(SysRole.class));
    }

    @Test
    void testUpdate_Success() throws Exception {
        when(sysRoleService.updateById(any(SysRole.class))).thenReturn(true);

        mockMvc.perform(put("/roles/1")
                        .contentType("application/json")
                        .content("{\"roleName\":\"ROLE_UPDATED\",\"roleCode\":\"ROLE_UPDATED\",\"description\":\"更新角色\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));

        verify(sysRoleService, times(1)).updateById(any(SysRole.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        when(sysRoleService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        verify(sysRoleService, times(1)).removeById(1L);
    }

    @Test
    void testAssignPermissions_Success() throws Exception {
        doNothing().when(sysRoleService).assignPermissions(anyLong(), anyList());

        mockMvc.perform(post("/roles/1/permissions")
                        .contentType("application/json")
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("分配成功"));

        verify(sysRoleService, times(1)).assignPermissions(anyLong(), anyList());
    }
}
