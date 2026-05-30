package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.OperationLogQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {

    void logOperation(String operationType, String targetObject, String details);

    void logSecurity(String operationType, String targetObject, String details);

    void logSystem(String operationType, String targetObject, String details);

    PageResult<OperationLog> page(OperationLogQueryReq req);

    byte[] export(OperationLogQueryReq req, String format);
}
