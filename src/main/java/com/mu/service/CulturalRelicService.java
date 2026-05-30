package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.vo.RelicDetailVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface CulturalRelicService extends IService<CulturalRelic> {

    PageResult<CulturalRelic> page(CulturalRelicQueryReq req);

    RelicDetailVo getDetailVo(Long id);

    Map<String, Object> getDetailWithKg(Long id);

    List<CulturalRelic> getRelated(Long id);

    void like(Long relicId);

    void addCulturalRelic(CulturalRelicReq req);

    void updateCulturalRelic(Long id, CulturalRelicReq req);

    void deleteCulturalRelic(Long id);

    void batchImport(MultipartFile file);

    byte[] batchExport(List<Long> ids, String format);
}
