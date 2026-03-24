package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.common.result.Result;
import com.hotpot.frank.auth.entity.SysPermission;
import com.hotpot.frank.auth.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限管理相关接口")
public class PermissionController {

    private final SysPermissionService sysPermissionService;

    @GetMapping
    @Operation(summary = "获取权限列表", description = "分页查询权限列表，支持按权限名搜索")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<Page<SysPermission>> list(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "权限名（模糊搜索）") @RequestParam(required = false) String permissionName) {
        Page<SysPermission> page = new Page<>(current, size);
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (permissionName != null && !permissionName.isEmpty()) {
            wrapper.like(SysPermission::getPermissionName, permissionName);
        }
        wrapper.orderByAsc(SysPermission::getSort);
        Page<SysPermission> result = sysPermissionService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取权限树", description = "获取树形结构的权限列表，用于前端菜单渲染")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<List<SysPermission>> getTree() {
        List<SysPermission> tree = sysPermissionService.getPermissionTree();
        return Result.success(tree);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取权限详情", description = "根据ID获取权限详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = SysPermission.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "权限不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<SysPermission> getById(@Parameter(description = "权限ID", required = true) @PathVariable Long id) {
        SysPermission permission = sysPermissionService.getById(id);
        return Result.success(permission);
    }

    @PostMapping
    @Operation(summary = "创建权限", description = "创建新权限")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:add')")
    public Result<Void> create(@RequestBody SysPermission permission) {
        sysPermissionService.save(permission);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新权限", description = "更新权限信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "权限不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:edit')")
    public Result<Void> update(@Parameter(description = "权限ID", required = true) @PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        sysPermissionService.updateById(permission);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限", description = "根据ID删除权限")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "权限不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:permission:delete')")
    public Result<Void> delete(@Parameter(description = "权限ID", required = true) @PathVariable Long id) {
        sysPermissionService.removeById(id);
        return Result.success("删除成功", null);
    }
}
