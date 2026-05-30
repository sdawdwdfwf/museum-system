package com.mu.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RelicExportReq {

    /** 文物ID列表 */
    @NotEmpty(message = "文物ID列表不能为空")
    private List<Long> ids;

    /** 导出格式（json 或 csv） */
    private String format = "json";
}
