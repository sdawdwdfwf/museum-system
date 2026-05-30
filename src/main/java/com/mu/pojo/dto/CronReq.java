package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CronReq {

    /** cron表达式 */
    @NotBlank(message = "cron表达式不能为空")
    private String cron;
}
