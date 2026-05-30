package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQueryReq extends PageQuery {

    /** 操作人用户ID */
    private Long userId;

    /** 操作人用户名 */
    private String username;

    /** 日志类型 */
    private String logType;

    /** 操作类型 */
    private String operationType;

    /** 关键字（搜索操作对象和详情） */
    private String keyword;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;
}
