package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CulturalRelicQueryReq;
import com.mu.pojo.dto.CulturalRelicReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.CulturalRelic;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CulturalRelicService extends IService<CulturalRelic> {

    /**
     * 新增文物
     */
    void addCulturalRelic(CulturalRelicReq req);

    /**
     * 修改文物数据
     */
    void updateCulturalRelic(Long id, CulturalRelicReq req);

    /**
     * 删除文物数据
     */
    void deleteCulturalRelic(Long id);

    /**
     * 查询文物数据列表
     */
    PageResult<CulturalRelic> page(CulturalRelicQueryReq req);

    /**
     * 批量导入（CSV/JSON格式）
     */
    void batchImport(MultipartFile file);

    /**
     * 批量导出
     */
    byte[] batchExport(List<Long> ids);
}