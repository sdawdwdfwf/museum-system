package com.mu.pojo.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.RelationManyToOne;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Table("content_review")
public class ContentReview {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 提交用户ID */
    private Long userId;

    /** 内容类型：comment评论 image图片 video视频 */
    private String contentType;

    /** 文本内容（如果是评论） */
    private String contentText;

    /** 媒体文件URL（如果是图片/视频） */
    private String mediaUrl;

    /** 来源子系统（app/web） */
    private String sourceSystem;

    /** 审核状态：0待审核 1通过 2拒绝 */
    public static final int PENDING = 0;
    public static final int APPROVED = 1;
    public static final int REJECTED = 2;
    private Integer status;

    /** 拒绝原因 */
    private String rejectReason;

    /** 审核员ID */
    private Long reviewerId;

    /** 审核完成时间 */
    private LocalDateTime reviewTime;

    /** 提交时间 */
    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    @RelationManyToOne(selfField = "userId", targetField = "id")
    private User user;

    @RelationManyToOne(selfField = "reviewerId", targetField = "id")
    private User reviewer;
}
