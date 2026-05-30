package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryReq extends PageQuery {

    /** 用户名（模糊匹配） */
    private String username;

    /** 注册来源 */
    private String registerSource;

    /** 角色ID */
    private Long roleId;

    /** 状态：1启用 0禁用 */
    private Integer status;

    /** 注册开始时间 */
    private LocalDateTime startTime;

    /** 注册结束时间 */
    private LocalDateTime endTime;
}
