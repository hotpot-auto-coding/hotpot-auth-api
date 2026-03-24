package com.hotpot.frank.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotpot.frank.auth.common.result.Result;
import com.hotpot.frank.auth.entity.SysResource;
import com.hotpot.frank.auth.service.SysResourceService;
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
@RequestMapping("/resources")
@RequiredArgsConstructor
@Tag(name = "资源管理", description = "资源管理相关接口")
public class ResourceController {

    private final SysResourceService sysResourceService;

    @GetMapping
    @Operation(summary = "获取资源列表", description = "分页查询资源列表，支持按资源名称搜索")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:query')")
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<SysResource>> list(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "资源名称（模糊搜索）") @RequestParam(required = false) String resourceName) {
        Page<SysResource> page = new Page<>(current, size);
        LambdaQueryWrapper<SysResource> wrapper = new LambdaQueryWrapper<>();
        if (resourceName != null && !resourceName.isEmpty()) {
            wrapper.like(SysResource::getResourceName, resourceName);
        }
        wrapper.orderByDesc(SysResource::getCreateTime);
        return Result.success(sysResourceService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取资源详情", description = "根据资源ID获取详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = SysResource.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "资源不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:query')")
    public Result<SysResource> getById(@Parameter(description = "资源ID", required = true) @PathVariable Long id) {
        return Result.success(sysResourceService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建资源", description = "创建新资源")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:add')")
    public Result<Void> create(@RequestBody SysResource resource) {
        sysResourceService.save(resource);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新资源", description = "更新资源信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "资源不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:edit')")
    public Result<Void> update(@Parameter(description = "资源ID", required = true) @PathVariable Long id, @RequestBody SysResource resource) {
        resource.setId(id);
        sysResourceService.updateById(resource);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除资源", description = "根据ID删除资源")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "资源不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:delete')")
    public Result<Void> delete(@Parameter(description = "资源ID", required = true) @PathVariable Long id) {
        sysResourceService.removeById(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取资源树", description = "获取资源树结构")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:query')")
    public Result<List<SysResource>> getTree() {
        return Result.success(sysResourceService.list());
    }

    @GetMapping("/{id}/permissions")
    @Operation(summary = "获取资源权限", description = "获取资源绑定的权限")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "资源不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:query')")
    public Result<List<Long>> getPermissions(@Parameter(description = "资源ID", required = true) @PathVariable Long id) {
        return Result.success(sysResourceService.getPermissionIdsByResourceId(id));
    }

    @PostMapping("/{id}/permissions")
    @Operation(summary = "绑定资源权限", description = "为资源绑定权限")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "绑定成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "404", description = "资源不存在"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('system:resource:bind')")
    public Result<Void> bindPermissions(@Parameter(description = "资源ID", required = true) @PathVariable Long id, @RequestBody List<Long> permissionIds) {
        sysResourceService.bindPermissions(id, permissionIds);
        return Result.success("绑定成功", null);
    }
}
