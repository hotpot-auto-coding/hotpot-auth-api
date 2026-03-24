package com.hotpot.frank.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotpot.frank.auth.entity.SysPermission;
import com.hotpot.frank.auth.entity.SysRolePermission;
import com.hotpot.frank.auth.entity.SysUserRole;
import com.hotpot.frank.auth.mapper.SysPermissionMapper;
import com.hotpot.frank.auth.mapper.SysRolePermissionMapper;
import com.hotpot.frank.auth.mapper.SysUserRoleMapper;
import com.hotpot.frank.auth.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    private final SysUserRoleMapper sysUserRoleMapper;

    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    public List<SysPermission> getPermissionsByUserId(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .toList();

        if (roleIds.isEmpty()) {
            return List.of();
        }

        List<Long> permissionIds = sysRolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream()
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .toList();

        if (permissionIds.isEmpty()) {
            return List.of();
        }

        return baseMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .in(SysPermission::getId, permissionIds)
                .eq(SysPermission::getDeleted, 0));
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        List<SysPermission> allPermissions = baseMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getDeleted, 0)
                .orderByAsc(SysPermission::getSort));

        return buildTree(allPermissions, 0L);
    }

    private List<SysPermission> buildTree(List<SysPermission> permissions, Long parentId) {
        return permissions.stream()
                .filter(permission -> permission.getParentId().equals(parentId))
                .peek(permission -> {
                    List<SysPermission> children = buildTree(permissions, permission.getId());
                    permission.setChildren(children);
                })
                .toList();
    }
}
