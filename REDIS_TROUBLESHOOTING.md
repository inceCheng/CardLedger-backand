# Redis 连接问题排查

## 问题描述
应用启动后，Redis连接出现以下错误：
- `Cannot get Jedis connection`
- `Connection reset`
- `Unexpected end of stream`

## 已尝试的解决方案

### 1. 检查Redis服务状态
```bash
redis-cli ping
# 返回: PONG (Redis服务正常)
```

### 2. 更新Redis配置
- 将 `lettuce` 配置改为 `jedis` 配置
- 调整连接池参数
- 添加超时设置

### 3. 临时禁用Spring Session
- 将 `store-type` 改为 `none`
- 避免Spring Session与Redis的配置冲突

### 4. 添加连接测试
- 在 `RedisConfig` 中添加连接测试代码
- 在启动时验证Redis连接状态

## 下一步调试计划

1. 重启应用程序，查看启动日志中的Redis连接测试结果
2. 使用简单的测试接口验证Redis基本操作
3. 如果基本连接正常，再逐步启用Spring Session

## 配置变更记录

### application-local.yml
```yaml
spring:
  data:
    redis:
      database: 0
      host: localhost
      timeout: 5000ms
      port: 6379
      jedis:
        pool:
          max-active: 20
          max-wait: 5000ms
          max-idle: 10
          min-idle: 2
          time-between-eviction-runs: 30000ms
          min-evictable-idle-time: 60000ms
  session:
    store-type: none # 临时禁用
```

### RedisConfig.java
- 添加了连接测试代码
- 在创建RedisTemplate时验证连接状态
