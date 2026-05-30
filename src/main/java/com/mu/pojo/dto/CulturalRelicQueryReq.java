package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CulturalRelicQueryReq extends PageQuery {

    private String name;
    private String dynasty;
    private String type;
    private String museum;
    private String material;
    private Integer status;
    private String sortField;
    private String sortOrder;
}
