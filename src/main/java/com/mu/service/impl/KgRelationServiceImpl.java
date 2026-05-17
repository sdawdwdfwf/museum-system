package com.mu.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.KgRelationMapper;
import com.mu.pojo.dto.KgRelationReq;
import com.mu.pojo.entity.KgRelation;
import com.mu.service.KgRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KgRelationServiceImpl extends ServiceImpl<KgRelationMapper, KgRelation> implements KgRelationService {

    @Override
    @Transactional
    public void addKgRelation(KgRelationReq req) {
        KgRelation relation = new KgRelation();
        relation.setSubjectId(req.getSubjectId());
        relation.setSubjectType(req.getSubjectType());
        relation.setObjectId(req.getObjectId());
        relation.setObjectType(req.getObjectType());
        relation.setRelationName(req.getRelationName());
        relation.setCreateTime(LocalDateTime.now());
        
        mapper.insert(relation);
    }

    @Override
    @Transactional
    public void updateKgRelation(Long id, KgRelationReq req) {
        KgRelation relation = mapper.selectOneById(id);
        if (relation == null) {
            throw new RuntimeException("关系不存在");
        }
        
        relation.setSubjectId(req.getSubjectId());
        relation.setSubjectType(req.getSubjectType());
        relation.setObjectId(req.getObjectId());
        relation.setObjectType(req.getObjectType());
        relation.setRelationName(req.getRelationName());
        
        mapper.update(relation);
    }

    @Override
    @Transactional
    public void deleteKgRelation(Long id) {
        KgRelation relation = mapper.selectOneById(id);
        if (relation == null) {
            throw new RuntimeException("关系不存在");
        }
        
        mapper.deleteById(id);
    }
}