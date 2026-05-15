-- 1. 插入角色数据
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`, `status`)
VALUES ('super_admin', '超级管理员', '拥有系统所有权限，可进行任何操作', 1),
       ('data_admin', '数据管理员', '负责系统数据的维护、备份与安全管理', 1),
       ('content_admin', '内容管理员', '负责用户提交内容的审核与管理', 1),
       ('user', '普通用户', '系统的基础注册用户，拥有基本访问权限', 1);

-- 2. 插入基础权限数据 (为了配合角色关联，否则外键会报错)
INSERT INTO `sys_permission` (`perm_code`, `perm_name`)
VALUES ('system:*', '系统所有权限'),
       ('data:manage', '数据管理权限'),
       ('content:audit', '内容审核权限'),
       ('user:view', '基础访问权限');

-- 3. 插入角色与权限的关联数据
-- 超级管理员 (假设角色ID为1) 拥有所有权限 (权限ID为1)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES (1, 1);
-- 数据管理员 (假设角色ID为2) 拥有数据管理权限 (权限ID为2)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES (2, 2);
-- 内容管理员 (假设角色ID为3) 拥有内容审核权限 (权限ID为3)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES (3, 3);
-- 普通用户 (假设角色ID为4) 拥有基础访问权限 (权限ID为4)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
VALUES (4, 4);

-- 4. 插入四个对应的用户数据
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role_id`, `register_source`)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员', 1, 'system'),
       ('data_mgr', 'e10adc3949ba59abbe56e057f20f883e', '数据管理员', 2, 'system'),
       ('content_mgr', 'e10adc3949ba59abbe56e057f20f883e', '内容审核员', 3, 'system'),
       ('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 4, 'web');