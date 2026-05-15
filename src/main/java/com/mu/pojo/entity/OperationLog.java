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

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 操作人ID */
    private Long userId;

    /** 操作人用户名 */
    private String username;

    /** 操作类型 */
    private String operationType;

    /** 操作对象 */
    private String targetObject;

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
