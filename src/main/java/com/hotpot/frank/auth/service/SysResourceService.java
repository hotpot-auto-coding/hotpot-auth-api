package com.hotpot.frank.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotpot.frank.auth.entity.SysResource;

import java.util.List;

public interface SysResourceService extends IService<SysResource> {

    /**
     * 根据资源ID获取权限ID列表
     *
     * @param resourceId 资源ID
     * @return 权限ID列表
     */
    List<Long> getPermissionIdsByResourceId(Long resourceId);

    /**
     * 为资源绑定权限
     *
     * @param resourceId    资源ID
     * @param permissionIds 权限ID列表
     */
    void bindPermissions(Long resourceId, List<Long> permissionIds);

    /**
     * 获取资源树
     *
     * @return 资源树列表
     */
    List<SysResource> getResourceTree();
}
