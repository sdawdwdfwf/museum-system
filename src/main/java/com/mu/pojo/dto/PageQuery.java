package com.mu.pojo.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageQuery {

    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum;
    @Min(value = 1, message = "每页大小最小为1")
    private Integer pageSize;

    public Integer getPageNum() {
        if(pageNum==null){
            pageNum=1;
        }
        return pageNum;
    }

    public Integer getPageSize() {
        if(pageSize==null){
            pageSize=10;
        }
        return pageSize;
    }
}
