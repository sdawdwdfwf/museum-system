package com.mu.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CulturalRelicReq {

    /** 文物名称 */
    @NotBlank(message = "文物名称不能为空")
    private String name;

    /** 所属朝代/年代 */
    private String dynasty;

    /** 文物类型 */
    private String type;

    /** 所属博物馆 */
    private String museum;

    /** 材质 */
    private String material;

    /** 文物描述 */
    private String description;

    /** 封面图片URL */
    private String coverImage;
}
