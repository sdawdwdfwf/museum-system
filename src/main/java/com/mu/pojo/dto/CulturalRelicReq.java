package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CulturalRelicReq {

    @NotBlank(message = "文物名称不能为空")
    private String name;

    private String dynasty;

    private String type;

    private String museum;

    private String material;

    private Integer heatScore;

    private String description;

    private String coverImage;

    private Integer status;
}