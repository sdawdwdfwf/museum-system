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
@Table("sys_backup_record")
public class BackupRecord {

    @Id(keyType = KeyType.Auto)
    private Long id;

    /**
     * 备份时间
     */
    @Column(onInsertValue = "now()")
    private LocalDateTime backupTime;

    /**
     * 文件大小/byte
     */
    private Long fileSize;

    /**
     * 备份文件存储路径
     */
    private String filePath;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 状态： 0进行中 1成功 2失败
     */
    public static final Integer PROCESS = 0;
    public static final Integer SUCCESS = 1;
    public static final Integer FAILURE = 2;
    private Integer status;
}
