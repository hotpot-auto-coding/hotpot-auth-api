package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotpot.frank.auth.entity.SysPermission;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {

    List<SysPermission> getPermissionsByUserId(Long userId);

    List<SysPermission> getPermissionTree();
}
