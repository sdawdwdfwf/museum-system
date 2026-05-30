package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RelicExportReq {

    @NotEmpty(message = "文物ID列表不能为空")
    private List<Long> ids;

    private String format = "json";
}
