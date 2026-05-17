# 数据管理员API文档

## 概述
本文档描述了数据管理员可以使用的API接口，包括文物数据管理和知识图谱管理功能。

## 认证要求
所有API都需要使用`data_admin`角色进行访问。

## 文物管理API

### 1. 新增文物
- **URL**: `POST /relics`
- **权限**: `@SaCheckRole("data_admin")`
- **请求体**:
```json
{
  "name": "文物名称",
  "dynasty": "朝代",
  "type": "类型",
  "museum": "博物馆",
  "material": "材质",
  "heatScore": 0,
  "description": "描述",
  "coverImage": "封面图片URL",
  "status": 1
}
```

### 2. 修改文物数据
- **URL**: `PUT /relics/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 文物ID
- **请求体**: 同新增文物

### 3. 删除文物数据
- **URL**: `DELETE /relics/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 文物ID

### 4. 查询文物数据列表
- **URL**: `GET /relics`
- **权限**: `@SaCheckRole("data_admin")`
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 每页大小（默认10）
  - `name`: 文物名称（模糊搜索）
  - `dynasty`: 朝代
  - `type`: 类型
  - `museum`: 博物馆
  - `status`: 状态

### 5. 批量导入（CSV/JSON格式）
- **URL**: `POST /relics/import`
- **权限**: `@SaCheckRole("data_admin")`
- **请求体**: multipart/form-data
  - `file`: CSV或JSON文件

### 6. 批量导出
- **URL**: `GET /relics/export`
- **权限**: `@SaCheckRole("data_admin")`
- **查询参数**:
  - `ids`: 要导出的文物ID列表（可选，不传则导出全部）

## 知识图谱实体管理API

### 7. 添加实体
- **URL**: `POST /kg/entities`
- **权限**: `@SaCheckRole("data_admin")`
- **请求体**:
```json
{
  "entityName": "实体名称",
  "entityType": "实体类型",
  "description": "实体描述"
}
```

### 8. 修改实体
- **URL**: `PUT /kg/entities/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 实体ID
- **请求体**: 同添加实体

### 9. 删除实体
- **URL**: `DELETE /kg/entities/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 实体ID

## 知识图谱关系管理API

### 10. 添加关系
- **URL**: `POST /kg/relations`
- **权限**: `@SaCheckRole("data_admin")`
- **请求体**:
```json
{
  "subjectId": 1,
  "subjectType": "relic",
  "objectId": 2,
  "objectType": "entity",
  "relationName": "关系名称"
}
```

### 11. 修改关系
- **URL**: `PUT /kg/relations/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 关系ID
- **请求体**: 同添加关系

### 12. 删除关系
- **URL**: `DELETE /kg/relations/{id}`
- **权限**: `@SaCheckRole("data_admin")`
- **路径参数**: `id` - 关系ID

## 响应格式
所有API都返回统一的响应格式：
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 错误处理
当发生错误时，会返回相应的错误信息：
```json
{
  "code": 500,
  "message": "错误信息",
  "data": null
}
```