package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.KgEntityReq;
import com.mu.pojo.entity.KgEntity;

public interface KgEntityService extends IService<KgEntity> {

    /**
     * 添加实体
     */
    void addKgEntity(KgEntityReq req);

    /**
     * 修改实体
     */
    void updateKgEntity(Long id, KgEntityReq req);

    /**
     * 删除实体
     */
    void deleteKgEntity(Long id);
}