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
@Table("kg_relation")
public class KgRelation {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 主体ID */
    private Long subjectId;

    /** 主体类型：relic文物 entity实体 */
    private String subjectType;

    /** 客体ID */
    private Long objectId;

    /** 客体类型：relic文物 entity实体 */
    private String objectType;

    /** 关系名称 */
    private String relationName;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
