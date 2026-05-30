package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class ContentReviewQueryReq extends PageQuery {

    private String contentType;
    private String sourceSystem;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
