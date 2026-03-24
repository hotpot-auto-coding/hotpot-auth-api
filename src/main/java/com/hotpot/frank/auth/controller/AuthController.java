package com.hotpot.frank.auth.controller;

import com.hotpot.frank.auth.common.result.Result;
import com.hotpot.frank.auth.dto.LoginDTO;
import com.hotpot.frank.auth.dto.RegisterDTO;
import com.hotpot.frank.auth.service.SysUserService;
import com.hotpot.frank.auth.utils.JwtUtil;
import com.hotpot.frank.auth.vo.LoginVO;
import com.hotpot.frank.auth.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户认证相关接口")
public class AuthController {

    private final SysUserService sysUserService;

    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码登录系统")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功", content = @Content(schema = @Schema(implementation = LoginVO.class))),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = sysUserService.login(loginDTO);
        return Result.success(loginVO);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        sysUserService.register(registerDTO);
        return Result.success("注册成功", null);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户退出登录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登出成功"),
            @ApiResponse(responseCode = "401", description = "未登录")
    })
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            sysUserService.logout(token);
        }
        return Result.success("登出成功", null);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新Token", description = "使用刷新令牌获取新的访问令牌")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "刷新成功", content = @Content(schema = @Schema(implementation = LoginVO.class))),
            @ApiResponse(responseCode = "401", description = "刷新令牌无效或已过期"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    public Result<LoginVO> refreshToken(@Parameter(description = "刷新令牌", required = true) @RequestParam String refreshToken) {
        LoginVO loginVO = sysUserService.refreshToken(refreshToken);
        return Result.success(loginVO);
    }

    @GetMapping("/user-info")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "获取成功", content = @Content(schema = @Schema(implementation = UserInfoVO.class))),
            @ApiResponse(responseCode = "401", description = "未登录或Token无效"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    public Result<UserInfoVO> getUserInfo(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            UserInfoVO userInfoVO = sysUserService.getUserInfo(userId);
            return Result.success(userInfoVO);
        }
        return Result.error("未登录");
    }

    @GetMapping("/permissions")
    @Operation(summary = "获取用户权限", description = "获取当前登录用户的权限列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "获取成功", content = @Content(schema = @Schema(implementation = UserInfoVO.class))),
            @ApiResponse(responseCode = "401", description = "未登录或Token无效"),
            @ApiResponse(responseCode = "500", description = "系统异常")
    })
    public Result<UserInfoVO> getPermissions(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            UserInfoVO userInfoVO = sysUserService.getUserInfo(userId);
            return Result.success(userInfoVO);
        }
        return Result.error("未登录");
    }
}
