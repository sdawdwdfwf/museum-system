package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.SensitiveWord;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SensitiveWordService extends IService<SensitiveWord> {

    void addBatch(List<String> words, String category);

    PageResult<SensitiveWord> page(PageQuery req);

    void importFromFile(MultipartFile file, String category);
}
