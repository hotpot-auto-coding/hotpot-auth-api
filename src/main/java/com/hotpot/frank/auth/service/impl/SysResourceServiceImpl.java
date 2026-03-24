package com.hotpot.frank.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotpot.frank.auth.entity.SysResource;
import com.hotpot.frank.auth.mapper.SysResourceMapper;
import com.hotpot.frank.auth.service.SysResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysResourceServiceImpl extends ServiceImpl<SysResourceMapper, SysResource> implements SysResourceService {

    private final SysResourceMapper sysResourceMapper;

    @Override
    public List<Long> getPermissionIdsByResourceId(Long resourceId) {
        return sysResourceMapper.getPermissionIdsByResourceId(resourceId);
    }

    @Transactional
    @Override
    public void bindPermissions(Long resourceId, List<Long> permissionIds) {
        // 先删除现有的权限绑定
        sysResourceMapper.deleteResourcePermissions(resourceId);
        
        // 再添加新的权限绑定
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                sysResourceMapper.insertResourcePermission(resourceId, permissionId);
            }
        }
    }

    @Override
    public List<SysResource> getResourceTree() {
        // 获取所有资源，按分组排序
        return list();
    }
}
