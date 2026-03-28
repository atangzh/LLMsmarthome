-- 智能家居系统数据库表结构
-- 数据库: smarthome

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smarthome DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smarthome;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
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
    last_login_at TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色权限表
CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role ENUM('ADMIN', 'PARENT', 'CHILD') NOT NULL,
    permission VARCHAR(50) NOT NULL,
    description VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_role_permission (role, permission),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限表';

-- 插入默认权限
INSERT INTO role_permissions (role, permission, description) VALUES
('ADMIN', 'all', '管理员拥有所有权限'),
('PARENT', 'device_control', '家长可以控制所有设备'),
('PARENT', 'device_monitor', '家长可以监控设备状态'),
('PARENT', 'user_management', '家长可以管理用户'),
('PARENT', 'view_logs', '家长可以查看日志'),
('CHILD', 'device_control', '小孩可以控制部分设备'),
('CHILD', 'device_monitor', '小孩可以监控设备状态')
ON DUPLICATE KEY UPDATE permission=permission;

-- 设备表
CREATE TABLE IF NOT EXISTS devices (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    location VARCHAR(50),
    status VARCHAR(20) DEFAULT 'off',
    properties JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_location (location)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- 设备操作日志表
CREATE TABLE IF NOT EXISTS device_logs (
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
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_device_id (device_id),
    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备操作日志表';

-- 设备状态监控表
CREATE TABLE IF NOT EXISTS device_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    properties JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_device_id (device_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备状态历史表';

-- 用户行为记录表
CREATE TABLE IF NOT EXISTS user_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    username VARCHAR(50),
    activity_type VARCHAR(50) NOT NULL,
    activity_description TEXT,
    device_id VARCHAR(100),
    device_name VARCHAR(100),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_activity_type (activity_type),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为记录表';

-- 场景表
CREATE TABLE IF NOT EXISTS scenes (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    device_ids JSON,
    actions JSON,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_executed_at TIMESTAMP NULL,
    INDEX idx_created_by (created_by),
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景表';

-- 家长控制规则表
CREATE TABLE IF NOT EXISTS parent_controls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT NOT NULL,
    child_id BIGINT NOT NULL,
    control_type ENUM('TIME_LIMIT', 'DEVICE_LIMIT', 'CONTENT_FILTER') NOT NULL,
    control_value JSON NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id),
    INDEX idx_child_id (child_id),
    INDEX idx_control_type (control_type),
    FOREIGN KEY (parent_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (child_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家长控制规则表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT,
    config_type ENUM('STRING', 'NUMBER', 'BOOLEAN', 'JSON') NOT NULL DEFAULT 'STRING',
    description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 插入默认管理员用户
INSERT INTO users (username, email, password, full_name, role, is_active) VALUES
('admin', 'admin@smarthome.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHsH8FzU3z8Xz8Xz8Xz8Xz8X', '系统管理员', 'ADMIN', TRUE)
ON DUPLICATE KEY UPDATE username=username;

-- 插入默认系统配置
INSERT INTO system_configs (config_key, config_value, config_type, description) VALUES
('system.name', '智能家居控制系统', 'STRING', '系统名称'),
('system.version', '1.0.0', 'STRING', '系统版本'),
('device.auto_sync', 'true', 'BOOLEAN', '是否自动同步设备状态'),
('log.retention_days', '30', 'NUMBER', '日志保留天数'),
('child.time_limit_start', '22:00', 'STRING', '小孩使用时间限制开始'),
('child.time_limit_end', '07:00', 'STRING', '小孩使用时间限制结束')
ON DUPLICATE KEY UPDATE config_value=config_value;

-- 创建视图：设备状态汇总
CREATE OR REPLACE VIEW device_status_summary AS
SELECT 
    d.id AS device_id,
    d.name AS device_name,
    d.type AS device_type,
    d.location,
    d.status,
    d.properties,
    d.updated_at AS last_updated,
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS operations_last_hour,
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS operations_last_day
FROM devices d;

-- 创建视图：用户活动汇总
CREATE OR REPLACE VIEW user_activity_summary AS
SELECT 
    u.id AS user_id,
    u.username,
    u.full_name,
    u.role,
    u.last_login_at,
    (SELECT COUNT(*) FROM user_activities ua WHERE ua.user_id = u.id AND ua.created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS activities_last_hour,
    (SELECT COUNT(*) FROM user_activities ua WHERE ua.user_id = u.id AND ua.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS activities_last_day,
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.user_id = u.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS device_operations_last_day
FROM users u
WHERE u.is_active = TRUE;