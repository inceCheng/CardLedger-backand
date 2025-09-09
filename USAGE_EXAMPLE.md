# 打牌积分系统使用示例

## 快速体验流程

### 1. 用户注册和登录

#### 注册用户A
```bash
curl -X POST "http://localhost:8080/api/user/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "playerA",
    "password": "123456",
    "email": "playerA@example.com",
    "displayName": "玩家A"
  }'
```

#### 注册用户B
```bash
curl -X POST "http://localhost:8080/api/user/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "playerB",
    "password": "123456",
    "email": "playerB@example.com",
    "displayName": "玩家B"
  }'
```

#### 用户A登录
```bash
curl -X POST "http://localhost:8080/api/user/login" \
  -H "Content-Type: application/json" \
  -c cookies_a.txt \
  -d '{
    "username": "playerA",
    "password": "123456"
  }'
```

#### 用户B登录
```bash
curl -X POST "http://localhost:8080/api/user/login" \
  -H "Content-Type: application/json" \
  -c cookies_b.txt \
  -d '{
    "username": "playerB",
    "password": "123456"
  }'
```

### 2. 房间管理

#### 用户A创建房间
```bash
curl -X POST "http://localhost:8080/api/room/create" \
  -H "Content-Type: application/json" \
  -b cookies_a.txt \
  -d '{
    "roomName": "友谊赛",
    "maxPlayers": 10
  }'
```

响应示例：
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "roomCode": "1234",
    "roomName": "友谊赛",
    "creatorId": 1,
    "creatorName": "玩家A",
    "status": 1,
    "maxPlayers": 10,
    "currentPlayers": 1,
    "players": [
      {
        "userId": 1,
        "username": "playerA",
        "displayName": "玩家A",
        "avatar": null,
        "currentScore": 0.00,
        "isCreator": true
      }
    ]
  }
}
```

#### 用户B加入房间（假设房间号是1234）
```bash
curl -X POST "http://localhost:8080/api/room/join" \
  -H "Content-Type: application/json" \
  -b cookies_b.txt \
  -d '{
    "roomCode": "1234"
  }'
```

#### 获取房间信息
```bash
curl -X GET "http://localhost:8080/api/room/info/1234" \
  -b cookies_a.txt
```

### 3. 积分转账

#### 用户A给用户B转账5.5积分
```bash
curl -X POST "http://localhost:8080/api/score/transfer" \
  -H "Content-Type: application/json" \
  -b cookies_a.txt \
  -d '{
    "roomCode": "1234",
    "toUserId": 2,
    "amount": 5.50,
    "remark": "赢牌奖励"
  }'
```

响应示例：
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "roomCode": "1234",
    "fromUserId": 1,
    "fromUserName": "玩家A",
    "toUserId": 2,
    "toUserName": "玩家B",
    "amount": 5.50,
    "transactionTime": "2025-01-15T10:30:00",
    "formattedTime": "01-15 10:30",
    "logDescription": "时间：01-15 10:30 用户玩家A给用户玩家B支出5.5积分",
    "remark": "赢牌奖励"
  }
}
```

#### 查看房间交易记录
```bash
curl -X GET "http://localhost:8080/api/score/transactions/1234" \
  -b cookies_a.txt
```

#### 再次查看房间信息（查看积分变化）
```bash
curl -X GET "http://localhost:8080/api/room/info/1234" \
  -b cookies_a.txt
```

此时应该看到：
- 玩家A的积分：-5.50
- 玩家B的积分：5.50

### 4. 离开房间

#### 用户B离开房间
```bash
curl -X POST "http://localhost:8080/api/room/leave/1234" \
  -b cookies_b.txt
```

## 前端集成示例

### JavaScript/Axios 示例

```javascript
// 配置axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true // 重要：携带cookie
});

// 用户注册
async function registerUser(userData) {
  try {
    const response = await api.post('/user/register', userData);
    return response.data;
  } catch (error) {
    console.error('注册失败:', error.response.data);
  }
}

// 用户登录
async function loginUser(credentials) {
  try {
    const response = await api.post('/user/login', credentials);
    return response.data;
  } catch (error) {
    console.error('登录失败:', error.response.data);
  }
}

// 创建房间
async function createRoom(roomData) {
  try {
    const response = await api.post('/room/create', roomData);
    return response.data;
  } catch (error) {
    console.error('创建房间失败:', error.response.data);
  }
}

// 加入房间
async function joinRoom(roomCode) {
  try {
    const response = await api.post('/room/join', { roomCode });
    return response.data;
  } catch (error) {
    console.error('加入房间失败:', error.response.data);
  }
}

// 积分转账
async function transferScore(transferData) {
  try {
    const response = await api.post('/score/transfer', transferData);
    return response.data;
  } catch (error) {
    console.error('转账失败:', error.response.data);
  }
}

// 获取房间信息
async function getRoomInfo(roomCode) {
  try {
    const response = await api.get(`/room/info/${roomCode}`);
    return response.data;
  } catch (error) {
    console.error('获取房间信息失败:', error.response.data);
  }
}

// 使用示例
async function example() {
  // 1. 注册并登录
  await registerUser({
    username: 'player1',
    password: '123456',
    email: 'player1@example.com',
    displayName: '玩家1'
  });
  
  await loginUser({
    username: 'player1',
    password: '123456'
  });
  
  // 2. 创建房间
  const roomResult = await createRoom({
    roomName: '测试房间',
    maxPlayers: 10
  });
  
  const roomCode = roomResult.data.roomCode;
  console.log('房间号:', roomCode);
  
  // 3. 获取房间信息
  const roomInfo = await getRoomInfo(roomCode);
  console.log('房间信息:', roomInfo.data);
}
```

### React 组件示例

```jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true
});

function GameRoom() {
  const [roomInfo, setRoomInfo] = useState(null);
  const [roomCode, setRoomCode] = useState('');
  const [transferAmount, setTransferAmount] = useState('');
  const [selectedPlayer, setSelectedPlayer] = useState('');
  const [transactions, setTransactions] = useState([]);

  // 加入房间
  const joinRoom = async () => {
    try {
      const response = await api.post('/room/join', { roomCode });
      setRoomInfo(response.data.data);
      loadTransactions();
    } catch (error) {
      alert('加入房间失败: ' + error.response.data.message);
    }
  };

  // 积分转账
  const transferScore = async () => {
    if (!selectedPlayer || !transferAmount) {
      alert('请选择玩家和输入金额');
      return;
    }

    try {
      await api.post('/score/transfer', {
        roomCode: roomInfo.roomCode,
        toUserId: parseInt(selectedPlayer),
        amount: parseFloat(transferAmount),
        remark: '游戏转账'
      });
      
      // 刷新房间信息和交易记录
      const roomResponse = await api.get(`/room/info/${roomInfo.roomCode}`);
      setRoomInfo(roomResponse.data.data);
      loadTransactions();
      
      setTransferAmount('');
      setSelectedPlayer('');
    } catch (error) {
      alert('转账失败: ' + error.response.data.message);
    }
  };

  // 加载交易记录
  const loadTransactions = async () => {
    if (!roomInfo) return;
    
    try {
      const response = await api.get(`/score/transactions/${roomInfo.roomCode}`);
      setTransactions(response.data.data);
    } catch (error) {
      console.error('加载交易记录失败:', error);
    }
  };

  return (
    <div className="game-room">
      {!roomInfo ? (
        <div>
          <h2>加入房间</h2>
          <input
            type="text"
            placeholder="输入4位房间号"
            value={roomCode}
            onChange={(e) => setRoomCode(e.target.value)}
            maxLength="4"
          />
          <button onClick={joinRoom}>加入房间</button>
        </div>
      ) : (
        <div>
          <h2>房间: {roomInfo.roomName} ({roomInfo.roomCode})</h2>
          
          {/* 玩家列表 */}
          <div className="players">
            <h3>玩家列表</h3>
            {roomInfo.players.map(player => (
              <div key={player.userId} className="player">
                <span>{player.displayName}</span>
                <span>积分: {player.currentScore}</span>
                {player.isCreator && <span>(房主)</span>}
              </div>
            ))}
          </div>

          {/* 积分转账 */}
          <div className="transfer">
            <h3>积分转账</h3>
            <select
              value={selectedPlayer}
              onChange={(e) => setSelectedPlayer(e.target.value)}
            >
              <option value="">选择玩家</option>
              {roomInfo.players
                .filter(p => p.userId !== roomInfo.currentUserId)
                .map(player => (
                  <option key={player.userId} value={player.userId}>
                    {player.displayName}
                  </option>
                ))}
            </select>
            <input
              type="number"
              step="0.01"
              placeholder="转账金额"
              value={transferAmount}
              onChange={(e) => setTransferAmount(e.target.value)}
            />
            <button onClick={transferScore}>转账</button>
          </div>

          {/* 交易记录 */}
          <div className="transactions">
            <h3>交易记录</h3>
            {transactions.map(tx => (
              <div key={tx.id} className="transaction">
                {tx.logDescription}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

export default GameRoom;
```

## 测试场景

### 场景1：基本游戏流程
1. 用户A创建房间
2. 用户B、C、D依次加入房间
3. 进行多轮积分转账
4. 查看最终积分和交易记录

### 场景2：房间管理
1. 测试房间满员情况
2. 测试离开房间功能
3. 测试房间过期机制（24小时后）

### 场景3：错误处理
1. 测试无效房间号
2. 测试转账给不存在的用户
3. 测试转账给不在房间的用户
4. 测试未登录状态下的操作

这些示例展示了如何使用打牌积分系统的各项功能，可以帮助前端开发者快速集成和测试系统功能。
