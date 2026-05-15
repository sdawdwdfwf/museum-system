package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("cultural_relic")
public class CulturalRelic {

    /** 文物ID */
    @Id(keyType = KeyType.Auto)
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

    /** 热度值 */
    private Integer heatScore;

    /** 文物文本描述 */
    private String description;

    /** 封面图片URL */
    private String coverImage;

    /** 状态：1上架 0下架 */
    public static final int LISTED = 1;
    public static final int DELISTED = 0;
    private Integer status;

    /** 录入时间 */
    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updateTime;
}
