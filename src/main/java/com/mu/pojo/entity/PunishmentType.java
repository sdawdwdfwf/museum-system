package com.mu.pojo.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Table("sys_punishment_type")
public class PunishmentType {

    /** 处罚类型ID */
    @Id(keyType = KeyType.Auto)
    private Integer id;

    /** 处罚类型唯一标识（如 comment、file_upload） */
    private String typeCode;

    /** 处罚名称（如 禁止评论） */
    private String typeName;

    /** 处罚说明 */
    private String description;

    /** 状态：1启用 0禁用 */
    public static final int ENABLE = 1;
    public static final int DISABLE = 0;
    private Integer status;
}
