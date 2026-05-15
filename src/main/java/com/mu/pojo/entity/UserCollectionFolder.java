package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.RelationManyToMany;
import com.mybatisflex.annotation.RelationManyToOne;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
@Table("user_collection_folder")
public class UserCollectionFolder {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 收藏夹名称 */
    private String folderName;

    /** 简介 */
    private String description;

    /** 是否公开：1是 0否 */
    public static final int PUBLIC = 1;
    public static final int PRIVATE = 0;
    private Integer isPublic;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    @Column(onInsertValue = "now()", onUpdateValue = "now()")
    private LocalDateTime updateTime;

    @RelationManyToOne(selfField = "userId", targetField = "id")
    private User user;

    @RelationManyToMany(selfField = "id", targetField = "id",
            joinTable = "collection_relic_rel",
            joinSelfColumn = "folder_id", joinTargetColumn = "relic_id")
    private List<CulturalRelic> relics;
}
