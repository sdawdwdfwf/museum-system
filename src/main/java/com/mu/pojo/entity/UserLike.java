package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("user_like")
public class UserLike {

    @Id
    private Long userId;

    /** 点赞目标类型：relic文物 comment评论 */
    public static String Relic = "relic";
    public static String Comment = "comment";
    @Id
    private String targetType;

    /** 点赞目标ID */
    @Id
    private Long targetId;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
