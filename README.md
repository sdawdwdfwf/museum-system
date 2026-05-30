# 快速启动指南

## 前置条件

确保以下服务已安装并运行：
- Java 21
- MySQL 8.0+
- Redis 6.0+
- Neo4j 4.0+
- Maven 3.6+

## 快速启动步骤

### 1. 数据库初始化

```bash
# 连接MySQL
mysql -u root -p

# 执行SQL脚本
source db.sql
source test_data.sql
```

### 2. 配置应用

编辑 `src/main/resources/application.yaml`，修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/museum_system?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: "你的MySQL密码"
  
  data:
    redis:
      host: localhost
      port: 6379
      password: "你的Redis密码"
  
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: "你的Neo4j密码"
```

### 3. 编译项目

```bash
mvn clean compile
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

或者在IDE中运行 `MuseumSystemApplication.java`

### 5. 测试API

#### 5.1 登录获取Token

```bash
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"username": "data_mgr", "password": "123456"}'
```

响应示例：
```json
{
  "code": 200,
  "message": "success",
  "data": "your-token-here"
}
```

#### 5.2 使用Token调用API

将返回的token保存，后续请求需要在Header中添加：
```
token: your-token-here
```

#### 5.3 测试API

## 常见问题

### 1. 端口被占用

如果8080端口被占用，可以在 `application.yaml` 中修改：
```yaml
server:
  port: 8081
```

### 2. 数据库连接失败

检查MySQL服务是否启动，用户名密码是否正确。

### 3. Redis连接失败

检查Redis服务是否启动，密码是否正确。

### 4. 权限错误

确保使用 `data_mgr` 账号登录，该账号具有 `data_admin` 角色。

### 5. Token过期

Token默认有效期为30天，如果过期需要重新登录获取新token。

## API列表速查

| 功能 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增文物 | POST | /relics | 创建新文物 |
| 修改文物 | PUT | /relics/{id} | 更新文物信息 |
| 删除文物 | DELETE | /relics/{id} | 删除文物 |
| 查询文物 | GET | /relics | 分页查询文物列表 |
| 批量导入 | POST | /relics/import | 导入CSV/JSON文件 |
| 批量导出 | GET | /relics/export | 导出为CSV文件 |
| 添加实体 | POST | /kg/entities | 创建知识图谱实体 |
| 修改实体 | PUT | /kg/entities/{id} | 更新实体信息 |
| 删除实体 | DELETE | /kg/entities/{id} | 删除实体 |
| 添加关系 | POST | /kg/relations | 创建知识图谱关系 |
| 修改关系 | PUT | /kg/relations/{id} | 更新关系信息 |
| 删除关系 | DELETE | /kg/relations/{id} | 删除关系 |

## 测试账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| data_mgr | 123456 | data_admin | 数据管理员 |
| admin | 123456 | super_admin | 超级管理员 |
| content_mgr | 123456 | content_admin | 内容管理员 |
| zhangsan | 123456 | user | 普通用户 |


## 技术支持

如有问题，请查看：
- Spring Boot官方文档：https://spring.io/projects/spring-boot
- Sa-Token官方文档：https://sa-token.cc
- MyBatis-Flex官方文档：https://mybatis-flex.com