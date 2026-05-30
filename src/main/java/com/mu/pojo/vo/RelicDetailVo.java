package com.mu.pojo.vo;

import lombok.Data;

@Data
public class RelicDetailVo {

    private Long id;
    private String name;
    private String dynasty;
    private String type;
    private String museum;
    private String material;
    private String description;
    private String coverImage;
    private Boolean liked;
}
