# 前端集成指南

## 跨域配置已完成 ✅

后端已经配置了完整的CORS支持，前端可以正常调用所有API接口。

### 🔧 已配置的跨域特性

1. **允许的源地址**: 所有localhost和127.0.0.1的端口
2. **允许的请求方法**: GET, POST, PUT, DELETE, OPTIONS, PATCH, HEAD
3. **允许的请求头**: 所有头部（`*`）
4. **允许发送Cookie**: `Access-Control-Allow-Credentials: true`
5. **预检请求缓存**: 3600秒（1小时）

### 📋 前端请求配置

#### 1. Axios配置示例

```javascript
import axios from 'axios';

// 创建axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  withCredentials: true, // 重要：允许发送cookies
  headers: {
    'Content-Type': 'application/json',
  }
});

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    // 可以在这里添加token等认证信息
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    // 统一处理响应
    if (response.data.code === 0) {
      return response.data;
    } else {
      throw new Error(response.data.message || '请求失败');
    }
  },
  (error) => {
    console.error('API请求错误:', error);
    return Promise.reject(error);
  }
);

export default api;
```

#### 2. 用户登录接口

```javascript
/** 用户登录 POST /api/user/login */
export async function userLogin(body, options) {
  return api.post('/user/login', body, {
    ...options
  });
}

/** 用户注册 POST /api/user/register */
export async function userRegister(body, options) {
  return api.post('/user/register', body, {
    ...options
  });
}

/** 获取当前用户信息 GET /api/user/current */
export async function getCurrentUser(options) {
  return api.get('/user/current', {
    ...options
  });
}
```

#### 3. 房间管理接口

```javascript
/** 创建房间 POST /api/room/create */
export async function createRoom(body, options) {
  return api.post('/room/create', body, {
    ...options
  });
}

/** 加入房间 POST /api/room/join */
export async function joinRoom(body, options) {
  return api.post('/room/join', body, {
    ...options
  });
}

/** 获取房间信息 GET /api/room/info/{roomCode} */
export async function getRoomInfo(roomCode, options) {
  return api.get(`/room/info/${roomCode}`, {
    ...options
  });
}

/** 离开房间 POST /api/room/leave/{roomCode} */
export async function leaveRoom(roomCode, options) {
  return api.post(`/room/leave/${roomCode}`, {}, {
    ...options
  });
}
```

#### 4. 积分管理接口

```javascript
/** 积分转账 POST /api/score/transfer */
export async function transferScore(body, options) {
  return api.post('/score/transfer', body, {
    ...options
  });
}

/** 获取房间交易记录 GET /api/score/transactions/{roomCode} */
export async function getRoomTransactions(roomCode, options) {
  return api.get(`/score/transactions/${roomCode}`, {
    ...options
  });
}
```

### 🎯 使用示例

#### React Hook示例

```javascript
import { useState, useEffect } from 'react';
import { userLogin, getCurrentUser, createRoom, transferScore } from './api';

export function useAuth() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    checkAuth();
  }, []);

  const checkAuth = async () => {
    try {
      const userData = await getCurrentUser();
      setUser(userData.data);
    } catch (error) {
      console.log('用户未登录');
    } finally {
      setLoading(false);
    }
  };

  const login = async (credentials) => {
    const result = await userLogin(credentials);
    setUser(result.data);
    return result;
  };

  const logout = () => {
    setUser(null);
    // 可以调用登出接口
  };

  return { user, loading, login, logout, checkAuth };
}

export function useRoom() {
  const [roomInfo, setRoomInfo] = useState(null);

  const createNewRoom = async (roomData) => {
    const result = await createRoom(roomData);
    setRoomInfo(result.data);
    return result;
  };

  const transferPoints = async (transferData) => {
    const result = await transferScore(transferData);
    // 转账后刷新房间信息
    if (roomInfo) {
      const updatedRoom = await getRoomInfo(roomInfo.roomCode);
      setRoomInfo(updatedRoom.data);
    }
    return result;
  };

  return { roomInfo, setRoomInfo, createNewRoom, transferPoints };
}
```

### 🔍 测试验证

跨域配置已通过以下测试：

1. ✅ **GET请求测试**
```bash
curl -X GET "http://localhost:8080/api/test/health" -H "Origin: http://localhost:3000"
# 返回: Access-Control-Allow-Origin: http://localhost:3000
```

2. ✅ **OPTIONS预检请求测试**
```bash
curl -X OPTIONS "http://localhost:8080/api/user/login" -H "Origin: http://localhost:3000" -H "Access-Control-Request-Method: POST"
# 返回: HTTP/1.1 200 + 完整CORS头
```

3. ✅ **POST请求测试**
```bash
curl -X POST "http://localhost:8080/api/user/login" -H "Origin: http://localhost:3000" -H "Content-Type: application/json" -d '{"username": "testuser", "password": "123456"}'
# 返回: 成功登录 + Session Cookie
```

### 🚀 开始使用

1. 确保后端服务运行在 `http://localhost:8080`
2. 前端配置axios的`withCredentials: true`
3. 使用提供的API函数调用后端接口
4. 所有接口都支持跨域，无需额外配置

### 📝 注意事项

1. **Cookie支持**: 配置了`withCredentials: true`后，登录状态会通过Session Cookie自动维持
2. **错误处理**: 建议在axios响应拦截器中统一处理错误
3. **开发环境**: 当前配置允许所有localhost端口，适合开发环境
4. **生产环境**: 部署到生产环境时，建议修改`CorsConfig.java`中的允许源地址为具体的域名

系统已经完全准备好与前端集成！🎉
