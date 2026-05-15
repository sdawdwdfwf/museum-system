package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryReq extends PageQuery {

    private String username;
    private String registerSource;
    private Long roleId;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
