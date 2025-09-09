# 打牌积分系统 API 文档

## 系统概述

这是一个基于Spring Boot开发的打牌积分系统，支持多个房间并发运行，每个房间最多支持10人。系统提供用户注册登录、房间管理、积分转账等功能。

### 主要功能

1. **用户管理**：用户注册、登录、信息管理
2. **房间管理**：创建房间、加入房间、获取房间信息、离开房间
3. **积分系统**：房间内积分转账、交易记录查询

### 技术架构

- **后端**：Spring Boot 3.2.3 + MyBatis Plus + Redis
- **数据库**：MySQL 8.0+
- **缓存**：Redis（房间信息存储，24小时过期）
- **文档**：Knife4j (Swagger)

## API 接口文档

### 1. 用户管理接口

#### 1.1 用户注册
```
POST /api/user/register
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "displayName": "测试用户"
}
```

#### 1.2 用户登录
```
POST /api/user/login
Content-Type: application/json

{
    "username": "testuser",
    "password": "123456"
}
```

#### 1.3 获取当前用户信息
```
GET /api/user/current
```

#### 1.4 用户登出
```
GET /api/user/logout
```

### 2. 房间管理接口

#### 2.1 创建房间
```
POST /api/room/create
Content-Type: application/json

{
    "roomName": "友谊赛",
    "maxPlayers": 10
}

响应示例：
{
    "code": 0,
    "data": {
        "id": 1,
        "roomCode": "1234",
        "roomName": "友谊赛",
        "creatorId": 1,
        "creatorName": "测试用户",
        "status": 1,
        "maxPlayers": 10,
        "currentPlayers": 1,
        "players": [
            {
                "userId": 1,
                "username": "testuser",
                "displayName": "测试用户",
                "avatar": null,
                "currentScore": 0.00,
                "isCreator": true
            }
        ],
        "createTime": "2025-01-15T10:00:00"
    }
}
```

#### 2.2 加入房间
```
POST /api/room/join
Content-Type: application/json

{
    "roomCode": "1234"
}
```

#### 2.3 获取房间信息
```
GET /api/room/info/{roomCode}

例如：GET /api/room/info/1234
```

#### 2.4 离开房间
```
POST /api/room/leave/{roomCode}

例如：POST /api/room/leave/1234
```

### 3. 积分管理接口

#### 3.1 积分转账
```
POST /api/score/transfer
Content-Type: application/json

{
    "roomCode": "1234",
    "toUserId": 2,
    "amount": 5.50,
    "remark": "赢牌奖励"
}

响应示例：
{
    "code": 0,
    "data": {
        "id": 1,
        "roomCode": "1234",
        "fromUserId": 1,
        "fromUserName": "用户A",
        "toUserId": 2,
        "toUserName": "用户B",
        "amount": 5.50,
        "transactionTime": "2025-01-15T10:30:00",
        "formattedTime": "01-15 10:30",
        "logDescription": "时间：01-15 10:30 用户用户A给用户用户B支出5.5积分",
        "remark": "赢牌奖励"
    }
}
```

#### 3.2 获取房间交易记录
```
GET /api/score/transactions/{roomCode}

例如：GET /api/score/transactions/1234

响应示例：
{
    "code": 0,
    "data": [
        {
            "id": 1,
            "roomCode": "1234",
            "fromUserId": 1,
            "fromUserName": "用户A",
            "toUserId": 2,
            "toUserName": "用户B",
            "amount": 5.50,
            "transactionTime": "2025-01-15T10:30:00",
            "formattedTime": "01-15 10:30",
            "logDescription": "时间：01-15 10:30 用户用户A给用户用户B支出5.5积分",
            "remark": "赢牌奖励"
        }
    ]
}
```

## 数据库设计

### 1. 用户表 (users)
- 已存在，包含用户基本信息

### 2. 房间表 (rooms)
```sql
CREATE TABLE rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '房间ID',
    room_code VARCHAR(4) NOT NULL UNIQUE COMMENT '4位数字房间号',
    room_name VARCHAR(100) COMMENT '房间名称',
    creator_id BIGINT NOT NULL COMMENT '房间创建者ID',
    status INT DEFAULT 1 NOT NULL COMMENT '房间状态: 1=活跃, 0=已关闭',
    max_players INT DEFAULT 10 NOT NULL COMMENT '最大玩家数量',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
);
```

### 3. 积分交易记录表 (score_transactions)
```sql
CREATE TABLE score_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '交易ID',
    room_code VARCHAR(4) NOT NULL COMMENT '房间号',
    from_user_id BIGINT NOT NULL COMMENT '支出用户ID',
    to_user_id BIGINT NOT NULL COMMENT '接收用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '积分数量',
    transaction_time DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '交易时间',
    remark VARCHAR(255) COMMENT '备注'
);
```

## Redis数据结构

### 1. 房间玩家列表
- Key: `room:players:{roomCode}`
- Type: Set
- Value: 用户ID集合
- TTL: 24小时

### 2. 房间积分记录
- Key: `room:scores:{roomCode}`
- Type: Hash
- Value: userId -> score (字符串格式的数字)
- TTL: 24小时

## 部署说明

### 1. 环境要求
- Java 21+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 2. 配置修改
修改 `application-local.yml` 中的数据库和Redis连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/my_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=utf8
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
```

### 3. 启动步骤
1. 创建数据库并执行 `sql/init.sql` 脚本
2. 启动Redis服务
3. 运行Spring Boot应用：`mvn spring-boot:run`
4. 访问API文档：http://localhost:8080/api/doc.html

## 使用流程

### 1. 用户注册登录
1. 用户通过 `/api/user/register` 注册账号
2. 用户通过 `/api/user/login` 登录获取会话

### 2. 创建或加入房间
1. 用户通过 `/api/room/create` 创建房间，系统自动生成4位数字房间号
2. 其他用户通过 `/api/room/join` 输入房间号加入房间

### 3. 房间内积分管理
1. 用户通过 `/api/room/info/{roomCode}` 获取房间内所有玩家信息
2. 用户通过 `/api/score/transfer` 给房间内其他玩家转账积分
3. 用户通过 `/api/score/transactions/{roomCode}` 查看房间的积分交易记录

### 4. 离开房间
1. 用户通过 `/api/room/leave/{roomCode}` 离开房间

## 注意事项

1. **房间有效期**：房间信息在Redis中存储24小时后自动过期
2. **积分精度**：积分支持小数，精度为2位小数
3. **房间容量**：每个房间最多支持10个玩家
4. **权限控制**：只有房间内的玩家才能进行积分转账和查看交易记录
5. **数据一致性**：积分转账使用数据库事务保证数据一致性

## 错误码说明

- `0`: 成功
- `40000`: 请求参数错误
- `40001`: 请求数据为空
- `40101`: 未登录
- `40301`: 无权限
- `40400`: 请求数据不存在
- `50000`: 系统内部异常
