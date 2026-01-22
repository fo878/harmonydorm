# 和谐宿舍管理系统 - API 接口设计

## 基础信息

- 基础路径: `/api/v1`
- 认证方式: JWT Token
- 数据格式: JSON

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 接口列表

### 1. 认证模块

#### 1.1 用户登录
- **路径**: `POST /auth/login`
- **请求体**:
```json
{
  "studentId": "2024001",
  "password": "123456"
}
```
- **响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "studentId": "2024001",
      "name": "张三",
      "role": "ADMIN"
    }
  }
}
```

### 2. 扣分规则管理

#### 2.1 获取所有扣分规则
- **路径**: `GET /rules`
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "ruleId": 1,
      "category": "内务卫生",
      "itemName": "被子叠放不合格",
      "points": 1,
      "isActive": true
    }
  ]
}
```

#### 2.2 创建扣分规则（仅管理员）
- **路径**: `POST /rules`
- **请求体**:
```json
{
  "category": "内务卫生",
  "itemName": "新扣分项",
  "points": 2,
  "description": "描述"
}
```

#### 2.3 更新扣分规则（仅管理员）
- **路径**: `PUT /rules/{ruleId}`
- **请求体**:
```json
{
  "itemName": "更新后的名称",
  "points": 3
}
```

#### 2.4 删除扣分规则（仅管理员）
- **路径**: `DELETE /rules/{ruleId}`

### 3. 扣分记录管理

#### 3.1 创建扣分记录
- **路径**: `POST /deductions`
- **请求体**:
```json
{
  "studentId": "2024001",
  "ruleId": 5,
  "deductionDate": "2024-01-15",
  "points": 2,
  "remarks": "床上有杂物"
}
```

#### 3.2 获取学生扣分记录
- **路径**: `GET /deductions/student/{studentId}`
- **查询参数**: `page`, `size`, `startDate`, `endDate`
- **响应**:
```json
{
  "code": 200,
  "data": {
    "total": 10,
    "records": [
      {
        "recordId": 1,
        "studentId": "2024001",
        "ruleName": "被子叠放不合格",
        "points": 1,
        "deductionDate": "2024-01-15",
        "remarks": "床上有杂物"
      }
    ]
  }
}
```

#### 3.3 获取今日扣分统计
- **路径**: `GET /deductions/today`
- **响应**:
```json
{
  "code": 200,
  "data": {
    "totalCount": 25,
    "totalPoints": 45,
    "topItems": [
      { "itemName": "被子叠放不合格", "count": 8 }
    ]
  }
}
```

### 4. 统计分析

#### 4.1 获取学生个人统计
- **路径**: `GET /statistics/student/{studentId}`
- **响应**:
```json
{
  "code": 200,
  "data": {
    "studentId": "2024001",
    "name": "张三",
    "totalDeductions": 5,
    "totalPoints": 8,
    "classRank": 15,
    "dormRank": 3
  }
}
```

#### 4.2 获取班级统计
- **路径**: `GET /statistics/class`
- **查询参数**: `class`, `orderBy` (totalPoints/avgPoints)
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "class": "高一1班",
      "studentCount": 40,
      "totalPoints": 120,
      "avgPoints": 3.0,
      "rank": 1
    }
  ]
}
```

#### 4.3 获取宿舍统计
- **路径**: `GET /statistics/dorm`
- **查询参数**: `floor`, `orderBy`
- **响应**:
```json
{
  "code": 200,
  "data": [
    {
      "dormNumber": "301",
      "floor": 3,
      "totalPoints": 15,
      "rank": 1
    }
  ]
}
```

### 5. 学生管理

#### 5.1 获取学生列表
- **路径**: `GET /students`
- **查询参数**: `class`, `dormId`, `keyword`, `page`, `size`

#### 5.2 获取学生详情
- **路径**: `GET /students/{studentId}`

#### 5.3 创建学生（仅管理员）
- **路径**: `POST /students`
- **请求体**:
```json
{
  "studentId": "2024001",
  "name": "张三",
  "class": "高一1班",
  "dormId": 1,
  "phone": "13800138000"
}
```

#### 5.4 更新学生（仅管理员）
- **路径**: `PUT /students/{studentId}`

### 6. 宿舍管理

#### 6.1 获取宿舍列表
- **路径**: `GET /dormitories`
- **查询参数**: `floor`, `building`

#### 6.2 创建宿舍（仅管理员）
- **路径**: `POST /dormitories`
- **请求体**:
```json
{
  "dormNumber": "101",
  "floor": 1,
  "capacity": 4,
  "building": "A栋"
}
```

### 7. 数据导出

#### 7.1 导出班级统计数据
- **路径**: `GET /export/class-stats`
- **响应类型**: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`

#### 7.2 导出学生扣分记录
- **路径**: `GET /export/student-deductions/{studentId}`
- **响应类型**: Excel 文件

## 权限说明

| 角色 | 权限范围 |
|------|---------|
| STUDENT | 查看个人扣分记录、个人统计 |
| TEACHER | 查看班级统计、班级学生扣分记录 |
| ADMIN | 所有权限，包括规则管理、学生管理、宿舍管理、录入扣分 |
