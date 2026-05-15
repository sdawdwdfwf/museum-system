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
@Table("user_comment_image")
public class UserCommentImage {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 关联的评论ID */
    private Long commentId;

    /** 图片存储路径或URL */
    private String imageUrl;

    /** 图片排序 */
    private Integer sortOrder;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
