package com.mu.pojo.vo;

import lombok.Data;

@Data
public class RelicDetailVo {

    /** 文物ID */
    private Long id;

    /** 文物名称 */
    private String name;

    /** 所属朝代/年代 */
    private String dynasty;

    /** 文物类型 */
    private String type;

    /** 所属博物馆 */
    private String museum;

    /** 材质 */
    private String material;

    /** 文物文本描述 */
    private String description;

    /** 封面图片URL */
    private String coverImage;

    /** 当前用户是否已点赞 */
    private Boolean liked;
}
