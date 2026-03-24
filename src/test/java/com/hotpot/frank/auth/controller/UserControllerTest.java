package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.entity.SysUser;
import com.hotpot.frank.auth.service.SysUserService;
import com.hotpot.frank.auth.vo.UserInfoVO;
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
class UserControllerTest {

    @Mock
    private SysUserService sysUserService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    private SysUser testUser;

    private UserInfoVO userInfoVO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        testUser = new SysUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);
        testUser.setEnabled(1);
        testUser.setAccountNonExpired(1);
        testUser.setAccountNonLocked(1);
        testUser.setCredentialsNonExpired(1);
        testUser.setDeleted(0);

        userInfoVO = new UserInfoVO();
        userInfoVO.setId(1L);
        userInfoVO.setUsername("testuser");
        userInfoVO.setNickname("测试用户");
        userInfoVO.setEmail("test@example.com");
        userInfoVO.setPhone("13800138000");
    }

    @Test
    void testList_Success() throws Exception {
        Page<SysUser> page = new Page<>(1, 10);
        when(sysUserService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/users")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    void testList_WithSearch() throws Exception {
        Page<SysUser> page = new Page<>(1, 10);
        when(sysUserService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        mockMvc.perform(get("/users")
                        .param("current", "1")
                        .param("size", "10")
                        .param("username", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetById_Success() throws Exception {
        when(sysUserService.getUserInfo(1L)).thenReturn(userInfoVO);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    void testCreate_Success() throws Exception {
        when(sysUserService.save(any(SysUser.class))).thenReturn(true);

        mockMvc.perform(post("/users")
                        .contentType("application/json")
                        .content("{\"username\":\"newuser\",\"nickname\":\"新用户\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));

        verify(sysUserService, times(1)).save(any(SysUser.class));
    }

    @Test
    void testUpdate_Success() throws Exception {
        when(sysUserService.updateById(any(SysUser.class))).thenReturn(true);

        mockMvc.perform(put("/users/1")
                        .contentType("application/json")
                        .content("{\"username\":\"updateduser\",\"nickname\":\"更新用户\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));

        verify(sysUserService, times(1)).updateById(any(SysUser.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        when(sysUserService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        verify(sysUserService, times(1)).removeById(1L);
    }
}
