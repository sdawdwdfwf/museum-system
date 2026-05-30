package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("sys_operation_log")
public class OperationLog {

    /** 日志ID */
    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 操作人ID */
    private Long userId;

    /** 操作人用户名 */
    private String username;


    public static final String TYPE_OPERATION = "operation";
    public static final String TYPE_SECURITY = "security";
    public static final String TYPE_SYSTEM = "system";
    /** 日志类型：operation 操作、security 安全、system 系统 */
    private String logType;

    /** 操作类型 */
    private String operationType;

    /** 操作对象 */
    private String targetObject;

    /** 详细信息（JSON） */
    private String details;

    /** 请求方式 */
    private String requestMethod;

    /** 请求接口路径 */
    private String requestUrl;

    /** 操作IP地址 */
    private String ipAddress;

    /** 操作时间 */
    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
