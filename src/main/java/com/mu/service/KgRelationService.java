package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.KgRelationReq;
import com.mu.pojo.entity.KgRelation;

public interface KgRelationService extends IService<KgRelation> {

    /**
     * 添加关系
     */
    void addKgRelation(KgRelationReq req);

    /**
     * 修改关系
     */
    void updateKgRelation(Long id, KgRelationReq req);

    /**
     * 删除关系
     */
    void deleteKgRelation(Long id);
}