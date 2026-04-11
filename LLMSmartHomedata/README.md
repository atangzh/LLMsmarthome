# 智能家居数据库配置说明

## 数据库文件

- **数据库脚本**: `smarthome_commands.sql`
- **数据库名称**: `smarthome`
- **数据库类型**: MySQL 8.0+

## 快速开始

### 1. 创建数据库

```bash
# 使用 MySQL 命令行或客户端执行
mysql -u root -p < smarthome_commands.sql
```

或者手动执行：
```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS smarthome DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 执行脚本
USE smarthome;
SOURCE smarthome_commands.sql;
```

### 2. 配置控制平台

修改 `control-platform/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarthome?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: root  # 修改为你的 MySQL 用户名
    password: root  # 修改为你的 MySQL 密码
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
```

### 3. 重启控制平台

```bash
cd control-platform
mvn spring-boot:run
```

## 数据库表结构

### 核心表

| 表名 | 说明 |
|------|------|
| `users` | 用户表 |
| `devices` | 设备表 |
| `command_records` | **指令记录表** - 存储所有控制指令 |
| `device_status_history` | **设备状态历史表** - 存储设备状态变更 |
| `device_logs` | 设备操作日志表 |
| `conversation_sessions` | 会话记录表 |
| `conversation_messages` | 会话消息表 |
| `scenes` | 场景表 |
| `scene_executions` | 场景执行记录表 |
| `parent_controls` | 家长控制规则表 |
| `system_configs` | 系统配置表 |
| `statistics_daily` | 每日统计汇总表 |

### 指令记录表 (command_records)

存储控制平台产生的所有指令：

- 指令基本信息：command_id, command_type, command_text
- AI解析结果：intent, device_type, device_id, action, parameters, ai_response, ai_confidence
- 执行结果：execution_status, execution_result, execution_duration_ms, error_message
- 设备响应：device_response, device_status_after
- 用户信息：user_id, username, session_id, ip_address, user_agent
- 时间戳：created_at, executed_at, completed_at

### 设备状态历史表 (device_status_history)

存储设备状态变更历史：

- 设备信息：device_id, device_name, device_type
- 状态信息：status, previous_status, properties, previous_properties
- 变更原因：change_reason (COMMAND, AUTO, SCHEDULE, MANUAL, SYSTEM, SENSOR)
- 关联信息：command_id, triggered_by
- 时间戳：recorded_at

## API 接口

### 指令记录 API

```
GET /api/database/commands              # 获取指令列表
GET /api/database/commands/device/{id}  # 获取指定设备的指令
GET /api/database/commands/statistics   # 获取指令统计
```

### 设备状态历史 API

```
GET /api/database/status-history              # 获取所有设备状态历史
GET /api/database/status-history/{deviceId}   # 获取指定设备状态历史
GET /api/database/status-history/statistics/{deviceId}  # 获取设备状态统计
```

### 系统概览 API

```
GET /api/database/overview  # 获取系统概览统计
```

## 视图

### 设备状态汇总视图 (v_device_status_summary)

```sql
SELECT * FROM v_device_status_summary;
```

### 指令统计视图 (v_command_statistics)

```sql
SELECT * FROM v_command_statistics;
```

### 用户活动汇总视图 (v_user_activity_summary)

```sql
SELECT * FROM v_user_activity_summary;
```

### 设备活跃度视图 (v_device_activity)

```sql
SELECT * FROM v_device_activity;
```

### 场景执行统计视图 (v_scene_statistics)

```sql
SELECT * FROM v_scene_statistics;
```

### 系统健康检查视图 (v_system_health)

```sql
SELECT * FROM v_system_health;
```

## 存储过程

### 清理过期数据

```sql
CALL sp_cleanup_old_data(30);  -- 清理30天前的数据
```

### 生成每日统计

```sql
CALL sp_generate_daily_stats('2024-01-01');  -- 生成指定日期的统计
```

### 记录设备状态变更

```sql
CALL sp_record_device_status(
    'device_001',      -- 设备ID
    '客厅空调',         -- 设备名称
    'air_conditioner', -- 设备类型
    'on',              -- 新状态
    'off',             -- 旧状态
    '{"temp":26}',     -- 新属性(JSON)
    '{"temp":24}',     -- 旧属性(JSON)
    'COMMAND',         -- 变更原因
    123,               -- 关联指令ID
    'user_001'         -- 触发者
);
```

## 注意事项

1. **数据库字符集**: 使用 utf8mb4 以支持完整的 Unicode 字符（包括 emoji）
2. **时区设置**: 数据库和连接都使用 Asia/Shanghai 时区
3. **自动清理**: 可以定期调用 `sp_cleanup_old_data` 清理过期数据
4. **索引优化**: 所有常用查询字段都已添加索引
5. **外键约束**: 保持数据完整性，删除设备时会级联删除相关记录

## 故障排查

### 连接失败

1. 检查 MySQL 服务是否启动
2. 检查用户名密码是否正确
3. 检查数据库是否存在
4. 检查防火墙设置

### 字符集问题

```sql
-- 检查数据库字符集
SHOW CREATE DATABASE smarthome;

-- 检查表字符集
SHOW CREATE TABLE command_records;
```

### 性能优化

```sql
-- 查看慢查询
SHOW VARIABLES LIKE 'slow_query%';

-- 查看索引使用情况
EXPLAIN SELECT * FROM command_records WHERE device_id = 'xxx';
```
