package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CulturalRelicQueryReq extends PageQuery {

    private String name;

    private String dynasty;

    private String type;

    private String museum;

    private Integer status;
}