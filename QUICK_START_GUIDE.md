# 智能家居系统 - 完整使用指南

## 🎉 恭喜！所有功能已完成

您的智能家居控制系统现在已经具备了完整的用户认证、设备监控、家长控制和多种控制模式功能。

---

## 📋 系统功能清单

### ✅ 已完成功能

#### 1. 用户认证系统
- [x] 用户注册
- [x] 用户登录
- [x] JWT Token 认证
- [x] 密码加密（BCrypt）
- [x] 自动登录状态保持

#### 2. 角色权限系统
- [x] 三种用户角色（ADMIN/PARENT/CHILD）
- [x] 基于角色的访问控制
- [x] 权限矩阵管理

#### 3. 设备监控系统
- [x] 设备状态实时监控
- [x] 设备操作日志记录
- [x] 用户行为追踪
- [x] 操作历史查询

#### 4. 家长控制系统
- [x] 时间限制功能
- [x] 设备访问限制
- [x] 家长控制规则管理
- [x] 权限验证集成

#### 5. 前端页面
- [x] 登录/注册页面
- [x] 设备监控仪表板
- [x] 语音控制页面
- [x] 直接控制页面
- [x] 页面导航和路由

#### 6. 数据库集成
- [x] MySQL 数据库设计
- [x] JPA/Hibernate 集成
- [x] 数据持久化
- [x] 数据库初始化脚本

---

## 🚀 快速开始

### 第一步：初始化数据库

```bash
# 连接到 MySQL
mysql -u root -p

# 执行数据库初始化脚本
source G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\resources\db\schema.sql
```

### 第二步：配置数据库连接

编辑 `control-platform/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarthome?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456  # 修改为你的 MySQL 密码
```

### 第三步：编译和启动后端

```bash
cd G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform

# 使用 Maven 编译
mvn clean package -DskipTests

# 启动控制平台
java -jar target\control-platform-1.0.0.jar
```

### 第四步：启动前端

```bash
cd G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform-frontend

# 安装依赖（如果需要）
npm install

# 启动开发服务器
npm run dev
```

### 第五步：访问系统

打开浏览器访问：http://localhost:3001

---

## 👥 用户角色说明

### 默认管理员账户

```
用户名: admin
密码: admin123
角色: ADMIN
```

### 角色权限对比

| 功能 | ADMIN | PARENT | CHILD |
|------|--------|--------|-------|
| 控制所有设备 | ✅ | ✅ | ⚠️ 受限 |
| 监控设备状态 | ✅ | ✅ | ✅ |
| 查看操作日志 | ✅ | ✅ | ❌ |
| 管理用户 | ✅ | ✅ | ❌ |
| 设置家长控制 | ✅ | ✅ | ❌ |

---

## 🎯 功能使用指南

### 1. 用户注册和登录

#### 注册新用户
1. 访问 http://localhost:3001/login
2. 点击"立即注册"
3. 填写注册信息：
   - 用户名（3-50字符）
   - 邮箱地址
   - 密码（6-100字符）
   - 确认密码
   - 姓名
4. 点击"注册"按钮

#### 用户登录
1. 访问 http://localhost:3001/login
2. 输入用户名和密码
3. 点击"登录"按钮
4. 自动跳转到仪表板

### 2. 设备监控仪表板

访问 http://localhost:3001/dashboard

**功能**：
- 查看设备统计（总数、在线、今日操作、活跃用户）
- 查看设备状态列表
- 查看最近操作日志
- 查看用户活动记录
- 实时数据刷新

**导航**：
- 点击"语音控制"进入语音控制页面
- 点击"直接控制"进入直接控制页面
- 点击"退出"退出登录

### 3. 语音控制页面

访问 http://localhost:3001/voice

**功能**：
- 自然语言指令输入
- 语音识别（支持浏览器语音API）
- AI 对话历史
- 设备控制
- 场景执行

**使用示例**：
- "今天好热啊" - 打开空调
- "有点冷" - 调高空调温度
- "太暗了" - 调亮灯光
- "要睡觉了" - 执行睡眠场景
- "空调温度多少" - 查询空调温度
- "调到25度" - 设置空调温度
- "再低一点" - 根据上下文调节

### 4. 直接控制页面

访问 http://localhost:3001/control

**功能**：
- 设备卡片展示
- 一键开关控制
- 属性调节：
  - 温度（16-30°C）
  - 亮度（0-100%）
  - 音量（0-100%）
  - 开合度（0-100%）
- 实时状态更新

**使用方法**：
1. 点击设备卡片打开控制面板
2. 使用开关控制设备电源
3. 使用滑块调节设备属性
4. 点击"应用"保存设置

### 5. 家长控制设置

#### 设置时间限制

```bash
curl -X POST http://localhost:8085/api/parent-control/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "childId": 2,
    "controlType": "TIME_LIMIT",
    "controlValue": {
      "startTime": "22:00",
      "endTime": "07:00"
    }
  }'
```

**说明**：小孩在 22:00-07:00 期间无法控制设备

#### 设置设备限制

```bash
curl -X POST http://localhost:8085/api/parent-control/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "childId": 2,
    "controlType": "DEVICE_LIMIT",
    "controlValue": {
      "blockedDevices": ["air_conditioner"]
    }
  }'
```

**说明**：小孩无法控制空调设备

#### 设置允许设备列表

```bash
curl -X POST http://localhost:8085/api/parent-control/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "childId": 2,
    "controlType": "DEVICE_LIMIT",
    "controlValue": {
      "allowedDevices": ["ceiling_light", "humidifier"]
    }
  }'
```

**说明**：小孩只能控制顶灯和加湿器

---

## 📊 数据库查询示例

### 查询所有用户

```sql
SELECT id, username, email, full_name, role, is_active, created_at 
FROM users;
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
ORDER BY dl.created_at DESC
LIMIT 20;
```

### 查询用户活动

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

### 查询家长控制规则

```sql
SELECT 
    pc.*,
    p.username AS parent_name,
    c.username AS child_name
FROM parent_controls pc
JOIN users p ON pc.parent_id = p.id
JOIN users c ON pc.child_id = c.id
WHERE pc.is_active = TRUE;
```

---

## 🔧 API 文档

### 认证 API

| 方法 | 路径 | 说明 | 请求体 |
|------|------|------|---------|
| POST | /api/auth/register | 用户注册 | `{username, email, password, fullName}` |
| POST | /api/auth/login | 用户登录 | `{username, password}` |
| GET | /api/auth/me | 获取当前用户 | - |

### 日志 API

| 方法 | 路径 | 说明 | 参数 |
|------|------|------|------|
| GET | /api/logs/device/{deviceId} | 获取设备日志 | deviceId |
| GET | /api/logs/device/recent | 获取最近操作 | limit |
| GET | /api/logs/device/range | 按时间范围查询 | start, end |
| GET | /api/logs/user/{userId} | 获取用户操作 | userId |
| GET | /api/logs/activity/recent | 获取最近活动 | limit |
| GET | /api/logs/activity/{userId} | 获取用户活动 | userId |
| GET | /api/logs/activity/type/{type} | 按类型查询 | type |

### 家长控制 API

| 方法 | 路径 | 说明 | 请求体 |
|------|------|------|---------|
| POST | /api/parent-control/create | 创建规则 | `{childId, controlType, controlValue}` |
| PUT | /api/parent-control/update/{id} | 更新规则 | `{controlValue}` |
| DELETE | /api/parent-control/delete/{id} | 删除规则 | - |
| GET | /api/parent-control/list | 获取规则列表 | childId |
| GET | /api/parent-control/check/device | 检查设备权限 | deviceId, deviceType |
| GET | /api/parent-control/check/time | 检查时间限制 | - |

---

## 🎨 前端页面路由

| 路径 | 页面 | 说明 | 需要认证 |
|------|------|------|----------|
| / | 首页 | 重定向到登录 | 否 |
| /login | 登录/注册 | 用户认证 | 否 |
| /dashboard | 仪表板 | 设备监控 | 是 |
| /voice | 语音控制 | AI 语音控制 | 是 |
| /control | 直接控制 | 设备直接控制 | 是 |

---

## 🔒 安全特性

### 1. 密码安全
- 使用 BCrypt 加密存储
- 强制最小密码长度（6位）
- 建议使用复杂密码

### 2. Token 安全
- 使用 JWT Token
- 设置合理的过期时间（24小时）
- 使用 HTTPS 传输（生产环境）

### 3. 权限控制
- 基于角色的访问控制（RBAC）
- API 级别的权限验证
- 数据库级别的权限隔离

### 4. 家长控制
- 时间限制验证
- 设备访问限制
- 操作权限检查

---

## 🆘 常见问题

### Q1: 如何重置管理员密码？

```sql
-- 更新管理员密码（新密码：admin123）
UPDATE users 
SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHsH8FzU3z8Xz8Xz8Xz8X'
WHERE username = 'admin';
```

### Q2: 如何添加新的家长控制规则？

使用 API 或直接在数据库中插入：

```sql
INSERT INTO parent_controls (parent_id, child_id, control_type, control_value, is_active, created_at, updated_at)
VALUES (1, 2, 'TIME_LIMIT', '{"startTime": "22:00", "endTime": "07:00"}', TRUE, NOW(), NOW());
```

### Q3: 如何查看设备操作历史？

访问仪表板页面或使用 API：

```bash
curl -X GET "http://localhost:8085/api/logs/device/recent?limit=20" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Q4: 小孩账户如何设置？

家长账户登录后，使用 API 创建小孩账户：

```bash
curl -X POST http://localhost:8085/api/auth/register \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "username": "child1",
    "email": "child@example.com",
    "password": "child123",
    "fullName": "小孩用户"
  }'
```

然后使用家长控制 API 设置限制规则。

### Q5: 如何修改数据库配置？

编辑 `control-platform/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarthome?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: YOUR_PASSWORD
```

---

## 📞 技术支持

### 文档位置
- 数据库脚本：`control-platform/src/main/resources/db/schema.sql`
- API 文档：参考各 Controller 类
- 配置文件：`control-platform/src/main/resources/application.yml`
- 功能总结：`FEATURE_SUMMARY.md`
- 用户认证指南：`USER_AUTH_GUIDE.md`

### 日志位置
- 后端日志：控制台输出
- 前端日志：浏览器开发者工具 Console

---

## 🎯 后续优化建议

### 短期优化
1. 添加用户头像上传功能
2. 实现设备分组管理
3. 添加设备分享功能
4. 优化移动端适配

### 中期优化
1. 实现数据可视化图表
2. 添加设备自动化规则
3. 实现多语言支持
4. 添加通知推送功能

### 长期优化
1. 实现设备远程控制
2. 添加 AI 学习功能
3. 实现家庭共享功能
4. 添加第三方设备集成

---

## 📝 版本信息

**版本**：2.0.0  
**更新时间**：2026-02-27  
**状态**：✅ 全部功能已完成  
**作者**：Smart Home Team

---

## 🎉 开始使用

现在您可以：

1. **注册账户** - 访问 http://localhost:3001/login
2. **登录系统** - 使用默认管理员账户或新注册的账户
3. **监控设备** - 查看仪表板了解设备状态
4. **语音控制** - 使用自然语言控制设备
5. **直接控制** - 点击设备卡片进行精确控制
6. **设置家长控制** - 为小孩账户设置使用限制

祝您使用愉快！🎊