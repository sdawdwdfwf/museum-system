package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class ContentReviewQueryReq extends PageQuery {

    /** 内容类型（comment 评论，image 图片，video 视频） */
    private String contentType;

    /** 来源子系统（app/web） */
    private String sourceSystem;

    /** 审核状态（0 待审核，1 通过，2 拒绝） */
    private Integer status;

    /** 提交开始时间 */
    private LocalDateTime startTime;

    /** 提交结束时间 */
    private LocalDateTime endTime;
}
