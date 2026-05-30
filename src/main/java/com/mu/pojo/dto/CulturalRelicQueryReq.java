package com.mu.pojo.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CulturalRelicQueryReq extends PageQuery {

    /** 文物名称（模糊匹配） */
    private String name;

    /** 所属朝代 */
    private String dynasty;

    /** 文物类型 */
    private String type;

    /** 所属博物馆 */
    private String museum;

    /** 材质 */
    private String material;

    /** 状态（1 上架，0 下架） */
    private Integer status;

    /** 排序字段 */
    private String sortField;

    /** 排序方式（asc 升序，desc 降序） */
    private String sortOrder;
}
