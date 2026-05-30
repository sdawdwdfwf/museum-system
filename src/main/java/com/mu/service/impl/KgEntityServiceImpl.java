package com.mu.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.KgEntityMapper;
import com.mu.pojo.dto.KgEntityReq;
import com.mu.pojo.entity.KgEntity;
import com.mu.service.KgEntityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KgEntityServiceImpl extends ServiceImpl<KgEntityMapper, KgEntity> implements KgEntityService {

    @Override
    @Transactional
    public void addKgEntity(KgEntityReq req) {
        KgEntity entity = new KgEntity();
        entity.setEntityName(req.getEntityName());
        entity.setEntityType(req.getEntityType());
        entity.setDescription(req.getDescription());
        entity.setCreateTime(LocalDateTime.now());
        
        mapper.insert(entity);
    }

    @Override
    @Transactional
    public void updateKgEntity(Long id, KgEntityReq req) {
        KgEntity entity = mapper.selectOneById(id);
        if (entity == null) {
            throw new RuntimeException("实体不存在");
        }
        
        entity.setEntityName(req.getEntityName());
        entity.setEntityType(req.getEntityType());
        entity.setDescription(req.getDescription());
        
        mapper.update(entity);
    }

    @Override
    @Transactional
    public void deleteKgEntity(Long id) {
        KgEntity entity = mapper.selectOneById(id);
        if (entity == null) {
            throw new RuntimeException("实体不存在");
        }
        
        mapper.deleteById(id);
    }
}