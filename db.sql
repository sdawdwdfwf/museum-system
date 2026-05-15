-- 0. 创建数据库并使用
CREATE DATABASE IF NOT EXISTS museum_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE museum_system;

-- 1. 角色表
CREATE TABLE `sys_role`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    `role_code`   VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码(如: admin)',
    `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称(如: 管理员)',
    `description` VARCHAR(200) COMMENT '角色描述',
    `status`      TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    INDEX idx_role_code (`role_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色表';

-- 2. 权限表
CREATE TABLE `sys_permission`
(
    `id`            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    `perm_code`     VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识(如: user:add)',
    `perm_name`     VARCHAR(50)  NOT NULL COMMENT '权限名称',
    INDEX idx_perm_code (`perm_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='权限表';

-- 3. 角色与权限关联表
CREATE TABLE `sys_role_permission`
(
    `role_id`       BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`role_id`, `permission_id`),
    FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`),
    FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色权限关联表';

-- 4. 用户表
CREATE TABLE `sys_user`
(
    `id`              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`        VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname`        VARCHAR(50) COMMENT '昵称',
    `avatar_url`      VARCHAR(255) COMMENT '头像url',
    `register_source` VARCHAR(50) DEFAULT 'system' COMMENT '注册来源(如: web harmony)',
    `status`          TINYINT     DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `role_id`         BIGINT       NOT NULL COMMENT '关联的角色ID',
    `create_time`     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (`username`),
    INDEX idx_role_id (`role_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 5. 系统操作日志表
CREATE TABLE `sys_operation_log`
(
    `id`             BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`        BIGINT NOT NULL COMMENT '操作人ID',
    `username`       VARCHAR(50) COMMENT '操作人用户名',
    `operation_type` VARCHAR(50) COMMENT '操作类型',
    `target_object`  VARCHAR(100) COMMENT '操作对象',
    `request_method` VARCHAR(10) COMMENT '请求方式',
    `request_url`    VARCHAR(200) COMMENT '请求接口路径',
    `ip_address`     VARCHAR(50) COMMENT '操作IP地址',
    `create_time`    TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (`user_id`),
    INDEX idx_create_time (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统操作日志表';

-- 6. 处罚类型字典表 (去重后保留一份)
CREATE TABLE `sys_punishment_type`
(
    `id`          INT PRIMARY KEY AUTO_INCREMENT COMMENT '处罚类型ID',
    `type_code`   VARCHAR(50) NOT NULL UNIQUE COMMENT '处罚类型唯一标识（如 ban_comment）',
    `type_name`   VARCHAR(50) NOT NULL COMMENT '处罚名称（如 禁止评论）',
    `description` VARCHAR(200) COMMENT '处罚说明',
    `status`      TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    INDEX idx_type_code (`type_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='处罚类型字典表';

-- 7. 用户处罚记录表 (去重后保留一份)
CREATE TABLE `sys_user_punishment`
(
    `id`                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`            BIGINT       NOT NULL COMMENT '被处罚的用户ID',
    `punishment_type_id` INT          NOT NULL COMMENT '关联的处罚类型ID',
    `reason`             VARCHAR(255) NOT NULL COMMENT '处罚原因',
    `operator_id`        BIGINT COMMENT '执行处罚的管理员ID',
    `start_time`         TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '处罚开始时间',
    `end_time`           TIMESTAMP    NULL COMMENT '处罚结束时间（NULL代表永久处罚）',
    `status`             TINYINT   DEFAULT 1 COMMENT '状态：1生效中 0已解除/已过期',
    `create_time`        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (`user_id`),
    INDEX idx_status_end (`status`, `end_time`),
    FOREIGN KEY (`punishment_type_id`) REFERENCES `sys_punishment_type` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户处罚记录表';

-- 8. 文物基础信息表
CREATE TABLE `cultural_relic`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文物ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '文物名称',
    `dynasty`     VARCHAR(50) COMMENT '所属朝代/年代',
    `type`        VARCHAR(50) COMMENT '文物类型',
    `museum`      VARCHAR(100) COMMENT '所属博物馆',
    `material`    VARCHAR(50) COMMENT '材质',
    `heat_score`  INT       DEFAULT 0 COMMENT '热度值',
    `description` TEXT COMMENT '文物文本描述',
    `cover_image` VARCHAR(255) COMMENT '封面图片URL',
    `status`      TINYINT   DEFAULT 1 COMMENT '状态：1上架 0下架',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FULLTEXT INDEX ft_name_desc (`name`, `description`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='文物基础信息表';

-- 9. 知识图谱实体表
CREATE TABLE `kg_entity`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `entity_name` VARCHAR(100) NOT NULL COMMENT '实体名称',
    `entity_type` VARCHAR(50) COMMENT '实体类型',
    `description` TEXT COMMENT '实体描述',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='知识图谱实体表';

-- 10. 知识图谱关系表
CREATE TABLE `kg_relation`
(
    `id`            BIGINT PRIMARY KEY AUTO_INCREMENT,
    `subject_id`    BIGINT      NOT NULL COMMENT '主体ID',
    `subject_type`  VARCHAR(20) COMMENT '主体类型：relic文物 entity实体',
    `object_id`     BIGINT      NOT NULL COMMENT '客体ID',
    `object_type`   VARCHAR(20) COMMENT '客体类型：relic文物 entity实体',
    `relation_name` VARCHAR(50) NOT NULL COMMENT '关系名称',
    `create_time`   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_subject (`subject_id`, `subject_type`),
    INDEX idx_object (`object_id`, `object_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='知识图谱关系表';

-- 11. 敏感词库表
CREATE TABLE `sensitive_word`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `word`        VARCHAR(100) NOT NULL COMMENT '敏感词内容',
    `category`    VARCHAR(50) COMMENT '分类（如政治、暴恐、违禁）',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_word (`word`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='敏感词库表';

-- 12. 内容审核表
CREATE TABLE `content_review`
(
    `id`            BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`       BIGINT      NOT NULL COMMENT '提交用户ID',
    `content_type`  VARCHAR(20) NOT NULL COMMENT '内容类型：comment评论 image图片 video视频',
    `content_text`  TEXT COMMENT '文本内容（如果是评论）',
    `media_url`     VARCHAR(255) COMMENT '媒体文件URL（如果是图片/视频）',
    `source_system` VARCHAR(50) COMMENT '来源子系统（app/web）',
    `status`        TINYINT   DEFAULT 0 COMMENT '审核状态：0待审核 1通过 2拒绝',
    `reject_reason` VARCHAR(255) COMMENT '拒绝原因',
    `reviewer_id`   BIGINT COMMENT '审核员ID',
    `review_time`   TIMESTAMP   NULL COMMENT '审核完成时间',
    `create_time`   TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    INDEX idx_status_time (`status`, `create_time`),
    INDEX idx_user_id (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='内容审核表';

-- 13. 用户收藏夹表
CREATE TABLE `user_collection_folder`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
    `folder_name` VARCHAR(50) NOT NULL COMMENT '收藏夹名称',
    `description` VARCHAR(200) COMMENT '简介',
    `is_public`   TINYINT   DEFAULT 0 COMMENT '是否公开：1是 0否',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户收藏夹表';

-- 14. 收藏夹与文物关联表
CREATE TABLE `collection_relic_rel`
(
    `folder_id`   BIGINT NOT NULL COMMENT '收藏夹ID',
    `relic_id`    BIGINT NOT NULL COMMENT '文物ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`folder_id`, `relic_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='收藏夹文物关联表';

-- 15. 用户点赞表
CREATE TABLE `user_like`
(
    `user_id`     BIGINT      NOT NULL,
    `target_type` VARCHAR(20) NOT NULL COMMENT '点赞目标类型：relic文物 comment评论',
    `target_id`   BIGINT      NOT NULL COMMENT '点赞目标ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `target_type`, `target_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户点赞表';

-- 16. 用户评论主表
CREATE TABLE `user_comment`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT NOT NULL COMMENT '用户ID',
    `relic_id`    BIGINT NOT NULL COMMENT '关联文物ID',
    `content`     TEXT   NOT NULL COMMENT '评论内容',
    `like_count`  INT       DEFAULT 0 COMMENT '获赞数',
    `status`      TINYINT   DEFAULT 1 COMMENT '状态：1正常 0被隐藏/删除',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    INDEX idx_relic_id (`relic_id`),
    INDEX idx_user_id (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户评论主表';

-- 17. 评论图片关联表
CREATE TABLE `user_comment_image`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `comment_id`  BIGINT       NOT NULL COMMENT '关联的评论ID',
    `image_url`   VARCHAR(255) NOT NULL COMMENT '图片存储路径或URL',
    `sort_order`  INT       DEFAULT 0 COMMENT '图片排序',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comment_id (`comment_id`),
    FOREIGN KEY (`comment_id`) REFERENCES `user_comment` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='评论图片关联表';

-- 18. 数据库备份记录表
CREATE TABLE `sys_backup_record`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT,
    `backup_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
    `file_size`   BIGINT COMMENT '文件大小/byte',
    `file_path`   VARCHAR(255) COMMENT '备份文件存储路径',
    `operator_id` BIGINT COMMENT '操作人ID',
    `status`      TINYINT   DEFAULT 1 COMMENT '状态：1成功 0失败',
    INDEX idx_backup_time (`backup_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='数据库备份记录表';