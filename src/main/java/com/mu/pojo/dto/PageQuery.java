package com.mu.pojo.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageQuery {

    /** 页码 */
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum;

    /** 每页大小 */
    @Min(value = 1, message = "每页大小最小为1")
    private Integer pageSize;

    public Integer getPageNum() {
        if (pageNum == null) {
            pageNum = 1;
        }
        return pageNum;
    }

    public Integer getPageSize() {
        if (pageSize == null) {
            pageSize = 10;
        }
        return pageSize;
    }
}
