package com.hotpot.frank.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotpot.frank.auth.common.exception.BusinessException;
import com.hotpot.frank.auth.dto.LoginDTO;
import com.hotpot.frank.auth.dto.RegisterDTO;
import com.hotpot.frank.auth.entity.SysPermission;
import com.hotpot.frank.auth.entity.SysRole;
import com.hotpot.frank.auth.entity.SysRolePermission;
import com.hotpot.frank.auth.entity.SysUser;
import com.hotpot.frank.auth.entity.SysUserRole;
import com.hotpot.frank.auth.mapper.SysPermissionMapper;
import com.hotpot.frank.auth.mapper.SysRoleMapper;
import com.hotpot.frank.auth.mapper.SysRolePermissionMapper;
import com.hotpot.frank.auth.mapper.SysUserRoleMapper;
import com.hotpot.frank.auth.mapper.SysUserMapper;
import com.hotpot.frank.auth.service.SysUserService;
import com.hotpot.frank.auth.utils.JwtUtil;
import com.hotpot.frank.auth.vo.LoginVO;
import com.hotpot.frank.auth.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final JwtUtil jwtUtil;

    private final SysUserRoleMapper sysUserRoleMapper;

    private final SysRoleMapper sysRoleMapper;

    private final SysRolePermissionMapper sysRolePermissionMapper;

    private final SysPermissionMapper sysPermissionMapper;

    private final PasswordEncoder passwordEncoder;

    @Override
    public SysUser getByUsername(String username) {
        return baseMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDeleted, 0));
    }

    @Override
    public SysUser getByEmail(String email) {
        return baseMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, email)
                .eq(SysUser::getDeleted, 0));
    }

    @Override
    public SysUser getByPhone(String phone) {
        return baseMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone)
                .eq(SysUser::getDeleted, 0));
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        SysUser user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        user.setLastLoginTime(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() + 1);
        baseMapper.updateById(user);

        UserInfoVO userInfoVO = buildUserInfoVO(user);

        return new LoginVO(accessToken, refreshToken, jwtUtil.getExpirationFromToken(accessToken), userInfoVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次密码输入不一致");
        }

        if (getByUsername(registerDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        if (registerDTO.getEmail() != null && getByEmail(registerDTO.getEmail()) != null) {
            throw new BusinessException("邮箱已被注册");
        }

        if (registerDTO.getPhone() != null && getByPhone(registerDTO.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }

        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setGender(0);
        user.setStatus(1);
        user.setAccountNonExpired(1);
        user.setAccountNonLocked(1);
        user.setCredentialsNonExpired(1);
        user.setEnabled(1);
        user.setLoginCount(0);
        user.setRegisterSource("system");
        user.setDeleted(0);

        baseMapper.insert(user);
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return buildUserInfoVO(user);
    }

    @Override
    public List<String> getRolesByUserId(Long userId) {
        return sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .map(roleId -> {
                    SysRole role = sysRoleMapper.selectById(roleId);
                    return role != null ? role.getRoleCode() : null;
                })
                .filter(role -> role != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getPermissionsByUserId(Long userId) {
        // 获取用户的所有角色ID
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            return List.of();
        }

        // 获取这些角色关联的所有权限ID
        List<Long> permissionIds = sysRolePermissionMapper.selectList(
                        new LambdaQueryWrapper<SysRolePermission>()
                                .in(SysRolePermission::getRoleId, roleIds))
                .stream()
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());

        if (permissionIds.isEmpty()) {
            return List.of();
        }

        // 获取权限编码列表
        return sysPermissionMapper.selectList(
                        new LambdaQueryWrapper<SysPermission>()
                                .in(SysPermission::getId, permissionIds)
                                .eq(SysPermission::getStatus, 1))
                .stream()
                .map(SysPermission::getPermissionCode)
                .filter(code -> code != null && !code.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    public void logout(String token) {
        SecurityContextHolder.clearContext();
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        if (jwtUtil.isTokenExpired(refreshToken)) {
            throw new BusinessException("刷新令牌已过期");
        }

        String username = jwtUtil.getUsernameFromToken(refreshToken);
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);

        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String newAccessToken = jwtUtil.generateAccessToken(userId, username);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, username);

        UserInfoVO userInfoVO = buildUserInfoVO(user);

        return new LoginVO(newAccessToken, newRefreshToken, jwtUtil.getExpirationFromToken(newAccessToken), userInfoVO);
    }

    private UserInfoVO buildUserInfoVO(SysUser user) {
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(user.getId());
        userInfoVO.setUsername(user.getUsername());
        userInfoVO.setNickname(user.getNickname());
        userInfoVO.setAvatar(user.getAvatar());
        userInfoVO.setEmail(user.getEmail());
        userInfoVO.setPhone(user.getPhone());
        userInfoVO.setRoles(getRolesByUserId(user.getId()));
        userInfoVO.setPermissions(getPermissionsByUserId(user.getId()));
        return userInfoVO;
    }
}
