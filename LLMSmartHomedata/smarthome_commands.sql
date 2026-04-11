-- 智能家居控制系统 - 指令记录和设备状态数据库
-- 数据库: smarthome

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smarthome DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smarthome;

-- ============================================
-- 1. 用户表 (已存在，保持不变)
-- ============================================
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

-- ============================================
-- 2. 设备表 (已存在，优化)
-- ============================================
CREATE TABLE IF NOT EXISTS devices (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    location VARCHAR(50),
    room VARCHAR(50),
    status VARCHAR(20) DEFAULT 'off',
    is_online BOOLEAN DEFAULT TRUE,
    properties JSON,
    last_command_id BIGINT,
    command_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_location (location),
    INDEX idx_room (room),
    INDEX idx_is_online (is_online),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- ============================================
-- 3. 指令记录表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS command_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- 指令基本信息
    command_id VARCHAR(100) NOT NULL UNIQUE,
    command_type ENUM('VOICE', 'TEXT', 'MANUAL', 'AUTO', 'SCENE') NOT NULL DEFAULT 'MANUAL',
    command_text TEXT,
    
    -- 指令解析结果
    intent VARCHAR(50),
    device_type VARCHAR(50),
    device_id VARCHAR(100),
    action VARCHAR(50),
    parameters JSON,
    
    -- AI处理信息
    ai_response TEXT,
    ai_confidence DECIMAL(3,2),
    ai_model VARCHAR(50),
    
    -- 执行结果
    execution_status ENUM('PENDING', 'SUCCESS', 'FAILED', 'TIMEOUT', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    execution_result TEXT,
    execution_duration_ms INT,
    error_message TEXT,
    
    -- 用户信息
    user_id BIGINT,
    username VARCHAR(50),
    session_id VARCHAR(100),
    
    -- 设备响应
    device_response TEXT,
    device_status_after JSON,
    
    -- 时间和IP
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    executed_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    
    -- 索引
    INDEX idx_command_id (command_id),
    INDEX idx_device_id (device_id),
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_intent (intent),
    INDEX idx_execution_status (execution_status),
    INDEX idx_command_type (command_type),
    INDEX idx_created_at (created_at),
    INDEX idx_executed_at (executed_at),
    
    -- 外键
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指令记录表';

-- ============================================
-- 4. 设备状态历史表 (优化)
-- ============================================
CREATE TABLE IF NOT EXISTS device_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- 设备信息
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(50),
    
    -- 状态信息
    status VARCHAR(20) NOT NULL,
    previous_status VARCHAR(20),
    properties JSON,
    previous_properties JSON,
    
    -- 变更原因
    change_reason ENUM('COMMAND', 'AUTO', 'SCHEDULE', 'MANUAL', 'SYSTEM', 'SENSOR') NOT NULL DEFAULT 'COMMAND',
    command_id BIGINT,
    triggered_by VARCHAR(100),
    
    -- 位置信息
    location VARCHAR(50),
    room VARCHAR(50),
    
    -- 时间戳
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- 索引
    INDEX idx_device_id (device_id),
    INDEX idx_device_type (device_type),
    INDEX idx_status (status),
    INDEX idx_change_reason (change_reason),
    INDEX idx_command_id (command_id),
    INDEX idx_recorded_at (recorded_at),
    INDEX idx_device_time (device_id, recorded_at),
    
    -- 外键
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备状态历史表';

-- ============================================
-- 5. 设备操作日志表 (已存在，优化)
-- ============================================
CREATE TABLE IF NOT EXISTS device_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    log_id VARCHAR(100) NOT NULL UNIQUE,
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(50),
    action VARCHAR(50) NOT NULL,
    action_type ENUM('CONTROL', 'QUERY', 'CONFIG', 'SCENE') NOT NULL DEFAULT 'CONTROL',
    parameters JSON,
    result VARCHAR(20) NOT NULL,
    result_details TEXT,
    
    -- 关联指令
    command_id BIGINT,
    
    -- 用户信息
    user_id BIGINT,
    username VARCHAR(50),
    
    -- 请求信息
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    request_method VARCHAR(10),
    request_path VARCHAR(255),
    
    -- 时间
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- 索引
    INDEX idx_log_id (log_id),
    INDEX idx_device_id (device_id),
    INDEX idx_user_id (user_id),
    INDEX idx_command_id (command_id),
    INDEX idx_action (action),
    INDEX idx_action_type (action_type),
    INDEX idx_result (result),
    INDEX idx_created_at (created_at),
    
    -- 外键
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备操作日志表';

-- ============================================
-- 6. 会话记录表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS conversation_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL UNIQUE,
    user_id BIGINT,
    username VARCHAR(50),
    
    -- 会话信息
    message_count INT DEFAULT 0,
    command_count INT DEFAULT 0,
    
    -- 会话内容
    context JSON,
    
    -- 时间
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    
    -- 索引
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_started_at (started_at),
    INDEX idx_last_activity (last_activity_at),
    
    -- 外键
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话记录表';

-- ============================================
-- 7. 会话消息表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS conversation_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    
    -- 消息信息
    role ENUM('user', 'assistant', 'system') NOT NULL,
    content TEXT NOT NULL,
    message_type ENUM('TEXT', 'COMMAND', 'RESPONSE', 'ERROR') DEFAULT 'TEXT',
    
    -- 关联指令
    command_id BIGINT,
    
    -- 时间
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- 索引
    INDEX idx_session_id (session_id),
    INDEX idx_role (role),
    INDEX idx_message_type (message_type),
    INDEX idx_command_id (command_id),
    INDEX idx_created_at (created_at),
    
    -- 外键
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话消息表';

-- ============================================
-- 8. 场景表 (已存在)
-- ============================================
CREATE TABLE IF NOT EXISTS scenes (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    device_ids JSON,
    actions JSON,
    created_by BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_executed_at TIMESTAMP NULL,
    execution_count INT DEFAULT 0,
    INDEX idx_created_by (created_by),
    INDEX idx_is_active (is_active),
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景表';

-- ============================================
-- 9. 场景执行记录表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS scene_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scene_id VARCHAR(50) NOT NULL,
    scene_name VARCHAR(100),
    
    -- 执行信息
    execution_status ENUM('PENDING', 'RUNNING', 'SUCCESS', 'PARTIAL', 'FAILED') NOT NULL DEFAULT 'PENDING',
    execution_result TEXT,
    
    -- 关联指令
    command_id BIGINT,
    
    -- 用户信息
    triggered_by BIGINT,
    trigger_type ENUM('MANUAL', 'AUTO', 'SCHEDULE', 'VOICE') NOT NULL DEFAULT 'MANUAL',
    
    -- 设备执行详情
    device_executions JSON,
    
    -- 时间
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    
    -- 索引
    INDEX idx_scene_id (scene_id),
    INDEX idx_command_id (command_id),
    INDEX idx_triggered_by (triggered_by),
    INDEX idx_execution_status (execution_status),
    INDEX idx_started_at (started_at),
    
    -- 外键
    FOREIGN KEY (scene_id) REFERENCES scenes(id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL,
    FOREIGN KEY (triggered_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景执行记录表';

-- ============================================
-- 10. 家长控制规则表 (已存在)
-- ============================================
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
    INDEX idx_is_active (is_active),
    FOREIGN KEY (parent_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (child_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家长控制规则表';

-- ============================================
-- 11. 系统配置表 (已存在)
-- ============================================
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

-- ============================================
-- 12. 数据统计汇总表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS statistics_daily (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stat_date DATE NOT NULL UNIQUE,
    
    -- 指令统计
    total_commands INT DEFAULT 0,
    voice_commands INT DEFAULT 0,
    text_commands INT DEFAULT 0,
    manual_commands INT DEFAULT 0,
    auto_commands INT DEFAULT 0,
    scene_commands INT DEFAULT 0,
    
    -- 成功率统计
    success_commands INT DEFAULT 0,
    failed_commands INT DEFAULT 0,
    success_rate DECIMAL(5,2),
    
    -- 设备统计
    active_devices INT DEFAULT 0,
    total_device_operations INT DEFAULT 0,
    
    -- 用户统计
    active_users INT DEFAULT 0,
    total_sessions INT DEFAULT 0,
    
    -- 场景统计
    scene_executions INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日统计汇总表';

-- ============================================
-- 插入默认数据
-- ============================================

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
('command.timeout_ms', '30000', 'NUMBER', '指令执行超时时间'),
('child.time_limit_start', '22:00', 'STRING', '小孩使用时间限制开始'),
('child.time_limit_end', '07:00', 'STRING', '小孩使用时间限制结束'),
('ai.model', 'deepseek-chat', 'STRING', 'AI模型名称'),
('ai.temperature', '0.7', 'NUMBER', 'AI温度参数'),
('statistics.enabled', 'true', 'BOOLEAN', '是否启用统计')
ON DUPLICATE KEY UPDATE config_value=config_value;

-- ============================================
-- 创建视图
-- ============================================

-- 设备状态汇总视图
CREATE OR REPLACE VIEW v_device_status_summary AS
SELECT 
    d.id AS device_id,
    d.name AS device_name,
    d.type AS device_type,
    d.location,
    d.room,
    d.status,
    d.is_online,
    d.properties,
    d.updated_at AS last_updated,
    d.command_count,
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS operations_last_hour,
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS operations_last_day,
    (SELECT status FROM device_status_history dsh WHERE dsh.device_id = d.id ORDER BY dsh.recorded_at DESC LIMIT 1) AS latest_status
FROM devices d;

-- 指令统计视图
CREATE OR REPLACE VIEW v_command_statistics AS
SELECT 
    DATE(created_at) AS command_date,
    command_type,
    intent,
    execution_status,
    COUNT(*) AS command_count,
    AVG(execution_duration_ms) AS avg_duration_ms,
    AVG(ai_confidence) AS avg_confidence
FROM command_records
WHERE created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY DATE(created_at), command_type, intent, execution_status;

-- 用户活动汇总视图
CREATE OR REPLACE VIEW v_user_activity_summary AS
SELECT 
    u.id AS user_id,
    u.username,
    u.full_name,
    u.role,
    u.last_login_at,
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS commands_last_hour,
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS commands_last_day,
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)) AS commands_last_week,
    (SELECT COUNT(*) FROM conversation_sessions cs WHERE cs.user_id = u.id AND cs.started_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS sessions_last_day
FROM users u
WHERE u.is_active = TRUE;

-- 设备活跃度视图
CREATE OR REPLACE VIEW v_device_activity AS
SELECT 
    d.id AS device_id,
    d.name AS device_name,
    d.type AS device_type,
    d.status,
    COUNT(DISTINCT cr.id) AS total_commands,
    COUNT(DISTINCT CASE WHEN cr.execution_status = 'SUCCESS' THEN cr.id END) AS success_commands,
    MAX(cr.created_at) AS last_command_time,
    COUNT(DISTINCT dsh.id) AS status_changes,
    MAX(dsh.recorded_at) AS last_status_change
FROM devices d
LEFT JOIN command_records cr ON d.id = cr.device_id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
LEFT JOIN device_status_history dsh ON d.id = dsh.device_id AND dsh.recorded_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY d.id, d.name, d.type, d.status;

-- 场景执行统计视图
CREATE OR REPLACE VIEW v_scene_statistics AS
SELECT 
    s.id AS scene_id,
    s.name AS scene_name,
    s.is_active,
    COUNT(se.id) AS total_executions,
    COUNT(CASE WHEN se.execution_status = 'SUCCESS' THEN 1 END) AS success_executions,
    COUNT(CASE WHEN se.execution_status = 'FAILED' THEN 1 END) AS failed_executions,
    MAX(se.started_at) AS last_executed_at,
    AVG(TIMESTAMPDIFF(SECOND, se.started_at, se.completed_at)) AS avg_execution_seconds
FROM scenes s
LEFT JOIN scene_executions se ON s.id = se.scene_id
GROUP BY s.id, s.name, s.is_active;

-- 系统健康检查视图
CREATE OR REPLACE VIEW v_system_health AS
SELECT 
    (SELECT COUNT(*) FROM devices WHERE is_online = TRUE) AS online_devices,
    (SELECT COUNT(*) FROM devices WHERE is_online = FALSE) AS offline_devices,
    (SELECT COUNT(*) FROM command_records WHERE execution_status = 'PENDING' AND created_at >= DATE_SUB(NOW(), INTERVAL 5 MINUTE)) AS pending_commands,
    (SELECT COUNT(*) FROM command_records WHERE execution_status = 'FAILED' AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS failed_commands_last_hour,
    (SELECT AVG(execution_duration_ms) FROM command_records WHERE execution_status = 'SUCCESS' AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS avg_command_duration_ms,
    (SELECT COUNT(*) FROM users WHERE last_login_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS active_users_last_day,
    NOW() AS check_time;

-- ============================================
-- 创建存储过程
-- ============================================

-- 清理过期数据存储过程
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_cleanup_old_data(IN retention_days INT)
BEGIN
    -- 清理旧的指令记录
    DELETE FROM command_records 
    WHERE created_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 清理旧的设备状态历史
    DELETE FROM device_status_history 
    WHERE recorded_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 清理旧的设备日志
    DELETE FROM device_logs 
    WHERE created_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 清理旧的会话消息
    DELETE FROM conversation_messages 
    WHERE created_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 清理旧的已结束会话
    DELETE FROM conversation_sessions 
    WHERE ended_at IS NOT NULL 
    AND ended_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
    
    -- 清理旧的场景执行记录
    DELETE FROM scene_executions 
    WHERE started_at < DATE_SUB(NOW(), INTERVAL retention_days DAY);
END //
DELIMITER ;

-- 生成每日统计存储过程
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_generate_daily_stats(IN stat_date DATE)
BEGIN
    INSERT INTO statistics_daily (
        stat_date, 
        total_commands, 
        voice_commands, 
        text_commands, 
        manual_commands, 
        auto_commands, 
        scene_commands,
        success_commands, 
        failed_commands, 
        success_rate,
        active_devices,
        total_device_operations,
        active_users,
        total_sessions,
        scene_executions
    )
    SELECT 
        stat_date,
        COUNT(*),
        COUNT(CASE WHEN command_type = 'VOICE' THEN 1 END),
        COUNT(CASE WHEN command_type = 'TEXT' THEN 1 END),
        COUNT(CASE WHEN command_type = 'MANUAL' THEN 1 END),
        COUNT(CASE WHEN command_type = 'AUTO' THEN 1 END),
        COUNT(CASE WHEN command_type = 'SCENE' THEN 1 END),
        COUNT(CASE WHEN execution_status = 'SUCCESS' THEN 1 END),
        COUNT(CASE WHEN execution_status != 'SUCCESS' THEN 1 END),
        ROUND(COUNT(CASE WHEN execution_status = 'SUCCESS' THEN 1 END) * 100.0 / COUNT(*), 2),
        (SELECT COUNT(*) FROM devices WHERE is_online = TRUE),
        (SELECT COUNT(*) FROM device_logs WHERE DATE(created_at) = stat_date),
        (SELECT COUNT(DISTINCT user_id) FROM command_records WHERE DATE(created_at) = stat_date),
        (SELECT COUNT(*) FROM conversation_sessions WHERE DATE(started_at) = stat_date),
        (SELECT COUNT(*) FROM scene_executions WHERE DATE(started_at) = stat_date)
    FROM command_records
    WHERE DATE(created_at) = stat_date
    ON DUPLICATE KEY UPDATE
        total_commands = VALUES(total_commands),
        voice_commands = VALUES(voice_commands),
        text_commands = VALUES(text_commands),
        manual_commands = VALUES(manual_commands),
        auto_commands = VALUES(auto_commands),
        scene_commands = VALUES(scene_commands),
        success_commands = VALUES(success_commands),
        failed_commands = VALUES(failed_commands),
        success_rate = VALUES(success_rate),
        active_devices = VALUES(active_devices),
        total_device_operations = VALUES(total_device_operations),
        active_users = VALUES(active_users),
        total_sessions = VALUES(total_sessions),
        scene_executions = VALUES(scene_executions),
        updated_at = NOW();
END //
DELIMITER ;

-- 记录设备状态变更存储过程
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_record_device_status(
    IN p_device_id VARCHAR(100),
    IN p_device_name VARCHAR(100),
    IN p_device_type VARCHAR(50),
    IN p_status VARCHAR(20),
    IN p_properties JSON,
    IN p_change_reason VARCHAR(20),
    IN p_command_id BIGINT,
    IN p_triggered_by VARCHAR(100)
)
BEGIN
    DECLARE v_previous_status VARCHAR(20);
    DECLARE v_previous_properties JSON;
    
    -- 获取之前的状态
    SELECT status, properties 
    INTO v_previous_status, v_previous_properties
    FROM device_status_history 
    WHERE device_id = p_device_id 
    ORDER BY recorded_at DESC 
    LIMIT 1;
    
    -- 只有当状态发生变化时才记录
    IF v_previous_status IS NULL OR v_previous_status != p_status OR 
       JSON_EXTRACT(IFNULL(v_previous_properties, '{}'), '$') != JSON_EXTRACT(IFNULL(p_properties, '{}'), '$') THEN
        
        INSERT INTO device_status_history (
            device_id, device_name, device_type, status, previous_status,
            properties, previous_properties, change_reason, command_id, triggered_by
        ) VALUES (
            p_device_id, p_device_name, p_device_type, p_status, v_previous_status,
            p_properties, v_previous_properties, p_change_reason, p_command_id, p_triggered_by
        );
    END IF;
END //
DELIMITER ;

-- ============================================
-- 创建触发器
-- ============================================

-- 设备状态更新触发器
DELIMITER //
CREATE TRIGGER IF NOT EXISTS tr_device_status_update
AFTER UPDATE ON devices
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status OR 
       JSON_EXTRACT(IFNULL(OLD.properties, '{}'), '$') != JSON_EXTRACT(IFNULL(NEW.properties, '{}'), '$') THEN
        INSERT INTO device_status_history (
            device_id, device_name, device_type, status, previous_status,
            properties, previous_properties, change_reason
        ) VALUES (
            NEW.id, NEW.name, NEW.type, NEW.status, OLD.status,
            NEW.properties, OLD.properties, 'SYSTEM'
        );
    END IF;
END //
DELIMITER ;

-- ============================================
-- 完成
-- ============================================
SELECT 'SmartHome database schema created successfully!' AS result;
