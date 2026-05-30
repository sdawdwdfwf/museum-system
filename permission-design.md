# 权限码设计

## 角色定义

| 角色ID | 角色编码 | 角色名称 | 说明 |
|--------|----------|----------|------|
| 1 | super_admin | 超级管理员 | 拥有系统全部权限 |
| 2 | data_admin | 数据管理员 | 管理文物数据、知识图谱 |
| 3 | content_admin | 内容管理员 | 管理用户、内容审核、处罚 |
| 4 | user | 普通用户 | 基础功能：浏览、评论、收藏、点赞 |

## 权限码

### 用户管理 (user)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| user:list | 查询用户列表 | Y | | Y | |
| user:query | 查询用户详情 | Y | | Y | Y |
| user:create | 创建管理员 | Y | | | |
| user:toggle-status | 启用/禁用用户 | Y | | Y | |
| user:punish | 处罚用户 | Y | | Y | |

### 角色管理 (role)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| role:list | 查看角色列表 | Y | | | |
| role:create | 创建角色 | Y | | | |
| role:delete | 删除角色 | Y | | | |
| role:update-perms | 修改角色权限 | Y | | | |

### 权限管理 (perm)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| perm:list | 查看权限列表 | Y | | | |
| perm:current | 查看当前用户权限 | Y | Y | Y | Y |

### 文物管理 (relic)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| relic:list | 查看文物列表 | Y | Y | | Y |
| relic:query | 查看文物详情 | Y | Y | | Y |
| relic:create | 新增文物 | Y | Y | | |
| relic:update | 修改文物 | Y | Y | | |
| relic:delete | 删除文物 | Y | Y | | |
| relic:import | 批量导入文物 | Y | Y | | |
| relic:export | 批量导出文物 | Y | Y | | Y |

### 内容审核 (review)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| review:list | 查看审核列表 | Y | | Y | |
| review:approve | 通过审核 | Y | | Y | |
| review:reject | 拒绝审核 | Y | | Y | |
| review:stats | 审核统计 | Y | | Y | |

### 敏感词管理 (sensitive-word)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| sensitive-word:list | 查看敏感词列表 | Y | | Y | |
| sensitive-word:add | 批量添加敏感词 | Y | | Y | |
| sensitive-word:delete | 批量删除敏感词 | Y | | Y | |
| sensitive-word:import | 文件导入敏感词 | Y | | Y | |

### 处罚管理 (punishment)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| punishment:type-list | 查看处罚类型 | Y | | Y | |
| punishment:type-create | 创建处罚类型 | Y | | Y | |
| punishment:type-delete | 删除处罚类型 | Y | | Y | |
| punishment:list | 查看处罚记录 | Y | | Y | |
| punishment:create | 执行处罚 | Y | | Y | |
| punishment:revoke | 撤销处罚 | Y | | Y | |

### 知识图谱 (kg)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| kg:entity-create | 添加实体 | Y | Y | | |
| kg:entity-update | 修改实体 | Y | Y | | |
| kg:entity-delete | 删除实体 | Y | Y | | |
| kg:entity-query | 查询实体 | Y | Y | | Y |
| kg:relation-create | 添加关系 | Y | Y | | |
| kg:relation-update | 修改关系 | Y | Y | | |
| kg:relation-delete | 删除关系 | Y | Y | | |
| kg:relation-query | 查询关系 | Y | Y | | Y |

### 评论管理 (comment)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| comment:list | 查看评论列表 | Y | | Y | Y |
| comment:create | 发表评论 | Y | | | Y |
| comment:like | 点赞评论 | Y | | | Y |

### 收藏管理 (collection)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| collection:list | 查看收藏夹 | Y | | | Y |
| collection:update | 修改收藏夹 | Y | | | Y |
| collection:add-relic | 收藏文物 | Y | | | Y |
| collection:relics | 查看收藏夹文物 | Y | | | Y |

### 文件管理 (file)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| file:upload | 上传文件 | Y | Y | | Y |

### 看板管理 (dashboard)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| dashboard:view | 查看数据看板 | Y | Y | Y | |

### 点赞管理 (like)

| 权限码 | 权限名称 | super_admin | data_admin | content_admin | user |
|--------|----------|:----------:|:----------:|:------------:|:----:|
| like:relic | 点赞文物 | Y | | | Y |

## 初始化SQL

```sql
-- 插入角色
INSERT INTO sys_role (id, role_code, role_name, description) VALUES
(1, 'super_admin', '超级管理员', '拥有系统全部权限'),
(2, 'data_admin', '数据管理员', '管理文物数据和知识图谱'),
(3, 'content_admin', '内容管理员', '管理用户、内容审核、处罚'),
(4, 'user', '普通用户', '浏览评论收藏');

-- 插入权限
INSERT INTO sys_permission (perm_code, perm_name) VALUES
('user:list', '查询用户列表'),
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

-- super_admin (role_id=1) 拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- data_admin (role_id=2)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE perm_code IN (
    'perm:current', 'relic:list', 'relic:query', 'relic:create', 'relic:update',
    'relic:delete', 'relic:import', 'relic:export', 'file:upload', 'dashboard:view',
    'kg:entity-create', 'kg:entity-update', 'kg:entity-delete', 'kg:entity-query',
    'kg:relation-create', 'kg:relation-update', 'kg:relation-delete', 'kg:relation-query'
);

-- content_admin (role_id=3)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE perm_code IN (
    'perm:current', 'user:list', 'user:query', 'user:toggle-status', 'user:punish',
    'review:list', 'review:approve', 'review:reject', 'review:stats',
    'sensitive-word:list', 'sensitive-word:add', 'sensitive-word:delete', 'sensitive-word:import',
    'punishment:type-list', 'punishment:type-create', 'punishment:type-delete',
    'punishment:list', 'punishment:create', 'punishment:revoke',
    'comment:list', 'dashboard:view'
);

-- user (role_id=4)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE perm_code IN (
    'perm:current', 'user:query', 'relic:list', 'relic:query', 'relic:export',
    'kg:entity-query', 'kg:relation-query',
    'comment:list', 'comment:create', 'comment:like',
    'collection:list', 'collection:update', 'collection:add-relic', 'collection:relics',
    'file:upload', 'like:relic'
);
```
