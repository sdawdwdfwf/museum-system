-- MySQL dump 10.13  Distrib 9.6.0, for Linux (x86_64)
--
-- Host: localhost    Database: museum_system
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '518624cd-3d8f-11f1-a486-5239d301b2d0:1-284';

--
-- Table structure for table `collection_relic_rel`
--

DROP TABLE IF EXISTS `collection_relic_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collection_relic_rel` (
  `folder_id` bigint NOT NULL COMMENT '收藏夹ID',
  `relic_id` bigint NOT NULL COMMENT '文物ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`folder_id`,`relic_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收藏夹文物关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collection_relic_rel`
--

LOCK TABLES `collection_relic_rel` WRITE;
/*!40000 ALTER TABLE `collection_relic_rel` DISABLE KEYS */;
INSERT INTO `collection_relic_rel` VALUES (1,1,'2026-05-30 11:23:37'),(1,3,'2026-05-30 11:23:37'),(1,7,'2026-05-30 11:23:37'),(2,2,'2026-05-30 11:23:37'),(2,4,'2026-05-30 11:23:37'),(2,9,'2026-05-30 11:23:37'),(3,3,'2026-05-30 11:23:37'),(3,8,'2026-05-30 11:23:37'),(3,10,'2026-05-30 11:23:37'),(4,1,'2026-05-30 11:23:37'),(4,7,'2026-05-30 11:23:37'),(4,10,'2026-05-30 11:23:37');
/*!40000 ALTER TABLE `collection_relic_rel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `content_review`
--

DROP TABLE IF EXISTS `content_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `content_review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '审核ID',
  `user_id` bigint NOT NULL COMMENT '提交用户ID',
  `content_type` varchar(20) NOT NULL COMMENT '内容类型：comment评论 image图片 video视频',
  `content_text` text COMMENT '文本内容',
  `media_url` varchar(255) DEFAULT NULL COMMENT '媒体文件URL',
  `source_system` varchar(50) DEFAULT NULL COMMENT '来源子系统',
  `status` tinyint DEFAULT '0' COMMENT '审核状态：0待审核 1通过 2拒绝',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '拒绝原因',
  `reviewer_id` bigint DEFAULT NULL COMMENT '审核员ID',
  `review_time` timestamp NULL DEFAULT NULL COMMENT '审核完成时间',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`,`create_time`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='内容审核表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `content_review`
--

LOCK TABLES `content_review` WRITE;
/*!40000 ALTER TABLE `content_review` DISABLE KEYS */;
INSERT INTO `content_review` VALUES (1,4,'comment','这幅画的笔法真是精妙绝伦',NULL,'web',1,NULL,3,'2026-05-25 11:23:37','2026-05-30 11:23:37'),(2,5,'comment','非常喜欢这件文物',NULL,'harmony',1,NULL,3,'2026-05-26 11:23:37','2026-05-30 11:23:37'),(3,4,'image',NULL,NULL,'web',1,NULL,3,'2026-05-27 11:23:37','2026-05-30 11:23:37'),(4,6,'comment','这是我看过最好的展览',NULL,'web',1,NULL,3,'2026-05-28 11:23:37','2026-05-30 11:23:37'),(5,5,'comment','建议大家来看看',NULL,'harmony',0,NULL,NULL,NULL,'2026-05-30 11:23:37'),(6,6,'comment','评论内容包含敏感信息需要审核',NULL,'web',0,NULL,NULL,NULL,'2026-05-30 11:23:37'),(7,4,'video',NULL,NULL,'web',2,NULL,3,'2026-05-29 11:23:37','2026-05-30 11:23:37'),(8,5,'image',NULL,NULL,'harmony',0,NULL,NULL,NULL,'2026-05-30 11:23:37');
/*!40000 ALTER TABLE `content_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cultural_relic`
--

DROP TABLE IF EXISTS `cultural_relic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cultural_relic` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文物ID',
  `name` varchar(100) NOT NULL COMMENT '文物名称',
  `dynasty` varchar(50) DEFAULT NULL COMMENT '所属朝代/年代',
  `type` varchar(50) DEFAULT NULL COMMENT '文物类型',
  `museum` varchar(100) DEFAULT NULL COMMENT '所属博物馆',
  `material` varchar(50) DEFAULT NULL COMMENT '材质',
  `heat_score` int DEFAULT '0' COMMENT '热度值',
  `description` text COMMENT '文物文本描述',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图片URL',
  `status` tinyint DEFAULT '1' COMMENT '状态：1上架 0下架',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '录入时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文物基础信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cultural_relic`
--

LOCK TABLES `cultural_relic` WRITE;
/*!40000 ALTER TABLE `cultural_relic` DISABLE KEYS */;
INSERT INTO `cultural_relic` VALUES (1,'清明上河图','北宋','绘画','故宫博物院','绢本',980,'张择端所作，描绘北宋汴京繁华景象。','/files/image/qingming.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(2,'曾侯乙编钟','战国','青铜器','湖北省博物馆','青铜',850,'迄今发现数量最多、音律最全的编钟。','/files/image/bianzhong.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(3,'兰亭序','东晋','书法','故宫博物院','纸本',920,'王羲之天下第一行书。','/files/image/lanting.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(4,'司母戊鼎','商代','青铜器','中国国家博物馆','青铜',780,'商代晚期青铜礼器，重832.84千克。','/files/image/simuwu.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(5,'汝窑天青釉碗','宋代','瓷器','故宫博物院','汝瓷',760,'宋代五大名窑之首汝窑代表作品。','/files/image/ruyao.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(6,'金缕玉衣','西汉','玉器','河北省博物院','玉',890,'汉代帝王殓服，金丝编缀玉片而成。','/files/image/jinlv.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(7,'兵马俑','秦代','陶俑','秦始皇兵马俑博物馆','陶',999,'世界第八大奇迹。','/files/image/bingmayong.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(8,'溪山行旅图','北宋','绘画','台北故宫博物院','绢本',650,'范宽山水画经典之作。','/files/image/xishan.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(9,'越王勾践剑','春秋','青铜器','湖北省博物馆','青铜',820,'历经两千余年依然锋利。','/files/image/goujian.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(10,'千里江山图','北宋','绘画','故宫博物院','绢本',880,'王希孟青绿山水画巅峰。','/files/image/qianli.jpg',1,'2026-05-30 11:23:37','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `cultural_relic` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kg_entity`
--

DROP TABLE IF EXISTS `kg_entity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kg_entity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '实体ID',
  `entity_name` varchar(100) NOT NULL COMMENT '实体名称',
  `entity_type` varchar(50) DEFAULT NULL COMMENT '实体类型',
  `description` text COMMENT '实体描述',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识图谱实体表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kg_entity`
--

LOCK TABLES `kg_entity` WRITE;
/*!40000 ALTER TABLE `kg_entity` DISABLE KEYS */;
INSERT INTO `kg_entity` VALUES (1,'张择端','person','北宋画家','2026-05-30 11:23:37'),(2,'王羲之','person','东晋书法家','2026-05-30 11:23:37'),(3,'范宽','person','北宋山水画家','2026-05-30 11:23:37'),(4,'王希孟','person','北宋画家','2026-05-30 11:23:37'),(5,'故宫博物院','institution','中国最大的古代文化艺术博物馆','2026-05-30 11:23:37'),(6,'湖北省博物馆','institution','湖北省规模最大的博物馆','2026-05-30 11:23:37'),(7,'中国国家博物馆','institution','中国最高历史文化艺术殿堂','2026-05-30 11:23:37'),(8,'北宋','period','经济文化最繁荣的时代之一','2026-05-30 11:23:37'),(9,'战国','period','动荡与变革的时代','2026-05-30 11:23:37'),(10,'青铜器','category','中国青铜文化的代表性器物','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `kg_entity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kg_relation`
--

DROP TABLE IF EXISTS `kg_relation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kg_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  `subject_id` bigint NOT NULL COMMENT '主体ID',
  `subject_type` varchar(20) DEFAULT NULL COMMENT '主体类型：relic文物 entity实体',
  `object_id` bigint NOT NULL COMMENT '客体ID',
  `object_type` varchar(20) DEFAULT NULL COMMENT '客体类型：relic文物 entity实体',
  `relation_name` varchar(50) NOT NULL COMMENT '关系名称',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_subject` (`subject_id`,`subject_type`),
  KEY `idx_object` (`object_id`,`object_type`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='知识图谱关系表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kg_relation`
--

LOCK TABLES `kg_relation` WRITE;
/*!40000 ALTER TABLE `kg_relation` DISABLE KEYS */;
INSERT INTO `kg_relation` VALUES (1,1,'relic',1,'entity','作者','2026-05-30 11:23:37'),(2,1,'relic',5,'entity','收藏于','2026-05-30 11:23:37'),(3,1,'relic',8,'entity','所属时期','2026-05-30 11:23:37'),(4,3,'relic',2,'entity','作者','2026-05-30 11:23:37'),(5,3,'relic',5,'entity','收藏于','2026-05-30 11:23:37'),(6,8,'relic',3,'entity','作者','2026-05-30 11:23:37'),(7,10,'relic',4,'entity','作者','2026-05-30 11:23:37'),(8,10,'relic',5,'entity','收藏于','2026-05-30 11:23:37'),(9,10,'relic',8,'entity','所属时期','2026-05-30 11:23:37'),(10,2,'relic',6,'entity','收藏于','2026-05-30 11:23:37'),(11,2,'relic',9,'entity','所属时期','2026-05-30 11:23:37'),(12,4,'relic',7,'entity','收藏于','2026-05-30 11:23:37'),(13,9,'relic',6,'entity','收藏于','2026-05-30 11:23:37'),(14,2,'relic',10,'entity','所属类型','2026-05-30 11:23:37'),(15,4,'relic',10,'entity','所属类型','2026-05-30 11:23:37'),(16,9,'relic',10,'entity','所属类型','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `kg_relation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sensitive_word`
--

DROP TABLE IF EXISTS `sensitive_word`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sensitive_word` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '敏感词ID',
  `word` varchar(100) NOT NULL COMMENT '敏感词内容',
  `category` varchar(50) DEFAULT NULL COMMENT '分类',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词库表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sensitive_word`
--

LOCK TABLES `sensitive_word` WRITE;
/*!40000 ALTER TABLE `sensitive_word` DISABLE KEYS */;
INSERT INTO `sensitive_word` VALUES (1,'敏感词1','政治','2026-05-30 11:23:37'),(2,'敏感词2','暴恐','2026-05-30 11:23:37'),(3,'违禁品','违禁','2026-05-30 11:23:37'),(4,'毒品','违禁','2026-05-30 11:23:37'),(5,'赌博','违禁','2026-05-30 11:23:37'),(6,'色情','色情','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_backup_record`
--

DROP TABLE IF EXISTS `sys_backup_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_backup_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `backup_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '备份时间',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小/byte',
  `file_path` varchar(255) DEFAULT NULL COMMENT '备份文件存储路径',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `status` tinyint DEFAULT '1' COMMENT '状态：1成功 0失败',
  PRIMARY KEY (`id`),
  KEY `idx_backup_time` (`backup_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据库备份记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_backup_record`
--

LOCK TABLES `sys_backup_record` WRITE;
/*!40000 ALTER TABLE `sys_backup_record` DISABLE KEYS */;
INSERT INTO `sys_backup_record` VALUES (1,'2026-05-30 11:24:10',NULL,'F:\\museum-system\\.\\backups\\museum_system_20260530_192410.sql',NULL,0);
/*!40000 ALTER TABLE `sys_backup_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_operation_log`
--

DROP TABLE IF EXISTS `sys_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `username` varchar(50) DEFAULT NULL COMMENT '操作人用户名',
  `log_type` varchar(20) NOT NULL DEFAULT 'operation' COMMENT '日志类型：operation操作 security安全 system系统',
  `operation_type` varchar(50) DEFAULT NULL COMMENT '操作类型',
  `target_object` varchar(100) DEFAULT NULL COMMENT '操作对象',
  `details` text COMMENT '详细信息（JSON格式）',
  `request_method` varchar(10) DEFAULT NULL COMMENT '请求方式',
  `request_url` varchar(200) DEFAULT NULL COMMENT '请求接口路径',
  `ip_address` varchar(50) DEFAULT NULL COMMENT '操作IP地址',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_log_type` (`log_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_operation_log`
--

LOCK TABLES `sys_operation_log` WRITE;
/*!40000 ALTER TABLE `sys_operation_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_permission`
--

DROP TABLE IF EXISTS `sys_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `perm_code` varchar(100) NOT NULL COMMENT '权限标识',
  `perm_name` varchar(50) NOT NULL COMMENT '权限名称',
  PRIMARY KEY (`id`),
  UNIQUE KEY `perm_code` (`perm_code`),
  KEY `idx_perm_code` (`perm_code`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_permission`
--

LOCK TABLES `sys_permission` WRITE;
/*!40000 ALTER TABLE `sys_permission` DISABLE KEYS */;
INSERT INTO `sys_permission` VALUES (1,'user:list','查询用户列表'),(2,'user:query','查询用户详情'),(3,'user:create','创建管理员'),(4,'user:toggle-status','启用/禁用用户'),(5,'user:punish','处罚用户'),(6,'role:list','查看角色列表'),(7,'role:create','创建角色'),(8,'role:delete','删除角色'),(9,'role:update-perms','修改角色权限'),(10,'perm:list','查看权限列表'),(11,'perm:current','查看当前用户权限'),(12,'relic:list','查看文物列表'),(13,'relic:query','查看文物详情'),(14,'relic:create','新增文物'),(15,'relic:update','修改文物'),(16,'relic:delete','删除文物'),(17,'relic:import','批量导入文物'),(18,'relic:export','批量导出文物'),(19,'review:list','查看审核列表'),(20,'review:approve','通过审核'),(21,'review:reject','拒绝审核'),(22,'review:stats','审核统计'),(23,'sensitive-word:list','查看敏感词列表'),(24,'sensitive-word:add','批量添加敏感词'),(25,'sensitive-word:delete','批量删除敏感词'),(26,'sensitive-word:import','文件导入敏感词'),(27,'punishment:type-list','查看处罚类型'),(28,'punishment:type-create','创建处罚类型'),(29,'punishment:type-delete','删除处罚类型'),(30,'punishment:list','查看处罚记录'),(31,'punishment:create','执行处罚'),(32,'punishment:revoke','撤销处罚'),(33,'kg:entity-create','添加实体'),(34,'kg:entity-update','修改实体'),(35,'kg:entity-delete','删除实体'),(36,'kg:entity-query','查询实体'),(37,'kg:relation-create','添加关系'),(38,'kg:relation-update','修改关系'),(39,'kg:relation-delete','删除关系'),(40,'kg:relation-query','查询关系'),(41,'comment:list','查看评论列表'),(42,'comment:create','发表评论'),(43,'comment:like','点赞评论'),(44,'collection:list','查看收藏夹'),(45,'collection:update','修改收藏夹'),(46,'collection:add-relic','收藏文物'),(47,'collection:relics','查看收藏夹文物'),(48,'file:upload','上传文件'),(49,'dashboard:view','查看数据看板'),(50,'like:relic','点赞文物'),(51,'log:list','查看日志记录'),(52,'log:export','导出日志'),(53,'backup:manage','数据库备份管理');
/*!40000 ALTER TABLE `sys_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_punishment_type`
--

DROP TABLE IF EXISTS `sys_punishment_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_punishment_type` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '处罚类型ID',
  `type_code` varchar(50) NOT NULL COMMENT '处罚类型唯一标识',
  `type_name` varchar(50) NOT NULL COMMENT '处罚名称',
  `description` varchar(200) DEFAULT NULL COMMENT '处罚说明',
  `status` tinyint DEFAULT '1' COMMENT '状态：1启用 0禁用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `type_code` (`type_code`),
  KEY `idx_type_code` (`type_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='处罚类型字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_punishment_type`
--

LOCK TABLES `sys_punishment_type` WRITE;
/*!40000 ALTER TABLE `sys_punishment_type` DISABLE KEYS */;
INSERT INTO `sys_punishment_type` VALUES (1,'comment','禁止评论','禁止用户在文物下发表评论',1),(2,'upload','禁止上传','禁止用户上传图片、音视频等文件',1),(3,'account','封禁账号','永久或暂时封禁用户账号',1);
/*!40000 ALTER TABLE `sys_punishment_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `description` varchar(200) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint DEFAULT '1' COMMENT '状态：1启用 0禁用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_code` (`role_code`),
  KEY `idx_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'super_admin','超级管理员','拥有系统全部权限',1),(2,'data_admin','数据管理员','管理文物数据和知识图谱',1),(3,'content_admin','内容管理员','管理用户、内容审核、处罚',1),(4,'user','普通用户','浏览评论收藏',1);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_permission`
--

DROP TABLE IF EXISTS `sys_role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_permission` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`role_id`,`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_permission`
--

LOCK TABLES `sys_role_permission` WRITE;
/*!40000 ALTER TABLE `sys_role_permission` DISABLE KEYS */;
INSERT INTO `sys_role_permission` VALUES (1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),(1,22),(1,23),(1,24),(1,25),(1,26),(1,27),(1,28),(1,29),(1,30),(1,31),(1,32),(1,33),(1,34),(1,35),(1,36),(1,37),(1,38),(1,39),(1,40),(1,41),(1,42),(1,43),(1,44),(1,45),(1,46),(1,47),(1,48),(1,49),(1,50),(1,51),(1,52),(1,53),(2,11),(2,12),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18),(2,33),(2,34),(2,35),(2,36),(2,37),(2,38),(2,39),(2,40),(2,48),(2,49),(3,1),(3,2),(3,4),(3,5),(3,11),(3,19),(3,20),(3,21),(3,22),(3,23),(3,24),(3,25),(3,26),(3,27),(3,28),(3,29),(3,30),(3,31),(3,32),(3,41),(3,49),(4,2),(4,11),(4,12),(4,13),(4,18),(4,36),(4,40),(4,41),(4,42),(4,43),(4,44),(4,45),(4,46),(4,47),(4,48),(4,50);
/*!40000 ALTER TABLE `sys_role_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像url',
  `register_source` varchar(50) DEFAULT 'system' COMMENT '注册来源',
  `status` tinyint DEFAULT '1' COMMENT '状态：1启用 0禁用',
  `role_id` bigint NOT NULL COMMENT '关联的角色ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_username` (`username`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','e10adc3949ba59abbe56e057f20f883e','超级管理员',NULL,'system',1,1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(2,'data_admin','e10adc3949ba59abbe56e057f20f883e','数据管理员',NULL,'system',1,2,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(3,'content_admin','e10adc3949ba59abbe56e057f20f883e','内容管理员',NULL,'system',1,3,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(4,'zhangsan','e10adc3949ba59abbe56e057f20f883e','张三',NULL,'web',1,4,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(5,'lisi','e10adc3949ba59abbe56e057f20f883e','李四',NULL,'harmony',1,4,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(6,'wangwu','e10adc3949ba59abbe56e057f20f883e','王五',NULL,'web',1,4,'2026-05-30 11:23:37','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_punishment`
--

DROP TABLE IF EXISTS `sys_user_punishment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_punishment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '处罚记录ID',
  `user_id` bigint NOT NULL COMMENT '被处罚的用户ID',
  `punishment_type_id` int NOT NULL COMMENT '关联的处罚类型ID',
  `reason` varchar(255) NOT NULL COMMENT '处罚原因',
  `operator_id` bigint DEFAULT NULL COMMENT '执行处罚的管理员ID',
  `start_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '处罚开始时间',
  `end_time` timestamp NULL DEFAULT NULL COMMENT '处罚结束时间',
  `status` tinyint DEFAULT '1' COMMENT '状态：1生效中 0已解除/已过期',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status_end` (`status`,`end_time`),
  KEY `punishment_type_id` (`punishment_type_id`),
  CONSTRAINT `sys_user_punishment_ibfk_1` FOREIGN KEY (`punishment_type_id`) REFERENCES `sys_punishment_type` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户处罚记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_punishment`
--

LOCK TABLES `sys_user_punishment` WRITE;
/*!40000 ALTER TABLE `sys_user_punishment` DISABLE KEYS */;
INSERT INTO `sys_user_punishment` VALUES (1,6,1,'发布不当评论',3,'2026-05-20 11:23:37','2026-05-27 11:23:37',0,'2026-05-30 11:23:37');
/*!40000 ALTER TABLE `sys_user_punishment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_collection_folder`
--

DROP TABLE IF EXISTS `user_collection_folder`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_collection_folder` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏夹ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `folder_name` varchar(50) NOT NULL COMMENT '收藏夹名称',
  `description` varchar(200) DEFAULT NULL COMMENT '简介',
  `is_public` tinyint DEFAULT '0' COMMENT '是否公开：1是 0否',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户收藏夹表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_collection_folder`
--

LOCK TABLES `user_collection_folder` WRITE;
/*!40000 ALTER TABLE `user_collection_folder` DISABLE KEYS */;
INSERT INTO `user_collection_folder` VALUES (1,4,'我的最爱','最喜欢的文物',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(2,4,'青铜器专题','精美的青铜器',0,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(3,5,'书画收藏','书法和绘画',1,'2026-05-30 11:23:37','2026-05-30 11:23:37'),(4,6,'综合收藏','各类精品文物',1,'2026-05-30 11:23:37','2026-05-30 11:23:37');
/*!40000 ALTER TABLE `user_collection_folder` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_comment`
--

DROP TABLE IF EXISTS `user_comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `relic_id` bigint NOT NULL COMMENT '关联文物ID',
  `content` text NOT NULL COMMENT '评论内容',
  `like_count` int DEFAULT '0' COMMENT '获赞数',
  `status` tinyint DEFAULT '1' COMMENT '状态：1正常 0被隐藏/删除',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_relic_id` (`relic_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户评论主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_comment`
--

LOCK TABLES `user_comment` WRITE;
/*!40000 ALTER TABLE `user_comment` DISABLE KEYS */;
INSERT INTO `user_comment` VALUES (1,4,1,'清明上河图真是细节满满',15,1,'2026-05-30 11:23:37'),(2,5,1,'中国文化博大精深',8,1,'2026-05-30 11:23:37'),(3,6,2,'曾侯乙编钟的音色太震撼了',12,1,'2026-05-30 11:23:37'),(4,4,3,'兰亭序的书法太美了',10,1,'2026-05-30 11:23:37'),(5,5,7,'兵马俑的规模太壮观了',20,1,'2026-05-30 11:23:37'),(6,6,9,'越王勾践剑历经千年锋利',6,1,'2026-05-30 11:23:37'),(7,4,10,'千里江山图颜色太惊艳了',9,1,'2026-05-30 11:23:37'),(8,5,4,'司母戊鼎真的大',7,1,'2026-05-30 11:23:37');
/*!40000 ALTER TABLE `user_comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_comment_image`
--

DROP TABLE IF EXISTS `user_comment_image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_comment_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `comment_id` bigint NOT NULL COMMENT '关联的评论ID',
  `image_url` varchar(255) NOT NULL COMMENT '图片存储路径或URL',
  `sort_order` int DEFAULT '0' COMMENT '图片排序',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_comment_id` (`comment_id`),
  CONSTRAINT `user_comment_image_ibfk_1` FOREIGN KEY (`comment_id`) REFERENCES `user_comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论图片关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_comment_image`
--

LOCK TABLES `user_comment_image` WRITE;
/*!40000 ALTER TABLE `user_comment_image` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_comment_image` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_like`
--

DROP TABLE IF EXISTS `user_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_like` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `target_type` varchar(20) NOT NULL COMMENT '点赞目标类型：relic文物 comment评论',
  `target_id` bigint NOT NULL COMMENT '点赞目标ID',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`,`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户点赞表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_like`
--

LOCK TABLES `user_like` WRITE;
/*!40000 ALTER TABLE `user_like` DISABLE KEYS */;
INSERT INTO `user_like` VALUES (4,'comment',1,'2026-05-30 11:23:37'),(4,'relic',1,'2026-05-30 11:23:37'),(4,'relic',3,'2026-05-30 11:23:37'),(4,'relic',7,'2026-05-30 11:23:37'),(5,'comment',1,'2026-05-30 11:23:37'),(5,'relic',2,'2026-05-30 11:23:37'),(5,'relic',7,'2026-05-30 11:23:37'),(5,'relic',10,'2026-05-30 11:23:37'),(6,'comment',3,'2026-05-30 11:23:37'),(6,'relic',1,'2026-05-30 11:23:37'),(6,'relic',9,'2026-05-30 11:23:37');
/*!40000 ALTER TABLE `user_like` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-30 11:24:10
