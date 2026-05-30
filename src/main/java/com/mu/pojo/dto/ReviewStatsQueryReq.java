package com.mu.pojo.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReviewStatsQueryReq {

    /** 统计开始日期 */
    private LocalDate startDate;

    /** 统计结束日期 */
    private LocalDate endDate;

    /** 审核员ID（按审核员维度统计时传入） */
    private Long reviewerId;
}
