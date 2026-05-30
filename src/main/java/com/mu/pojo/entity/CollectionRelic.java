package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("collection_relic_rel")
public class CollectionRelic {

    @Id
    private Long folderId;

    @Id
    private Long relicId;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
