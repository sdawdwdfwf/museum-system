package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.text.csv.CsvReader;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.text.csv.CsvWriter;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.CulturalRelicMapper;
import com.mu.mapper.KgRelationMapper;
import com.mu.mapper.UserLikeMapper;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.entity.KgRelation;
import com.mu.pojo.entity.UserLike;
import com.mu.pojo.vo.RelicDetailVo;
import com.mu.service.CulturalRelicService;
import com.mu.service.KgEntityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStreamReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CulturalRelicServiceImpl extends ServiceImpl<CulturalRelicMapper, CulturalRelic> implements CulturalRelicService {

    private final UserLikeMapper userLikeMapper;
    private final KgRelationMapper kgRelationMapper;
    private final KgEntityService kgEntityService;
    private final ObjectMapper objectMapper;

    @Lazy
    @Autowired
    private CulturalRelicService self;

    @Override
    public PageResult<CulturalRelic> page(CulturalRelicQueryReq req) {
        QueryWrapper qw = QueryWrapper.create()
                .like(CulturalRelic::getName, req.getName(), StrUtil.isNotBlank(req.getName()))
                .eq(CulturalRelic::getType, req.getType(), StrUtil.isNotBlank(req.getType()))
                .eq(CulturalRelic::getDynasty, req.getDynasty(), StrUtil.isNotBlank(req.getDynasty()))
                .eq(CulturalRelic::getMuseum, req.getMuseum(), StrUtil.isNotBlank(req.getMuseum()))
                .eq(CulturalRelic::getStatus, req.getStatus(), req.getStatus() != null);
        String sortField = req.getSortField() != null ? req.getSortField() : "heat_score";
        boolean asc = "asc".equalsIgnoreCase(req.getSortOrder());
        qw.orderBy(sortField, asc);
        Page<CulturalRelic> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<CulturalRelic> result = this.page(page, qw);
        return new PageResult<>(result.getRecords(), result.getTotalRow(), req.getPageNum(), req.getPageSize());
    }

    @Override
    public RelicDetailVo getDetailVo(Long id) {
        CulturalRelic relic = this.getById(id);
        if (relic == null) {
            return null;
        }
        RelicDetailVo vo = new RelicDetailVo();
        vo.setId(relic.getId());
        vo.setName(relic.getName());
        vo.setDynasty(relic.getDynasty());
        vo.setType(relic.getType());
        vo.setMuseum(relic.getMuseum());
        vo.setMaterial(relic.getMaterial());
        vo.setDescription(relic.getDescription());
        vo.setCoverImage(relic.getCoverImage());
        try {
            long userId = StpUtil.getLoginIdAsLong();
            vo.setLiked(userLikeMapper.selectOneByQuery(QueryWrapper.create()
                    .where("user_id = ?", userId)
                    .and("target_type = ?", UserLike.Relic)
                    .and("target_id = ?", id)) != null);
        } catch (Exception e) {
            vo.setLiked(false);
        }
        return vo;
    }

    @Override
    public Map<String, Object> getDetailWithKg(Long id) {
        CulturalRelic relic = this.getById(id);
        if (relic == null) {
            return Collections.emptyMap();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", relic.getId());
        result.put("name", relic.getName());
        result.put("dynasty", relic.getDynasty());
        result.put("type", relic.getType());
        result.put("museum", relic.getMuseum());
        result.put("material", relic.getMaterial());
        result.put("description", relic.getDescription());
        result.put("coverImage", relic.getCoverImage());

        List<KgRelation> asSubject = kgRelationMapper.selectListByQuery(QueryWrapper.create()
                .where("subject_type = 'relic' AND subject_id = ? AND object_type = 'entity'", id));
        List<KgRelation> asObject = kgRelationMapper.selectListByQuery(QueryWrapper.create()
                .where("object_type = 'relic' AND object_id = ? AND subject_type = 'entity'", id));
        List<Map<String, Object>> kgEntities = new ArrayList<>();
        if (asSubject != null) {
            for (KgRelation kr : asSubject) {
                kgEntityService.getByIdOpt(kr.getObjectId()).ifPresent(entity -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("entityId", entity.getId());
                    m.put("entityName", entity.getEntityName());
                    m.put("entityType", entity.getEntityType());
                    m.put("relationName", kr.getRelationName());
                    kgEntities.add(m);
                });
            }
        }
        if (asObject != null) {
            for (KgRelation kr : asObject) {
                kgEntityService.getByIdOpt(kr.getSubjectId()).ifPresent(entity -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("entityId", entity.getId());
                    m.put("entityName", entity.getEntityName());
                    m.put("entityType", entity.getEntityType());
                    m.put("relationName", kr.getRelationName());
                    kgEntities.add(m);
                });
            }
        }
        result.put("kgEntities", kgEntities);
        return result;
    }

    @Override
    public List<CulturalRelic> getRelated(Long id) {
        CulturalRelic relic = this.getById(id);
        if (relic == null) {
            return Collections.emptyList();
        }
        return this.list(QueryWrapper.create()
                .eq(CulturalRelic::getType, relic.getType())
                .ne(CulturalRelic::getId, id)
                .orderBy(CulturalRelic::getHeatScore, false)
                .limit(10));
    }

    @Override
    @Transactional
    public void like(Long relicId) {
        long userId = StpUtil.getLoginIdAsLong();
        UserLike like = userLikeMapper.selectOneByQuery(QueryWrapper.create()
                .where("user_id = ?", userId)
                .and("target_type = ?", UserLike.Relic)
                .and("target_id = ?", relicId));
        if (like != null) {
            userLikeMapper.delete(like);
        } else {
            userLikeMapper.insert(new UserLike()
                    .setUserId(userId)
                    .setTargetType(UserLike.Relic)
                    .setTargetId(relicId)
                    .setCreateTime(LocalDateTime.now()));
        }
    }

    @Override
    public void addCulturalRelic(CulturalRelicReq req) {
        CulturalRelic relic = new CulturalRelic()
                .setName(req.getName())
                .setDynasty(req.getDynasty())
                .setType(req.getType())
                .setMuseum(req.getMuseum())
                .setMaterial(req.getMaterial())
                .setDescription(req.getDescription())
                .setCoverImage(req.getCoverImage())
                .setHeatScore(0)
                .setStatus(CulturalRelic.LISTED);
        this.save(relic);
    }

    @Override
    @Transactional
    public void updateCulturalRelic(Long id, CulturalRelicReq req) {
        CulturalRelic relic = new CulturalRelic()
                .setId(id)
                .setName(req.getName())
                .setDynasty(req.getDynasty())
                .setType(req.getType())
                .setMuseum(req.getMuseum())
                .setMaterial(req.getMaterial())
                .setDescription(req.getDescription())
                .setCoverImage(req.getCoverImage());
        this.updateById(relic);
    }

    @Override
    @Transactional
    public void deleteCulturalRelic(Long id) {
        this.removeById(id);
    }

    @Override
    @Transactional
    public void batchImport(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new RuntimeException("文件名不能为空");
        }
        try {
            if (fileName.endsWith(".csv")) {
                importFromCsv(file);
            } else if (fileName.endsWith(".json")) {
                importFromJson(file);
            } else {
                throw new RuntimeException("不支持的文件格式");
            }
        } catch (Exception e) {
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    private void importFromCsv(MultipartFile file) {
        try (CsvReader reader = CsvUtil.getReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            reader.read(); // skip header
            List<CulturalRelic> list = new java.util.ArrayList<>();
            reader.forEach(row -> {
                List<String> fields = row.getRawList();
                if (!fields.isEmpty() && StrUtil.isNotBlank(fields.get(0))) {
                    list.add(new CulturalRelic()
                            .setName(fields.get(0).trim())
                            .setDynasty(fields.size() > 1 ? fields.get(1).trim() : null)
                            .setType(fields.size() > 2 ? fields.get(2).trim() : null)
                            .setMuseum(fields.size() > 3 ? fields.get(3).trim() : null)
                            .setMaterial(fields.size() > 4 ? fields.get(4).trim() : null)
                            .setDescription(fields.size() > 5 ? fields.get(5).trim() : null)
                            .setHeatScore(0)
                            .setStatus(CulturalRelic.LISTED));
                }
            });
            if (!list.isEmpty()) {
                self.saveBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("CSV导入失败: " + e.getMessage());
        }
    }

    private void importFromJson(MultipartFile file) {
        try {
            List<CulturalRelic> list = objectMapper.readValue(file.getBytes(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, CulturalRelic.class));
            list.forEach(r -> {
                if (r.getHeatScore() == null) r.setHeatScore(0);
                if (r.getStatus() == null) r.setStatus(CulturalRelic.LISTED);
            });
            if (!list.isEmpty()) {
                self.saveBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("JSON导入失败: " + e.getMessage());
        }
    }

    @Override
    public byte[] batchExport(List<Long> ids, String format) {
        List<CulturalRelic> relics = ids != null && !ids.isEmpty()
                ? mapper.selectListByIds(ids) : mapper.selectAll();
        if (relics == null || relics.isEmpty()) {
            return new byte[0];
        }
        if ("json".equalsIgnoreCase(format)) {
            return exportJson(relics);
        } else if ("csv".equalsIgnoreCase(format)) {
            return exportCsv(relics);
        }
        throw new RuntimeException("不支持导出当前文件类型");
    }

    private byte[] exportJson(List<CulturalRelic> relics) {
        try {
            return objectMapper.writeValueAsBytes(relics);
        } catch (Exception e) {
            throw new RuntimeException("JSON导出失败");
        }
    }

    private byte[] exportCsv(List<CulturalRelic> relics) {
        StringWriter sw = new StringWriter();
        CsvWriter writer = CsvUtil.getWriter(sw);
        writer.writeLine("ID", "名称", "朝代", "类型", "博物馆", "材质", "描述");
        for (CulturalRelic r : relics) {
            writer.writeLine(
                    String.valueOf(r.getId()),
                    r.getName(),
                    r.getDynasty() != null ? r.getDynasty() : "",
                    r.getType() != null ? r.getType() : "",
                    r.getMuseum() != null ? r.getMuseum() : "",
                    r.getMaterial() != null ? r.getMaterial() : "",
                    r.getDescription() != null ? r.getDescription() : ""
            );
        }
        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }
}
