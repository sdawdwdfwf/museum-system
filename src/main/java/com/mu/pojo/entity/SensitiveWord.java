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
@Table("sensitive_word")
public class SensitiveWord {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /** 敏感词内容 */
    private String word;

    /** 分类（如政治、暴恐、违禁） */
    private String category;

    @Column(onInsertValue = "now()")
    private LocalDateTime createTime;
}
