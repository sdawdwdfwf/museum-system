package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.RelationManyToOne;
import com.mybatisflex.annotation.RelationOneToMany;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Accessors(chain = true)
@Table("user_comment")
public class UserComment {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 关联文物ID */
    private Long relicId;

    /** 评论内容 */
    private String content;

    /** 获赞数 */
    private Integer likeCount;

    /** 状态：1正常 0被隐藏/删除 */
    public static final int NORMAL = 1;
    public static final int HIDDEN = 0;
    private Integer status;

    /** 评论时间 */
    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    @RelationManyToOne(selfField = "userId", targetField = "id")
    private User user;

    @RelationManyToOne(selfField = "relicId", targetField = "id")
    private CulturalRelic relic;

    @RelationOneToMany(selfField = "id", targetField = "commentId")
    private List<UserCommentImage> images;
}
