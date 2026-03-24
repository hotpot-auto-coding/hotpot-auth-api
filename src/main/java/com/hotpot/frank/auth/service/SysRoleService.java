package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotpot.frank.auth.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    List<SysRole> getRolesByUserId(Long userId);

    void assignPermissions(Long roleId, List<Long> permissionIds);

    long getUserCountByRoleId(Long roleId);

    List<Long> getPermissionIdsByRoleId(Long roleId);
}
