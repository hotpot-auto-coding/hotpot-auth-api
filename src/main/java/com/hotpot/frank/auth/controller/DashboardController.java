package com.hotpot.frank.auth.controller;

import com.hotpot.frank.auth.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "仪表盘管理", description = "仪表盘相关接口")
public class DashboardController {

    @GetMapping("/stats")
    @Operation(summary = "获取仪表盘统计数据", description = "获取系统统计数据")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('dashboard:view')")
    public Result<Map<String, Object>> getStats() {
        // 模拟数据，实际项目中应该从数据库查询
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", 54);
        stats.put("activeUsers", 42);
        stats.put("totalRoles", 6);
        stats.put("totalPermissions", 28);
        return Result.success(stats);
    }

    @GetMapping("/activities")
    @Operation(summary = "获取最近活动记录", description = "获取系统最近的操作记录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "401", description = "未授权"),
            @ApiResponse(responseCode = "403", description = "无权限"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    @PreAuthorize("hasAuthority('dashboard:view')")
    public Result<List<Map<String, Object>>> getActivities(
            @Parameter(description = "返回记录数量", example = "10") @RequestParam(defaultValue = "10") Integer limit) {
        // 模拟数据，实际项目中应该从日志系统查询
        List<Map<String, Object>> activities = new ArrayList<>();
        
        Map<String, Object> activity1 = new HashMap<>();
        activity1.put("id", "1");
        activity1.put("user", "admin");
        activity1.put("action", "创建");
        activity1.put("target", "用户 zhaoliu");
        activity1.put("time", "5 分钟前");
        activities.add(activity1);
        
        Map<String, Object> activity2 = new HashMap<>();
        activity2.put("id", "2");
        activity2.put("user", "zhangsan");
        activity2.put("action", "编辑");
        activity2.put("target", "角色 运营经理");
        activity2.put("time", "15 分钟前");
        activities.add(activity2);
        
        Map<String, Object> activity3 = new HashMap<>();
        activity3.put("id", "3");
        activity3.put("user", "lisi");
        activity3.put("action", "删除");
        activity3.put("target", "用户 wangwu");
        activity3.put("time", "30 分钟前");
        activities.add(activity3);
        
        return Result.success(activities);
    }
}