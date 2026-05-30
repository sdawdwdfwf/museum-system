-- ====================================================
-- 测试数据初始化
-- ====================================================

DROP DATABASE IF EXISTS museum_system;
CREATE DATABASE museum_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE museum_system;

-- 建表
CREATE TABLE `sys_role`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    `role_code`   VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) COMMENT '角色描述',
    `status`      TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    INDEX idx_role_code (`role_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色表';

CREATE TABLE `sys_permission`
(
    `id`        BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    `perm_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识',
    `perm_name` VARCHAR(50)  NOT NULL COMMENT '权限名称',
    INDEX idx_perm_code (`perm_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='权限表';

CREATE TABLE `sys_role_permission`
(
    `role_id`       BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`role_id`, `permission_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='角色权限关联表';

CREATE TABLE `sys_user`
(
    `id`              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`        VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname`        VARCHAR(50) COMMENT '昵称',
    `avatar_url`      VARCHAR(255) COMMENT '头像url',
    `register_source` VARCHAR(50) DEFAULT 'system' COMMENT '注册来源',
    `status`          TINYINT     DEFAULT 1 COMMENT '状态：1启用 0禁用',
    `role_id`         BIGINT       NOT NULL COMMENT '关联的角色ID',
    `create_time`     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (`username`),
    INDEX idx_role_id (`role_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

CREATE TABLE `sys_punishment_type`
(
    `id`          INT PRIMARY KEY AUTO_INCREMENT COMMENT '处罚类型ID',
    `type_code`   VARCHAR(50) NOT NULL UNIQUE COMMENT '处罚类型唯一标识',
    `type_name`   VARCHAR(50) NOT NULL COMMENT '处罚名称',
    `description` VARCHAR(200) COMMENT '处罚说明',
    `status`      TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
    INDEX idx_type_code (`type_code`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='处罚类型字典表';

CREATE TABLE `sys_user_punishment`
(
    `id`                 BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '处罚记录ID',
    `user_id`            BIGINT       NOT NULL COMMENT '被处罚的用户ID',
    `punishment_type_id` INT          NOT NULL COMMENT '关联的处罚类型ID',
    `reason`             VARCHAR(255) NOT NULL COMMENT '处罚原因',
    `operator_id`        BIGINT COMMENT '执行处罚的管理员ID',
    `start_time`         TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '处罚开始时间',
    `end_time`           TIMESTAMP    NULL COMMENT '处罚结束时间',
    `status`             TINYINT   DEFAULT 1 COMMENT '状态：1生效中 0已解除/已过期',
    `create_time`        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (`user_id`),
    INDEX idx_status_end (`status`, `end_time`),
    FOREIGN KEY (`punishment_type_id`) REFERENCES `sys_punishment_type` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户处罚记录表';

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
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='文物基础信息表';

CREATE TABLE `kg_entity`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '实体ID',
    `entity_name` VARCHAR(100) NOT NULL COMMENT '实体名称',
    `entity_type` VARCHAR(50) COMMENT '实体类型',
    `description` TEXT COMMENT '实体描述',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='知识图谱实体表';

CREATE TABLE `kg_relation`
(
    `id`            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系ID',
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

CREATE TABLE `sensitive_word`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '敏感词ID',
    `word`        VARCHAR(100) NOT NULL COMMENT '敏感词内容',
    `category`    VARCHAR(50) COMMENT '分类',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_word (`word`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='敏感词库表';

CREATE TABLE `content_review`
(
    `id`            BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审核ID',
    `user_id`       BIGINT      NOT NULL COMMENT '提交用户ID',
    `content_type`  VARCHAR(20) NOT NULL COMMENT '内容类型：comment评论 image图片 video视频',
    `content_text`  TEXT COMMENT '文本内容',
    `media_url`     VARCHAR(255) COMMENT '媒体文件URL',
    `source_system` VARCHAR(50) COMMENT '来源子系统',
    `status`        TINYINT   DEFAULT 0 COMMENT '审核状态：0待审核 1通过 2拒绝',
    `reject_reason` VARCHAR(255) COMMENT '拒绝原因',
    `reviewer_id`   BIGINT COMMENT '审核员ID',
    `review_time`   TIMESTAMP   NULL COMMENT '审核完成时间',
    `create_time`   TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    INDEX idx_status_time (`status`, `create_time`),
    INDEX idx_user_id (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='内容审核表';

CREATE TABLE `user_collection_folder`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏夹ID',
    `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
    `folder_name` VARCHAR(50) NOT NULL COMMENT '收藏夹名称',
    `description` VARCHAR(200) COMMENT '简介',
    `is_public`   TINYINT   DEFAULT 0 COMMENT '是否公开：1是 0否',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户收藏夹表';

CREATE TABLE `collection_relic_rel`
(
    `folder_id`   BIGINT NOT NULL COMMENT '收藏夹ID',
    `relic_id`    BIGINT NOT NULL COMMENT '文物ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`folder_id`, `relic_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='收藏夹文物关联表';

CREATE TABLE `user_like`
(
    `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
    `target_type` VARCHAR(20) NOT NULL COMMENT '点赞目标类型：relic文物 comment评论',
    `target_id`   BIGINT      NOT NULL COMMENT '点赞目标ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`, `target_type`, `target_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户点赞表';

CREATE TABLE `user_comment`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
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

CREATE TABLE `user_comment_image`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID',
    `comment_id`  BIGINT       NOT NULL COMMENT '关联的评论ID',
    `image_url`   VARCHAR(255) NOT NULL COMMENT '图片存储路径或URL',
    `sort_order`  INT       DEFAULT 0 COMMENT '图片排序',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comment_id (`comment_id`),
    FOREIGN KEY (`comment_id`) REFERENCES `user_comment` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='评论图片关联表';

CREATE TABLE `sys_operation_log`
(
    `id`             BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id`        BIGINT COMMENT '操作人ID',
    `username`       VARCHAR(50) COMMENT '操作人用户名',
    `log_type`       VARCHAR(20) NOT NULL DEFAULT 'operation' COMMENT '日志类型：operation操作 security安全 system系统',
    `operation_type` VARCHAR(50) COMMENT '操作类型',
    `target_object`  VARCHAR(100) COMMENT '操作对象',
    `details`        TEXT COMMENT '详细信息（JSON格式）',
    `request_method` VARCHAR(10) COMMENT '请求方式',
    `request_url`    VARCHAR(200) COMMENT '请求接口路径',
    `ip_address`     VARCHAR(50) COMMENT '操作IP地址',
    `create_time`    TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (`user_id`),
    INDEX idx_create_time (`create_time`),
    INDEX idx_log_type (`log_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='系统操作日志表';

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

-- ====================================================
-- 角色
-- ====================================================
INSERT INTO sys_role (id, role_code, role_name, description)
VALUES (1, 'super_admin', '超级管理员', '拥有系统全部权限'),
       (2, 'data_admin', '数据管理员', '管理文物数据和知识图谱'),
       (3, 'content_admin', '内容管理员', '管理用户、内容审核、处罚'),
       (4, 'user', '普通用户', '浏览评论收藏');

-- ====================================================
-- 权限
-- ====================================================
INSERT INTO sys_permission (perm_code, perm_name)
VALUES ('user:list', '查询用户列表'),
       ('user:query', '查询用户详情'),
       ('user:create', '创建管理员'),
       ('user:toggle-status', '启用/禁用用户'),
       ('user:punish', '处罚用户'),
       ('role:list', '查看角色列表'),
       ('role:create', '创建角色'),
       ('role:delete', '删除角色'),
       ('role:update-perms', '修改角色权限'),
       ('perm:list', '查看权限列表'),
       ('perm:current', '查看当前用户权限'),
       ('relic:list', '查看文物列表'),
       ('relic:query', '查看文物详情'),
       ('relic:create', '新增文物'),
       ('relic:update', '修改文物'),
       ('relic:delete', '删除文物'),
       ('relic:import', '批量导入文物'),
       ('relic:export', '批量导出文物'),
       ('review:list', '查看审核列表'),
       ('review:approve', '通过审核'),
       ('review:reject', '拒绝审核'),
       ('review:stats', '审核统计'),
       ('sensitive-word:list', '查看敏感词列表'),
       ('sensitive-word:add', '批量添加敏感词'),
       ('sensitive-word:delete', '批量删除敏感词'),
       ('sensitive-word:import', '文件导入敏感词'),
       ('punishment:type-list', '查看处罚类型'),
       ('punishment:type-create', '创建处罚类型'),
       ('punishment:type-delete', '删除处罚类型'),
       ('punishment:list', '查看处罚记录'),
       ('punishment:create', '执行处罚'),
       ('punishment:revoke', '撤销处罚'),
       ('kg:entity-create', '添加实体'),
       ('kg:entity-update', '修改实体'),
       ('kg:entity-delete', '删除实体'),
       ('kg:entity-query', '查询实体'),
       ('kg:relation-create', '添加关系'),
       ('kg:relation-update', '修改关系'),
       ('kg:relation-delete', '删除关系'),
       ('kg:relation-query', '查询关系'),
       ('comment:list', '查看评论列表'),
       ('comment:create', '发表评论'),
       ('comment:like', '点赞评论'),
       ('collection:list', '查看收藏夹'),
       ('collection:update', '修改收藏夹'),
       ('collection:add-relic', '收藏文物'),
       ('collection:relics', '查看收藏夹文物'),
       ('file:upload', '上传文件'),
       ('dashboard:view', '查看数据看板'),
       ('like:relic', '点赞文物'),
       ('log:list', '查看日志记录'),
       ('log:export', '导出日志'),
       ('backup:manage', '数据库备份管理');

-- ====================================================
-- 角色-权限
-- ====================================================
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id
FROM sys_permission;
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id
FROM sys_permission
WHERE perm_code IN
      ('perm:current', 'relic:list', 'relic:query', 'relic:create', 'relic:update', 'relic:delete', 'relic:import',
       'relic:export', 'file:upload', 'dashboard:view', 'kg:entity-create', 'kg:entity-update', 'kg:entity-delete',
       'kg:entity-query', 'kg:relation-create', 'kg:relation-update', 'kg:relation-delete', 'kg:relation-query');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id
FROM sys_permission
WHERE perm_code IN
      ('perm:current', 'user:list', 'user:query', 'user:toggle-status', 'user:punish', 'review:list', 'review:approve',
       'review:reject', 'review:stats', 'sensitive-word:list', 'sensitive-word:add', 'sensitive-word:delete',
       'sensitive-word:import', 'punishment:type-list', 'punishment:type-create', 'punishment:type-delete',
       'punishment:list', 'punishment:create', 'punishment:revoke', 'comment:list', 'dashboard:view');
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id
FROM sys_permission
WHERE perm_code IN ('perm:current', 'user:query', 'relic:list', 'relic:query', 'relic:export', 'kg:entity-query',
                    'kg:relation-query', 'comment:list', 'comment:create', 'comment:like', 'collection:list',
                    'collection:update', 'collection:add-relic', 'collection:relics', 'file:upload', 'like:relic');

-- ====================================================
-- 用户（密码 123456 → MD5）
-- ====================================================
INSERT INTO sys_user (id, username, password, nickname, register_source, status, role_id)
VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员', 'system', 1, 1),
       (2, 'data_admin', 'e10adc3949ba59abbe56e057f20f883e', '数据管理员', 'system', 1, 2),
       (3, 'content_admin', 'e10adc3949ba59abbe56e057f20f883e', '内容管理员', 'system', 1, 3),
       (4, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'web', 1, 4),
       (5, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'harmony', 1, 4),
       (6, 'wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', 'web', 1, 4);

-- ====================================================
-- 文物
-- ====================================================
INSERT INTO cultural_relic (id, name, dynasty, type, museum, material, heat_score, description, cover_image)
VALUES (1, '清明上河图', '北宋', '绘画', '故宫博物院', '绢本', 980, '张择端所作，描绘北宋汴京繁华景象。',
        '/files/image/qingming.jpg'),
       (2, '曾侯乙编钟', '战国', '青铜器', '湖北省博物馆', '青铜', 850, '迄今发现数量最多、音律最全的编钟。',
        '/files/image/bianzhong.jpg'),
       (3, '兰亭序', '东晋', '书法', '故宫博物院', '纸本', 920, '王羲之天下第一行书。', '/files/image/lanting.jpg'),
       (4, '司母戊鼎', '商代', '青铜器', '中国国家博物馆', '青铜', 780, '商代晚期青铜礼器，重832.84千克。',
        '/files/image/simuwu.jpg'),
       (5, '汝窑天青釉碗', '宋代', '瓷器', '故宫博物院', '汝瓷', 760, '宋代五大名窑之首汝窑代表作品。',
        '/files/image/ruyao.jpg'),
       (6, '金缕玉衣', '西汉', '玉器', '河北省博物院', '玉', 890, '汉代帝王殓服，金丝编缀玉片而成。',
        '/files/image/jinlv.jpg'),
       (7, '兵马俑', '秦代', '陶俑', '秦始皇兵马俑博物馆', '陶', 999, '世界第八大奇迹。', '/files/image/bingmayong.jpg'),
       (8, '溪山行旅图', '北宋', '绘画', '台北故宫博物院', '绢本', 650, '范宽山水画经典之作。',
        '/files/image/xishan.jpg'),
       (9, '越王勾践剑', '春秋', '青铜器', '湖北省博物馆', '青铜', 820, '历经两千余年依然锋利。',
        '/files/image/goujian.jpg'),
       (10, '千里江山图', '北宋', '绘画', '故宫博物院', '绢本', 880, '王希孟青绿山水画巅峰。',
        '/files/image/qianli.jpg');

-- ====================================================
-- 处罚类型
-- ====================================================
INSERT INTO sys_punishment_type (id, type_code, type_name, description)
VALUES (1, 'comment', '禁止评论', '禁止用户在文物下发表评论'),
       (2, 'upload', '禁止上传', '禁止用户上传图片、音视频等文件'),
       (3, 'account', '封禁账号', '永久或暂时封禁用户账号');

-- ====================================================
-- 敏感词
-- ====================================================
INSERT INTO sensitive_word (word, category)
VALUES ('敏感词1', '政治'),
       ('敏感词2', '暴恐'),
       ('违禁品', '违禁'),
       ('毒品', '违禁'),
       ('赌博', '违禁'),
       ('色情', '色情');

-- ====================================================
-- 知识图谱实体
-- ====================================================
INSERT INTO kg_entity (id, entity_name, entity_type, description)
VALUES (1, '张择端', 'person', '北宋画家'),
       (2, '王羲之', 'person', '东晋书法家'),
       (3, '范宽', 'person', '北宋山水画家'),
       (4, '王希孟', 'person', '北宋画家'),
       (5, '故宫博物院', 'institution', '中国最大的古代文化艺术博物馆'),
       (6, '湖北省博物馆', 'institution', '湖北省规模最大的博物馆'),
       (7, '中国国家博物馆', 'institution', '中国最高历史文化艺术殿堂'),
       (8, '北宋', 'period', '经济文化最繁荣的时代之一'),
       (9, '战国', 'period', '动荡与变革的时代'),
       (10, '青铜器', 'category', '中国青铜文化的代表性器物');

-- ====================================================
-- 知识图谱关系
-- ====================================================
INSERT INTO kg_relation (subject_id, subject_type, object_id, object_type, relation_name)
VALUES (1, 'relic', 1, 'entity', '作者'),
       (1, 'relic', 5, 'entity', '收藏于'),
       (1, 'relic', 8, 'entity', '所属时期'),
       (3, 'relic', 2, 'entity', '作者'),
       (3, 'relic', 5, 'entity', '收藏于'),
       (8, 'relic', 3, 'entity', '作者'),
       (10, 'relic', 4, 'entity', '作者'),
       (10, 'relic', 5, 'entity', '收藏于'),
       (10, 'relic', 8, 'entity', '所属时期'),
       (2, 'relic', 6, 'entity', '收藏于'),
       (2, 'relic', 9, 'entity', '所属时期'),
       (4, 'relic', 7, 'entity', '收藏于'),
       (9, 'relic', 6, 'entity', '收藏于'),
       (2, 'relic', 10, 'entity', '所属类型'),
       (4, 'relic', 10, 'entity', '所属类型'),
       (9, 'relic', 10, 'entity', '所属类型');

-- ====================================================
-- 内容审核
-- ====================================================
INSERT INTO content_review (user_id, content_type, content_text, source_system, status, reviewer_id, review_time)
VALUES (4, 'comment', '这幅画的笔法真是精妙绝伦', 'web', 1, 3, DATE_SUB(NOW(), INTERVAL 5 DAY)),
       (5, 'comment', '非常喜欢这件文物', 'harmony', 1, 3, DATE_SUB(NOW(), INTERVAL 4 DAY)),
       (4, 'image', NULL, 'web', 1, 3, DATE_SUB(NOW(), INTERVAL 3 DAY)),
       (6, 'comment', '这是我看过最好的展览', 'web', 1, 3, DATE_SUB(NOW(), INTERVAL 2 DAY)),
       (5, 'comment', '建议大家来看看', 'harmony', 0, NULL, NULL),
       (6, 'comment', '评论内容包含敏感信息需要审核', 'web', 0, NULL, NULL),
       (4, 'video', NULL, 'web', 2, 3, DATE_SUB(NOW(), INTERVAL 1 DAY)),
       (5, 'image', NULL, 'harmony', 0, NULL, NULL);

-- ====================================================
-- 评论
-- ====================================================
INSERT INTO user_comment (id, user_id, relic_id, content, like_count, status)
VALUES (1, 4, 1, '清明上河图真是细节满满', 15, 1),
       (2, 5, 1, '中国文化博大精深', 8, 1),
       (3, 6, 2, '曾侯乙编钟的音色太震撼了', 12, 1),
       (4, 4, 3, '兰亭序的书法太美了', 10, 1),
       (5, 5, 7, '兵马俑的规模太壮观了', 20, 1),
       (6, 6, 9, '越王勾践剑历经千年锋利', 6, 1),
       (7, 4, 10, '千里江山图颜色太惊艳了', 9, 1),
       (8, 5, 4, '司母戊鼎真的大', 7, 1);

-- ====================================================
-- 收藏夹
-- ====================================================
INSERT INTO user_collection_folder (id, user_id, folder_name, description, is_public)
VALUES (1, 4, '我的最爱', '最喜欢的文物', 1),
       (2, 4, '青铜器专题', '精美的青铜器', 0),
       (3, 5, '书画收藏', '书法和绘画', 1),
       (4, 6, '综合收藏', '各类精品文物', 1);

INSERT INTO collection_relic_rel (folder_id, relic_id)
VALUES (1, 1),
       (1, 3),
       (1, 7),
       (2, 2),
       (2, 4),
       (2, 9),
       (3, 3),
       (3, 8),
       (3, 10),
       (4, 1),
       (4, 7),
       (4, 10);

-- ====================================================
-- 点赞
-- ====================================================
INSERT INTO user_like (user_id, target_type, target_id)
VALUES (4, 'relic', 1),
       (4, 'relic', 3),
       (4, 'relic', 7),
       (5, 'relic', 2),
       (5, 'relic', 7),
       (5, 'relic', 10),
       (6, 'relic', 1),
       (6, 'relic', 9),
       (4, 'comment', 1),
       (5, 'comment', 1),
       (6, 'comment', 3);

-- ====================================================
-- 处罚记录（已过期）
-- ====================================================
INSERT INTO sys_user_punishment (user_id, punishment_type_id, reason, operator_id, start_time, end_time, status)
VALUES (6, 1, '发布不当评论', 3, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 0);
