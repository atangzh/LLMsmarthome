# 智能家居系统 - 用户认证和监控功能

## 📋 功能概述

### 新增功能
1. **用户认证系统** - 注册/登录/JWT Token
2. **角色权限系统** - 管理员/家长/小孩
3. **设备操作日志** - 记录所有设备操作
4. **用户行为追踪** - 记录用户所有活动
5. **MySQL 数据库集成** - 持久化存储所有数据

---

## 🗄️ 数据库设计

### 表结构

#### 1. users（用户表）
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role ENUM('ADMIN', 'PARENT', 'CHILD') NOT NULL DEFAULT 'CHILD',
    avatar VARCHAR(255),
    phone VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL
);
```

#### 2. device_logs（设备操作日志表）
```sql
CREATE TABLE device_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    action VARCHAR(50) NOT NULL,
    parameters JSON,
    result VARCHAR(20) NOT NULL,
    user_id BIGINT,
    username VARCHAR(50),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### 3. user_activities（用户行为记录表）
```sql
CREATE TABLE user_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    activity_type VARCHAR(50) NOT NULL,
    activity_description TEXT,
    device_id VARCHAR(100),
    device_name VARCHAR(100),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🚀 快速开始

### 1. 初始化数据库

```bash
# 连接到 MySQL
mysql -u root -p

# 执行数据库初始化脚本
source G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\resources\db\schema.sql
```

### 2. 配置数据库连接

文件：`control-platform/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarthome?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

### 3. 启动控制平台

```bash
cd G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform
java -jar target\control-platform-1.0.0.jar
```

---

## 🔐 用户认证 API

### 1. 用户注册

**请求**：
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "fullName": "测试用户"
}
```

**响应**：
```json
{
  "success": true,
  "message": "注册成功",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "fullName": "测试用户",
    "role": "CHILD",
    "avatar": null
  }
}
```

### 2. 用户登录

**请求**：
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

**响应**：
```json
{
  "success": true,
  "message": "登录成功",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "fullName": "测试用户",
    "role": "CHILD",
    "avatar": null
  }
}
```

### 3. 获取当前用户

**请求**：
```http
GET /api/auth/me
Authorization: Bearer {token}
```

---

## 👥 用户角色系统

### 角色类型

| 角色 | 权限 | 说明 |
|------|--------|------|
| ADMIN | 所有权限 | 系统管理员 |
| PARENT | 设备控制、监控、用户管理、查看日志 | 家长 |
| CHILD | 设备控制、监控 | 小孩 |

### 权限矩阵

| 操作 | ADMIN | PARENT | CHILD |
|------|--------|--------|-------|
| 控制所有设备 | ✅ | ✅ | ⚠️ 受限 |
| 监控设备状态 | ✅ | ✅ | ✅ |
| 管理用户 | ✅ | ✅ | ❌ |
| 查看日志 | ✅ | ✅ | ❌ |
| 设置家长控制 | ✅ | ✅ | ❌ |

---

## 📊 设备监控功能

### 设备操作日志

自动记录所有设备操作：
- 操作时间
- 操作用户
- 设备信息
- 操作类型（打开/关闭/调节）
- 操作结果
- IP 地址和 User Agent

### 用户行为追踪

自动记录用户所有活动：
- 登录/登出
- 设备控制
- 场景执行
- 系统设置修改

---

## 🎯 家长控制功能（待实现）

### 时间限制
- 设置小孩使用时间范围
- 超出时间自动禁止操作

### 设备限制
- 限制小孩可控制的设备
- 禁止控制危险设备

### 内容过滤
- 过滤不适宜的内容
- 限制语音指令

---

## 🔧 配置说明

### JWT 配置

```yaml
jwt:
  secret: smarthome-secret-key-2024-for-jwt-token-generation
  expiration: 86400000  # 24小时（毫秒）
```

### 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarthome?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

---

## 📱 前端集成

### 1. 登录页面

```vue
<template>
  <div class="login-container">
    <el-form :model="loginForm" @submit="handleLogin">
      <el-form-item label="用户名">
        <el-input v-model="loginForm.username" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="loginForm.password" type="password" />
      </el-form-item>
      <el-button type="primary" native-type="submit">登录</el-button>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { login } from '@/api/auth'

const loginForm = ref({
  username: '',
  password: ''
})

const handleLogin = async () => {
  const response = await login(loginForm.value)
  if (response.success) {
    localStorage.setItem('token', response.token)
    localStorage.setItem('user', JSON.stringify(response.user))
    router.push('/dashboard')
  }
}
</script>
```

### 2. API 封装

```javascript
// src/api/auth.js
import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8085/api'
})

export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)
export const getCurrentUser = () => {
  const token = localStorage.getItem('token')
  return api.get('/auth/me', {
    headers: { Authorization: `Bearer ${token}` }
  })
}
```

### 3. 请求拦截器

```javascript
// src/utils/request.js
import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8085/api'
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default request
```

---

## 🧪 测试流程

### 1. 测试用户注册

```bash
curl -X POST http://localhost:8085/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "parent1",
    "email": "parent@example.com",
    "password": "password123",
    "fullName": "家长用户"
  }'
```

### 2. 测试用户登录

```bash
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "parent1",
    "password": "password123"
  }'
```

### 3. 测试获取当前用户

```bash
curl -X GET http://localhost:8085/api/auth/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 📊 数据库查询示例

### 查询用户最近活动

```sql
SELECT 
    ua.*,
    u.username,
    u.full_name
FROM user_activities ua
JOIN users u ON ua.user_id = u.id
WHERE ua.user_id = 1
ORDER BY ua.created_at DESC
LIMIT 10;
```

### 查询设备操作日志

```sql
SELECT 
    dl.*,
    u.username,
    u.full_name
FROM device_logs dl
LEFT JOIN users u ON dl.user_id = u.id
WHERE dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
ORDER BY dl.created_at DESC;
```

### 查询设备状态汇总

```sql
SELECT * FROM device_status_summary;
```

---

## 🔒 安全建议

### 1. 密码安全
- 使用 BCrypt 加密存储
- 强制最小密码长度（6位）
- 建议使用复杂密码

### 2. Token 安全
- 使用 JWT Token
- 设置合理的过期时间（24小时）
- 使用 HTTPS 传输

### 3. 权限控制
- 基于角色的访问控制（RBAC）
- API 级别的权限验证
- 数据库级别的权限隔离

---

## 📝 后续开发计划

### 短期（1-2周）
- [ ] 创建前端登录/注册页面
- [ ] 创建设备监控仪表板
- [ ] 实现家长控制规则
- [ ] 添加设备操作日志查询 API

### 中期（3-4周）
- [ ] 实现时间限制功能
- [ ] 实现设备限制功能
- [ ] 添加用户管理页面
- [ ] 添加日志分析功能

### 长期（1-2月）
- [ ] 实现内容过滤
- [ ] 添加数据可视化
- [ ] 实现多语言支持
- [ ] 添加移动端适配

---

## 🆘 故障排查

### 问题 1：数据库连接失败

**错误信息**：
```
Communications link failure
```

**解决方案**：
1. 检查 MySQL 是否运行
2. 检查数据库配置（用户名/密码）
3. 检查数据库是否已创建

### 问题 2：JWT Token 无效

**错误信息**：
```
JWT signature does not match
```

**解决方案**：
1. 检查 JWT secret 配置
2. 检查 Token 是否过期
3. 重新登录获取新 Token

### 问题 3：权限不足

**错误信息**：
```
Access Denied
```

**解决方案**：
1. 检查用户角色
2. 检查 API 权限配置
3. 联系管理员提升权限

---

## 📞 技术支持

- 数据库文档：`schema.sql`
- API 文档：参考各 Controller 类
- 配置文件：`application.yml`
- 日志位置：控制台输出

---

**版本**：1.0.0  
**更新时间**：2026-02-27  
**作者**：Smart Home Team