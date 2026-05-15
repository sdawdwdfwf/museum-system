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
@Table("kg_entity")
public class KgEntity {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 实体名称 */
    private String entityName;

    /** 实体类型 */
    private String entityType;

    /** 实体描述 */
    private String description;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
