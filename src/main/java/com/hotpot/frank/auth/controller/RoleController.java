package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.common.result.Result;
import com.hotpot.frank.auth.entity.SysRole;
import com.hotpot.frank.auth.entity.SysUserRole;
import com.hotpot.frank.auth.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色管理相关接口")
public class RoleController {

    private final SysRoleService sysRoleService;

    @GetMapping
    @Operation(summary = "获取角色列表", description = "分页查询角色列表，支持按角色名搜索")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<Map<String, Object>>> list(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "角色名（模糊搜索）") @RequestParam(required = false) String roleName) {
        Page<SysRole> page = new Page<>(current, size);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        wrapper.orderByAsc(SysRole::getSort);
        Page<SysRole> result = sysRoleService.page(page, wrapper);
        
        // 转换为包含用户数量的 Map
        com.baomidou.mybatisplus.core.metadata.IPage<Map<String, Object>> mapPage = result.convert(role -> {
            Map<String, Object> roleMap = new java.util.HashMap<>();
            roleMap.put("id", role.getId());
            roleMap.put("roleName", role.getRoleName());
            roleMap.put("roleCode", role.getRoleCode());
            roleMap.put("description", role.getDescription());
            roleMap.put("sort", role.getSort());
            roleMap.put("status", role.getStatus());
            roleMap.put("createTime", role.getCreateTime());
            roleMap.put("updateTime", role.getUpdateTime());
            
            // 计算用户数量
            long userCount = sysRoleService.getUserCountByRoleId(role.getId());
            roleMap.put("userCount", userCount);
            
            return roleMap;
        });
        
        return Result.success(mapPage);
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有角色", description = "获取所有角色列表，用于下拉选择")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<SysRole>> getAll() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1);
        wrapper.orderByAsc(SysRole::getSort);
        List<SysRole> list = sysRoleService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情", description = "根据ID获取角色详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "角色不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<Map<String, Object>> getById(@Parameter(description = "角色ID", required = true) @PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        
        // 构建包含权限 ID 列表的响应
        Map<String, Object> roleMap = new java.util.HashMap<>();
        roleMap.put("id", role.getId());
        roleMap.put("roleName", role.getRoleName());
        roleMap.put("roleCode", role.getRoleCode());
        roleMap.put("description", role.getDescription());
        roleMap.put("sort", role.getSort());
        roleMap.put("status", role.getStatus());
        roleMap.put("createTime", role.getCreateTime());
        roleMap.put("updateTime", role.getUpdateTime());
        
        // 获取角色权限 ID 列表
        List<Long> permissionIds = sysRoleService.getPermissionIdsByRoleId(id);
        roleMap.put("permissionIds", permissionIds);
        
        return Result.success(roleMap);
    }

    @PostMapping
    @Operation(summary = "创建角色", description = "创建新角色")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<Void> create(@RequestBody SysRole role) {
        sysRoleService.save(role);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新角色信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "角色不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<Void> update(@Parameter(description = "角色ID", required = true) @PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateById(role);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "根据ID删除角色")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "角色不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:delete')")
    public Result<Void> delete(@Parameter(description = "角色ID", required = true) @PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/{id}/permissions")
    @Operation(summary = "分配角色权限", description = "为角色分配权限")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "分配成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "角色不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:role:assign')")
    public Result<Void> assignPermissions(
            @Parameter(description = "角色ID", required = true) @PathVariable Long id,
            @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(id, permissionIds);
        return Result.success("分配成功", null);
    }
}
