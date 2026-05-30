package com.mu.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.CulturalRelicMapper;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.service.CulturalRelicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CulturalRelicServiceImpl extends ServiceImpl<CulturalRelicMapper, CulturalRelic> implements CulturalRelicService {

    @Override
    @Transactional
    public void addCulturalRelic(CulturalRelicReq req) {
        CulturalRelic relic = new CulturalRelic();
        relic.setName(req.getName());
        relic.setDynasty(req.getDynasty());
        relic.setType(req.getType());
        relic.setMuseum(req.getMuseum());
        relic.setMaterial(req.getMaterial());
        relic.setHeatScore(req.getHeatScore() != null ? req.getHeatScore() : 0);
        relic.setDescription(req.getDescription());
        relic.setCoverImage(req.getCoverImage());
        relic.setStatus(req.getStatus() != null ? req.getStatus() : CulturalRelic.LISTED);
        relic.setCreateTime(LocalDateTime.now());
        relic.setUpdateTime(LocalDateTime.now());
        
        mapper.insert(relic);
    }

    @Override
    @Transactional
    public void updateCulturalRelic(Long id, CulturalRelicReq req) {
        CulturalRelic relic = mapper.selectOneById(id);
        if (relic == null) {
            throw new RuntimeException("文物不存在");
        }
        
        relic.setName(req.getName());
        relic.setDynasty(req.getDynasty());
        relic.setType(req.getType());
        relic.setMuseum(req.getMuseum());
        relic.setMaterial(req.getMaterial());
        relic.setHeatScore(req.getHeatScore());
        relic.setDescription(req.getDescription());
        relic.setCoverImage(req.getCoverImage());
        relic.setStatus(req.getStatus());
        relic.setUpdateTime(LocalDateTime.now());
        
        mapper.update(relic);
    }

    @Override
    @Transactional
    public void deleteCulturalRelic(Long id) {
        CulturalRelic relic = mapper.selectOneById(id);
        if (relic == null) {
            throw new RuntimeException("文物不存在");
        }
        
        mapper.deleteById(id);
    }

    @Override
    public PageResult<CulturalRelic> page(CulturalRelicQueryReq req) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select()
                .from(CulturalRelic.class);
        
        if (StrUtil.isNotBlank(req.getName())) {
            queryWrapper.where(CulturalRelic::getName).like(req.getName());
        }
        if (StrUtil.isNotBlank(req.getDynasty())) {
            queryWrapper.and(CulturalRelic::getDynasty).eq(req.getDynasty());
        }
        if (StrUtil.isNotBlank(req.getType())) {
            queryWrapper.and(CulturalRelic::getType).eq(req.getType());
        }
        if (StrUtil.isNotBlank(req.getMuseum())) {
            queryWrapper.and(CulturalRelic::getMuseum).eq(req.getMuseum());
        }
        if (req.getStatus() != null) {
            queryWrapper.and(CulturalRelic::getStatus).eq(req.getStatus());
        }
        
        queryWrapper.orderBy(CulturalRelic::getCreateTime).desc();
        
        Page<CulturalRelic> page = mapper.paginate(req.getPageNum(), req.getPageSize(), queryWrapper);
        
        return new PageResult<>(page.getRecords(), page.getTotalRow(), req.getPageNum(), req.getPageSize());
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
                throw new RuntimeException("不支持的文件格式，仅支持CSV和JSON");
            }
        } catch (IOException e) {
            throw new RuntimeException("文件导入失败: " + e.getMessage());
        }
    }

    private void importFromCsv(MultipartFile file) throws IOException {
        // 简化CSV导入逻辑
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        String[] lines = content.split("\n");
        
        for (int i = 1; i < lines.length; i++) { // 跳过标题行
            String line = lines[i].trim();
            if (StrUtil.isBlank(line)) continue;
            
            String[] fields = line.split(",");
            if (fields.length >= 2) { // 至少需要名称字段
                CulturalRelicReq req = new CulturalRelicReq();
                req.setName(fields[0].trim());
                if (fields.length > 1) req.setDynasty(fields[1].trim());
                if (fields.length > 2) req.setType(fields[2].trim());
                if (fields.length > 3) req.setMuseum(fields[3].trim());
                if (fields.length > 4) req.setMaterial(fields[4].trim());
                if (fields.length > 5) req.setDescription(fields[5].trim());
                
                addCulturalRelic(req);
            }
        }
    }

    private void importFromJson(MultipartFile file) throws IOException {
        // 使用Jackson解析JSON文件
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        
        // 简单的JSON数组解析 - 实际项目中应使用Jackson或Gson
        if (content.trim().startsWith("[")) {
            // 移除数组括号
            String arrayContent = content.trim().substring(1, content.length() - 1);
            
            // 分割对象（简化处理，实际应使用JSON解析库）
            String[] objects = arrayContent.split("\\},\\s*\\{");
            
            for (String obj : objects) {
                // 清理对象字符串
                String cleanObj = obj.replaceAll("^\\{", "").replaceAll("\\}$", "");
                
                // 简单解析字段（实际应使用JSON解析库）
                CulturalRelicReq req = parseJsonToReq(cleanObj);
                if (req != null) {
                    addCulturalRelic(req);
                }
            }
        }
    }
    
    private CulturalRelicReq parseJsonToReq(String json) {
        try {
            CulturalRelicReq req = new CulturalRelicReq();
            
            // 简单解析name字段
            int nameStart = json.indexOf("\"name\":\"");
            if (nameStart != -1) {
                nameStart += 7;
                int nameEnd = json.indexOf("\"", nameStart);
                if (nameEnd != -1) {
                    req.setName(json.substring(nameStart, nameEnd));
                }
            }
            
            // 简单解析dynasty字段
            int dynastyStart = json.indexOf("\"dynasty\":\"");
            if (dynastyStart != -1) {
                dynastyStart += 10;
                int dynastyEnd = json.indexOf("\"", dynastyStart);
                if (dynastyEnd != -1) {
                    req.setDynasty(json.substring(dynastyStart, dynastyEnd));
                }
            }
            
            // 简单解析type字段
            int typeStart = json.indexOf("\"type\":\"");
            if (typeStart != -1) {
                typeStart += 7;
                int typeEnd = json.indexOf("\"", typeStart);
                if (typeEnd != -1) {
                    req.setType(json.substring(typeStart, typeEnd));
                }
            }
            
            // 简单解析museum字段
            int museumStart = json.indexOf("\"museum\":\"");
            if (museumStart != -1) {
                museumStart += 9;
                int museumEnd = json.indexOf("\"", museumStart);
                if (museumEnd != -1) {
                    req.setMuseum(json.substring(museumStart, museumEnd));
                }
            }
            
            // 简单解析material字段
            int materialStart = json.indexOf("\"material\":\"");
            if (materialStart != -1) {
                materialStart += 11;
                int materialEnd = json.indexOf("\"", materialStart);
                if (materialEnd != -1) {
                    req.setMaterial(json.substring(materialStart, materialEnd));
                }
            }
            
            // 简单解析description字段
            int descStart = json.indexOf("\"description\":\"");
            if (descStart != -1) {
                descStart += 14;
                int descEnd = json.indexOf("\"", descStart);
                if (descEnd != -1) {
                    req.setDescription(json.substring(descStart, descEnd));
                }
            }
            
            return req;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public byte[] batchExport(List<Long> ids) {
        List<CulturalRelic> relics;
        if (ids != null && !ids.isEmpty()) {
            relics = mapper.selectListByIds(ids);
        } else {
            relics = mapper.selectAll();
        }
        
        // 简化导出为CSV格式
        StringBuilder csvContent = new StringBuilder();
        csvContent.append("ID,名称,朝代,类型,博物馆,材质,热度,描述,状态,创建时间\n");
        
        for (CulturalRelic relic : relics) {
            csvContent.append(relic.getId()).append(",");
            csvContent.append(relic.getName()).append(",");
            csvContent.append(relic.getDynasty() != null ? relic.getDynasty() : "").append(",");
            csvContent.append(relic.getType() != null ? relic.getType() : "").append(",");
            csvContent.append(relic.getMuseum() != null ? relic.getMuseum() : "").append(",");
            csvContent.append(relic.getMaterial() != null ? relic.getMaterial() : "").append(",");
            csvContent.append(relic.getHeatScore() != null ? relic.getHeatScore() : 0).append(",");
            csvContent.append(relic.getDescription() != null ? relic.getDescription().replace(",", ";") : "").append(",");
            csvContent.append(relic.getStatus() != null ? relic.getStatus() : 1).append(",");
            csvContent.append(relic.getCreateTime() != null ? relic.getCreateTime().toString() : "").append("\n");
        }
        
        return csvContent.toString().getBytes(StandardCharsets.UTF_8);
    }
}