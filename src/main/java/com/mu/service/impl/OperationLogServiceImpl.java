package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.text.csv.CsvWriter;
import cn.hutool.core.util.StrUtil;
import com.mu.pojo.entity.User;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.OperationLogMapper;
import com.mu.pojo.dto.OperationLogQueryReq;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.OperationLog;
import com.mu.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.mu.pojo.entity.table.OperationLogTableDef.OPERATION_LOG;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    private final HttpServletRequest request;
    private final ObjectMapper objectMapper;

    @Override
    public void logOperation(String operationType, String targetObject, String details) {
        this.save(buildLog(OperationLog.TYPE_OPERATION, operationType, targetObject, details));
    }

    @Override
    public void logSecurity(String operationType, String targetObject, String details) {
        this.save(buildLog(OperationLog.TYPE_SECURITY, operationType, targetObject, details));
    }

    @Override
    public void logSystem(String operationType, String targetObject, String details) {
        this.save(buildLog(OperationLog.TYPE_SYSTEM, operationType, targetObject, details));
    }

    @Override
    public PageResult<OperationLog> page(OperationLogQueryReq req) {
        Page<OperationLog> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<OperationLog> result = this.page(page, buildQuery(req));
        return new PageResult<>(result.getRecords(), result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }

    private QueryWrapper buildQuery(OperationLogQueryReq req) {
        QueryWrapper qw = QueryWrapper.create()
                .eq(OperationLog::getUserId, req.getUserId(), req.getUserId() != null)
                .like(OperationLog::getUsername, req.getUsername(),
                        StrUtil.isNotBlank(req.getUsername()))
                .eq(OperationLog::getLogType, req.getLogType(),
                        StrUtil.isNotBlank(req.getLogType()))
                .eq(OperationLog::getOperationType, req.getOperationType(),
                        StrUtil.isNotBlank(req.getOperationType()))
                .ge(OperationLog::getCreateTime, req.getStartTime(), req.getStartTime() != null)
                .le(OperationLog::getCreateTime, req.getEndTime(), req.getEndTime() != null)
                .orderBy(OperationLog::getCreateTime, false);
        if (StrUtil.isNotBlank(req.getKeyword())) {
            qw.and(OPERATION_LOG.TARGET_OBJECT.like(req.getKeyword()).or(OPERATION_LOG.DETAILS.like(req.getKeyword())));
        }
        return qw;
    }

    @Override
    @SneakyThrows
    public byte[] export(OperationLogQueryReq req, String format) {
        QueryWrapper qw = buildQuery(req);
        List<OperationLog> list = this.list(qw);
        if ("json".equalsIgnoreCase(format)) {
            return objectMapper.writeValueAsBytes(list);
        }
        StringWriter sw = new StringWriter();

        try (CsvWriter writer = CsvUtil.getWriter(sw)) {
            writer.writeLine("ID", "操作人", "操作时间", "日志类型", "操作类型", "操作对象", "详情", "IP地址");

            for (OperationLog log : list) {
                writer.writeLine(
                        String.valueOf(log.getId()),
                        log.getUsername() != null ? log.getUsername() : "",
                        log.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        log.getLogType(),
                        log.getOperationType() != null ? log.getOperationType() : "",
                        log.getTargetObject() != null ? log.getTargetObject() : "",
                        log.getDetails() != null ? log.getDetails() : "",
                        log.getIpAddress() != null ? log.getIpAddress() : ""
                );
            }
        }
        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    private OperationLog buildLog(String logType, String operationType, String targetObject, String details) {
        return new OperationLog()
                .setLogType(logType)
                .setOperationType(operationType)
                .setTargetObject(targetObject)
                .setDetails(details)
                .setRequestMethod(request.getMethod())
                .setRequestUrl(request.getRequestURI())
                .setIpAddress(request.getRemoteAddr())
                .setUserId(StpUtil.getLoginIdAsLong())
                .setUsername(StpUtil.getTokenSession().get("user", new User()).getUsername());
    }
}
