package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.BackupRecord;

import java.io.File;

public interface BackupService extends IService<BackupRecord> {

    BackupRecord backup();

    void restore(Long id);

    PageResult<BackupRecord> page(PageQuery req);

    File getFile(Long id);
}
