package com.mu.pojo.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReviewStatsQueryReq {

    private LocalDate startDate;
    private LocalDate endDate;
    private Long reviewerId;
}
