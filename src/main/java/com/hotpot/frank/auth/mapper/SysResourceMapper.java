package com.hotpot.frank.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotpot.frank.auth.entity.SysResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysResourceMapper extends BaseMapper<SysResource> {

    /**
     * 根据资源ID获取权限ID列表
     *
     * @param resourceId 资源ID
     * @return 权限ID列表
     */
    List<Long> getPermissionIdsByResourceId(@Param("resourceId") Long resourceId);

    /**
     * 删除资源的权限绑定
     *
     * @param resourceId 资源ID
     */
    void deleteResourcePermissions(@Param("resourceId") Long resourceId);

    /**
     * 插入资源权限绑定
     *
     * @param resourceId    资源ID
     * @param permissionId  权限ID
     */
    void insertResourcePermission(@Param("resourceId") Long resourceId, @Param("permissionId") Long permissionId);
}

