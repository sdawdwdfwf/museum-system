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
@Table("sys_user_punishment")
public class UserPunishment {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 被处罚的用户ID */
    private Long userId;

    /** 关联的处罚类型ID */
    private Integer punishmentTypeId;

    /** 处罚原因 */
    private String reason;

    /** 执行处罚的管理员ID */
    private Long operatorId;

    /** 处罚开始时间 */
    private LocalDateTime startTime;

    /** 处罚结束时间（NULL代表永久处罚） */
    private LocalDateTime endTime;

    /** 状态：1生效中 0已解除/已过期 */
    public static final Integer ACTIVE = 1;
    public static final Integer REVOKED = 0;
    private Integer status;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;

    @RelationManyToOne(selfField = "userId", targetField = "id")
    private User user;

    @RelationManyToOne(selfField = "punishmentTypeId", targetField = "id")
    private PunishmentType punishmentType;

    @RelationManyToOne(selfField = "operatorId", targetField = "id")
    private User operator;
}
