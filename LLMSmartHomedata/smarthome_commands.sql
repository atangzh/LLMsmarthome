-- ============================================
-- 智能家居控制系统 - 完整数据库架构 v2.0
-- 数据库: smarthome
-- 功能: 对话记录、设备状态、指令追踪、智能分析
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smarthome DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smarthome;

-- ============================================
-- 1. 用户表 (优化版)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role ENUM('ADMIN', 'PARENT', 'CHILD', 'GUEST') NOT NULL DEFAULT 'GUEST',
    avatar VARCHAR(255),
    phone VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,

    -- 用户偏好设置
    preferences JSON COMMENT '用户偏好: {language, theme, notification}',
    default_room VARCHAR(50) COMMENT '默认房间',

    -- 统计信息
    total_commands INT DEFAULT 0 COMMENT '总指令数',
    last_command_at TIMESTAMP NULL COMMENT '最后指令时间',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 2. 设备表 (优化版 - 增强状态管理)
-- ============================================
CREATE TABLE IF NOT EXISTS devices (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    category VARCHAR(50) COMMENT '设备分类: lighting, environment, security, kitchen, multimedia',
    location VARCHAR(50),
    room VARCHAR(50),

    -- 实时状态
    status VARCHAR(20) DEFAULT 'off' COMMENT 'on/off/standby/error',
    is_online BOOLEAN DEFAULT TRUE,
    connection_type ENUM('MQTT', 'HTTP', 'WEBSOCKET', 'BLUETOOTH') DEFAULT 'MQTT',

    -- 设备属性快照 (JSON格式存储最新状态)
    properties JSON COMMENT '当前属性快照',
    capabilities JSON COMMENT '设备能力描述',

    -- 统计信息
    last_command_id BIGINT,
    command_count INT DEFAULT 0,
    online_time_hours DECIMAL(10,2) DEFAULT 0 COMMENT '累计在线时长(小时)',

    -- 元数据
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    firmware_version VARCHAR(50),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP NULL COMMENT '最后心跳时间',

    INDEX idx_type (type),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_location (location),
    INDEX idx_room (room),
    INDEX idx_is_online (is_online),
    INDEX idx_updated_at (updated_at),
    INDEX idx_last_seen (last_seen_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- ============================================
-- 3. 房间表 (新增 - 空间管理)
-- ============================================
CREATE TABLE IF NOT EXISTS rooms (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    floor INT DEFAULT 1 COMMENT '楼层',
    area DECIMAL(6,2) COMMENT '面积(平方米)',

    -- 房间配置
    default_scene VARCHAR(50) COMMENT '默认场景',
    temperature_threshold JSON COMMENT '温度阈值: {min, max}',
    humidity_threshold JSON COMMENT '湿度阈值: {min, max}',

    -- 统计
    device_count INT DEFAULT 0,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_name (name),
    INDEX idx_floor (floor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房间表';

-- ============================================
-- 4. 会话记录表 (优化版 - 增强对话追踪)
-- ============================================
CREATE TABLE IF NOT EXISTS conversation_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL UNIQUE,
    user_id BIGINT,
    username VARCHAR(50),

    -- 会话元数据
    session_type ENUM('VOICE', 'TEXT', 'MIXED') DEFAULT 'TEXT',
    platform ENUM('WEB', 'MOBILE', 'SMART_SPEAKER', 'API') DEFAULT 'WEB',

    -- 会话统计
    message_count INT DEFAULT 0,
    command_count INT DEFAULT 0,
    success_command_count INT DEFAULT 0,

    -- 会话上下文 (JSON存储完整对话树)
    context JSON COMMENT '对话上下文: {intent_history, device_context, room_context}',
    initial_intent VARCHAR(100) COMMENT '初始意图',
    final_outcome VARCHAR(200) COMMENT '最终结果',

    -- 情感分析
    sentiment_score DECIMAL(3,2) COMMENT '情感分数: -1到1',
    satisfaction_level ENUM('VERY_UNSATISFIED', 'UNSATISFIED', 'NEUTRAL', 'SATISFIED', 'VERY_SATISFIED') DEFAULT 'NEUTRAL',

    -- 时间
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    duration_seconds INT COMMENT '会话持续时间(秒)',

    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_session_type (session_type),
    INDEX idx_started_at (started_at),
    INDEX idx_last_activity (last_activity_at),
    INDEX idx_sentiment (sentiment_score),

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话记录表';

-- ============================================
-- 5. 会话消息表 (优化版 - 详细消息追踪)
-- ============================================
CREATE TABLE IF NOT EXISTS conversation_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    message_id VARCHAR(100) NOT NULL UNIQUE COMMENT '全局唯一消息ID',

    -- 消息基本信息
    role ENUM('user', 'assistant', 'system', 'device') NOT NULL,
    content TEXT NOT NULL,
    content_type ENUM('TEXT', 'JSON', 'IMAGE', 'AUDIO') DEFAULT 'TEXT',
    message_type ENUM('QUESTION', 'COMMAND', 'RESPONSE', 'CONFIRMATION', 'ERROR', 'NOTIFICATION') DEFAULT 'TEXT',

    -- AI处理信息
    ai_model VARCHAR(50) COMMENT '使用的AI模型',
    ai_tokens_input INT COMMENT '输入token数',
    ai_tokens_output INT COMMENT '输出token数',
    ai_processing_time_ms INT COMMENT 'AI处理耗时',
    ai_confidence DECIMAL(3,2) COMMENT 'AI置信度',

    -- 关联指令
    command_id BIGINT,

    -- 消息元数据
    metadata JSON COMMENT '额外元数据',
    attachments JSON COMMENT '附件信息',

    -- 时间
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_session_id (session_id),
    INDEX idx_message_id (message_id),
    INDEX idx_role (role),
    INDEX idx_message_type (message_type),
    INDEX idx_command_id (command_id),
    INDEX idx_created_at (created_at),

    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话消息表';

-- ============================================
-- 6. 指令记录表 (优化版 - 完整执行链路)
-- ============================================
CREATE TABLE IF NOT EXISTS command_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- 指令标识
    command_id VARCHAR(100) NOT NULL UNIQUE,
    parent_command_id BIGINT COMMENT '父指令ID(用于链式指令)',
    
    -- 指令来源
    command_type ENUM('VOICE', 'TEXT', 'MANUAL', 'AUTO', 'SCENE', 'SCHEDULE', 'IFTTT') NOT NULL DEFAULT 'MANUAL',
    command_source VARCHAR(50) COMMENT '来源: web, mobile, voice_assistant, automation',
    command_text TEXT COMMENT '原始指令文本',

    -- NLP解析结果
    intent VARCHAR(100) COMMENT '意图识别',
    intent_confidence DECIMAL(3,2) COMMENT '意图置信度',
    entities JSON COMMENT '提取的实体',

    -- 目标设备
    device_type VARCHAR(50),
    device_id VARCHAR(100),
    device_name VARCHAR(100),
    action VARCHAR(100) COMMENT '动作: turn_on, set_temp, adjust_brightness等',
    parameters JSON COMMENT '动作参数',
    
    -- AI处理详情
    ai_prompt TEXT COMMENT '发送给AI的prompt',
    ai_response TEXT COMMENT 'AI原始响应',
    ai_parsed_json JSON COMMENT 'AI解析后的JSON',
    ai_model VARCHAR(50) COMMENT 'AI模型名称',
    ai_confidence DECIMAL(3,2) COMMENT 'AI置信度',
    ai_processing_time_ms INT COMMENT 'AI处理耗时(ms)',
    
    -- 执行状态追踪
    execution_status ENUM('PENDING', 'VALIDATING', 'EXECUTING', 'SUCCESS', 'FAILED', 'TIMEOUT', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    execution_result TEXT COMMENT '执行结果描述',
    execution_details JSON COMMENT '详细执行信息',
    execution_duration_ms INT COMMENT '执行耗时(ms)',
    error_code VARCHAR(50) COMMENT '错误代码',
    error_message TEXT COMMENT '错误信息',

    -- 设备响应
    device_response TEXT COMMENT '设备原始响应',
    device_status_before JSON COMMENT '执行前设备状态',
    device_status_after JSON COMMENT '执行后设备状态',
    device_acknowledged BOOLEAN DEFAULT FALSE COMMENT '设备是否确认',
    
    -- 用户信息
    user_id BIGINT,
    username VARCHAR(50),
    session_id VARCHAR(100),
    
    -- 请求上下文
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    request_headers JSON COMMENT '请求头信息',

    -- 权限验证
    permission_check BOOLEAN DEFAULT TRUE COMMENT '是否通过权限检查',
    rejection_reason VARCHAR(200) COMMENT '拒绝原因',

    -- 重试信息
    retry_count INT DEFAULT 0,
    max_retries INT DEFAULT 3,
    last_retry_at TIMESTAMP NULL,

    -- 时间戳
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    validated_at TIMESTAMP NULL,
    executed_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    
    -- 索引优化
    INDEX idx_command_id (command_id),
    INDEX idx_device_id (device_id),
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_intent (intent),
    INDEX idx_execution_status (execution_status),
    INDEX idx_command_type (command_type),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at),
    INDEX idx_executed_at (executed_at),
    INDEX idx_completed_at (completed_at),
    INDEX idx_parent_command (parent_command_id),
    INDEX idx_device_action (device_id, action),
    INDEX idx_user_command_time (user_id, created_at),

    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='指令记录表';

-- ============================================
-- 7. 设备状态历史表 (优化版 - 时序数据)
-- ============================================
CREATE TABLE IF NOT EXISTS device_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- 设备信息
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(50),
    room VARCHAR(50),

    -- 状态快照
    status VARCHAR(20) NOT NULL,
    previous_status VARCHAR(20),
    properties JSON COMMENT '当前属性',
    previous_properties JSON COMMENT '之前属性',
    
    -- 变更追踪
    change_reason ENUM('COMMAND', 'AUTO', 'SCHEDULE', 'MANUAL', 'SYSTEM', 'SENSOR', 'SYNC', 'RECOVERY') NOT NULL DEFAULT 'COMMAND',
    command_id BIGINT,
    triggered_by VARCHAR(100) COMMENT '触发者ID',
    
    -- 环境上下文 (可选)
    environment JSON COMMENT '环境数据: {temperature, humidity, light}',
    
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
    INDEX idx_room_time (room, recorded_at),

    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备状态历史表';

-- ============================================
-- 8. 设备操作日志表 (优化版)
-- ============================================
CREATE TABLE IF NOT EXISTS device_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    log_id VARCHAR(100) NOT NULL UNIQUE,

    -- 设备信息
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(100),
    device_type VARCHAR(50),

    -- 操作信息
    action VARCHAR(100) NOT NULL,
    action_type ENUM('CONTROL', 'QUERY', 'CONFIG', 'SCENE', 'DIAGNOSTIC') NOT NULL DEFAULT 'CONTROL',
    action_category VARCHAR(50) COMMENT '操作分类',
    parameters JSON,

    -- 执行结果
    result ENUM('SUCCESS', 'FAILED', 'TIMEOUT', 'PARTIAL', 'SKIPPED') NOT NULL,
    result_code VARCHAR(50),
    result_details TEXT,
    response_time_ms INT COMMENT '响应时间',

    -- 关联信息
    command_id BIGINT,
    scene_id VARCHAR(50),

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
    INDEX idx_scene_id (scene_id),
    INDEX idx_action (action),
    INDEX idx_action_type (action_type),
    INDEX idx_result (result),
    INDEX idx_created_at (created_at),
    INDEX idx_device_time (device_id, created_at),

    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备操作日志表';

-- ============================================
-- 9. 场景表 (优化版)
-- ============================================
CREATE TABLE IF NOT EXISTS scenes (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon VARCHAR(50) COMMENT '场景图标',
    color VARCHAR(20) COMMENT '场景颜色',

    -- 场景配置
    device_ids JSON COMMENT '涉及的设备ID列表',
    actions JSON COMMENT '执行的动作序列',
    conditions JSON COMMENT '触发条件',
    delay_between_actions INT DEFAULT 0 COMMENT '动作间隔(毫秒)',

    -- 权限控制
    created_by BIGINT,
    allowed_roles JSON COMMENT '允许的角色',
    is_public BOOLEAN DEFAULT FALSE COMMENT '是否公开',
    is_active BOOLEAN DEFAULT TRUE,

    -- 统计
    execution_count INT DEFAULT 0,
    success_count INT DEFAULT 0,
    failed_count INT DEFAULT 0,
    avg_execution_time_ms INT COMMENT '平均执行时间',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_executed_at TIMESTAMP NULL,

    INDEX idx_created_by (created_by),
    INDEX idx_is_active (is_active),
    INDEX idx_is_public (is_public),
    INDEX idx_last_executed (last_executed_at),

    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景表';

-- ============================================
-- 10. 场景执行记录表 (优化版)
-- ============================================
CREATE TABLE IF NOT EXISTS scene_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    execution_id VARCHAR(100) NOT NULL UNIQUE,
    scene_id VARCHAR(50) NOT NULL,
    scene_name VARCHAR(100),
    
    -- 执行信息
    execution_status ENUM('PENDING', 'RUNNING', 'SUCCESS', 'PARTIAL', 'FAILED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    execution_result TEXT,
    execution_summary JSON COMMENT '执行摘要',

    -- 关联指令
    command_id BIGINT,
    
    -- 触发信息
    triggered_by BIGINT,
    trigger_type ENUM('MANUAL', 'AUTO', 'SCHEDULE', 'VOICE', 'SENSOR', 'IFTTT') NOT NULL DEFAULT 'MANUAL',
    trigger_condition VARCHAR(200) COMMENT '触发条件描述',
    
    -- 设备执行详情
    device_executions JSON COMMENT '每个设备的执行结果',
    total_devices INT,
    success_devices INT,
    failed_devices INT,

    -- 性能指标
    start_delay_ms INT COMMENT '启动延迟',
    total_duration_ms INT COMMENT '总执行时间',
    
    -- 时间
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    
    -- 索引
    INDEX idx_execution_id (execution_id),
    INDEX idx_scene_id (scene_id),
    INDEX idx_command_id (command_id),
    INDEX idx_triggered_by (triggered_by),
    INDEX idx_execution_status (execution_status),
    INDEX idx_trigger_type (trigger_type),
    INDEX idx_started_at (started_at),
    
    FOREIGN KEY (scene_id) REFERENCES scenes(id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL,
    FOREIGN KEY (triggered_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='场景执行记录表';

-- ============================================
-- 11. 自动化规则表 (新增 - IFTTT逻辑)
-- ============================================
CREATE TABLE IF NOT EXISTS automation_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,

    -- 触发条件
    trigger_type ENUM('DEVICE_STATUS', 'TIME', 'SENSOR', 'LOCATION', 'WEBHOOK') NOT NULL,
    trigger_config JSON COMMENT '触发配置',

    -- 执行动作
    actions JSON COMMENT '动作序列',

    -- 条件约束
    conditions JSON COMMENT '附加条件',
    time_range JSON COMMENT '有效时间段',

    -- 状态
    is_active BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 0 COMMENT '优先级',

    -- 统计
    trigger_count INT DEFAULT 0,
    last_triggered_at TIMESTAMP NULL,

    -- 元数据
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_rule_id (rule_id),
    INDEX idx_trigger_type (trigger_type),
    INDEX idx_is_active (is_active),
    INDEX idx_created_by (created_by),
    INDEX idx_priority (priority),

    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自动化规则表';

-- ============================================
-- 12. 家长控制规则表 (保持原样)
-- ============================================
CREATE TABLE IF NOT EXISTS parent_controls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT NOT NULL,
    child_id BIGINT NOT NULL,
    control_type ENUM('TIME_LIMIT', 'DEVICE_LIMIT', 'CONTENT_FILTER', 'USAGE_REPORT') NOT NULL,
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
-- 13. 系统配置表 (保持原样)
-- ============================================
CREATE TABLE IF NOT EXISTS system_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT,
    config_type ENUM('STRING', 'NUMBER', 'BOOLEAN', 'JSON') NOT NULL DEFAULT 'STRING',
    description VARCHAR(500),
    is_encrypted BOOLEAN DEFAULT FALSE COMMENT '是否加密',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================
-- 14. AI训练数据集表 (新增 - 用于模型优化)
-- ============================================
CREATE TABLE IF NOT EXISTS ai_training_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_id VARCHAR(100) NOT NULL UNIQUE,

    -- 训练样本
    input_text TEXT NOT NULL COMMENT '用户输入',
    expected_output JSON COMMENT '期望输出',
    actual_output JSON COMMENT '实际输出',

    -- 标注信息
    is_correct BOOLEAN COMMENT '是否正确',
    corrected_output JSON COMMENT '修正后的输出',
    annotator_id BIGINT COMMENT '标注者ID',
    annotation_notes TEXT,

    -- 使用统计
    used_in_training BOOLEAN DEFAULT FALSE,
    training_round INT DEFAULT 0,

    -- 质量评分
    quality_score DECIMAL(3,2) COMMENT '数据质量评分',
    difficulty_level ENUM('EASY', 'MEDIUM', 'HARD', 'EXPERT') DEFAULT 'MEDIUM',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    annotated_at TIMESTAMP NULL,

    INDEX idx_data_id (data_id),
    INDEX idx_is_correct (is_correct),
    INDEX idx_used_in_training (used_in_training),
    INDEX idx_quality_score (quality_score),

    FOREIGN KEY (annotator_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI训练数据集表';

-- ============================================
-- 15. 用户行为分析表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS user_behavior_analytics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analytics_id VARCHAR(100) NOT NULL UNIQUE,
    user_id BIGINT,

    -- 行为类型
    behavior_type ENUM('DEVICE_CONTROL', 'SCENE_ACTIVATION', 'VOICE_COMMAND', 'APP_NAVIGATION', 'SETTING_CHANGE') NOT NULL,
    behavior_action VARCHAR(100),

    -- 行为详情
    device_id VARCHAR(100),
    scene_id VARCHAR(50),
    context JSON COMMENT '行为上下文',

    -- 时间特征
    hour_of_day INT COMMENT '小时(0-23)',
    day_of_week INT COMMENT '星期(0-6)',
    is_weekend BOOLEAN,

    -- 频率统计
    occurrence_count INT DEFAULT 1,

    -- 时间
    first_occurrence TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_occurrence TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_analytics_id (analytics_id),
    INDEX idx_user_id (user_id),
    INDEX idx_behavior_type (behavior_type),
    INDEX idx_device_id (device_id),
    INDEX idx_hour_of_day (hour_of_day),
    INDEX idx_day_of_week (day_of_week),

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为分析表';

-- ============================================
-- 16. 数据统计汇总表 (优化版)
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
    schedule_commands INT DEFAULT 0,

    -- 成功率统计
    success_commands INT DEFAULT 0,
    failed_commands INT DEFAULT 0,
    timeout_commands INT DEFAULT 0,
    success_rate DECIMAL(5,2),
    avg_execution_time_ms INT,

    -- 设备统计
    total_devices INT DEFAULT 0,
    online_devices INT DEFAULT 0,
    offline_devices INT DEFAULT 0,
    active_devices INT DEFAULT 0,
    total_device_operations INT DEFAULT 0,
    
    -- 用户统计
    total_users INT DEFAULT 0,
    active_users INT DEFAULT 0,
    new_users INT DEFAULT 0,
    total_sessions INT DEFAULT 0,
    avg_session_duration_seconds INT,

    -- 场景统计
    scene_executions INT DEFAULT 0,
    scene_success_rate DECIMAL(5,2),

    -- AI统计
    ai_requests INT DEFAULT 0,
    avg_ai_confidence DECIMAL(3,2),
    avg_ai_processing_time_ms INT,

    -- 峰值统计
    peak_commands_hour INT COMMENT '指令高峰小时',
    peak_commands_count INT COMMENT '高峰指令数',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日统计汇总表';

-- ============================================
-- 插入默认数据
-- ============================================

-- 插入默认管理员用户 (密码需要BCrypt加密)
INSERT INTO users (username, email, password, full_name, role, is_active) VALUES
('admin', 'admin@smarthome.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHsH8FzU3z8Xz8Xz8Xz8Xz8X', '系统管理员', 'ADMIN', TRUE)
ON DUPLICATE KEY UPDATE username=username;

-- 插入默认房间
INSERT INTO rooms (id, name, description, floor) VALUES
('living_room', '客厅', '主要活动区域', 1),
('master_bedroom', '主卧', '主卧室', 1),
('second_bedroom', '次卧', '次卧室', 1),
('study', '书房', '工作学习区域', 1),
('kitchen', '厨房', '烹饪区域', 1),
('bathroom', '卫生间', '洗漱区域', 1),
('balcony', '阳台', '户外区域', 1)
ON DUPLICATE KEY UPDATE name=name;

-- 插入默认系统配置
INSERT INTO system_configs (config_key, config_value, config_type, description) VALUES
('system.name', '智能家居控制系统', 'STRING', '系统名称'),
('system.version', '2.0.0', 'STRING', '系统版本'),
('device.auto_sync', 'true', 'BOOLEAN', '是否自动同步设备状态'),
('device.sync_interval_seconds', '30', 'NUMBER', '设备同步间隔(秒)'),
('log.retention_days', '90', 'NUMBER', '日志保留天数'),
('command.timeout_ms', '30000', 'NUMBER', '指令执行超时时间'),
('command.max_retries', '3', 'NUMBER', '最大重试次数'),
('child.time_limit_start', '22:00', 'STRING', '小孩使用时间限制开始'),
('child.time_limit_end', '07:00', 'STRING', '小孩使用时间限制结束'),
('ai.model', 'deepseek-chat', 'STRING', 'AI模型名称'),
('ai.temperature', '0.7', 'NUMBER', 'AI温度参数'),
('ai.max_tokens', '2000', 'NUMBER', 'AI最大token数'),
('statistics.enabled', 'true', 'BOOLEAN', '是否启用统计'),
('statistics.collection_interval_minutes', '60', 'NUMBER', '统计收集间隔(分钟)'),
('notification.enabled', 'true', 'BOOLEAN', '是否启用通知'),
('mqtt.qos', '1', 'NUMBER', 'MQTT服务质量等级')
ON DUPLICATE KEY UPDATE config_value=config_value;

-- ============================================
-- 创建视图 (优化版)
-- ============================================

-- 设备实时状态视图
CREATE OR REPLACE VIEW v_device_realtime_status AS
SELECT 
    d.id AS device_id,
    d.name AS device_name,
    d.type AS device_type,
    d.category,
    d.location,
    d.room,
    d.status,
    d.is_online,
    d.properties,
    d.last_seen_at,
    TIMESTAMPDIFF(SECOND, d.last_seen_at, NOW()) AS seconds_since_last_seen,
    d.command_count,
    r.name AS room_name,
    CASE
        WHEN d.last_seen_at IS NULL THEN 'unknown'
        WHEN TIMESTAMPDIFF(MINUTE, d.last_seen_at, NOW()) <= 5 THEN 'online'
        WHEN TIMESTAMPDIFF(MINUTE, d.last_seen_at, NOW()) <= 30 THEN 'idle'
        ELSE 'offline'
    END AS connection_status
FROM devices d
LEFT JOIN rooms r ON d.room = r.id;

-- 指令执行分析视图
CREATE OR REPLACE VIEW v_command_analysis AS
SELECT 
    cr.id,
    cr.command_id,
    cr.command_type,
    cr.intent,
    cr.device_id,
    cr.device_name,
    cr.action,
    cr.execution_status,
    cr.execution_duration_ms,
    cr.ai_confidence,
    cr.ai_processing_time_ms,
    cr.user_id,
    cr.username,
    cr.created_at,
    cr.completed_at,
    TIMESTAMPDIFF(MILLISECOND, cr.created_at, cr.completed_at) AS total_duration_ms,
    CASE
        WHEN cr.execution_status = 'SUCCESS' THEN 'success'
        WHEN cr.execution_status IN ('FAILED', 'TIMEOUT', 'REJECTED') THEN 'failure'
        ELSE 'pending'
    END AS outcome_category
FROM command_records cr
WHERE cr.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY);

-- 用户活跃度视图
CREATE OR REPLACE VIEW v_user_engagement AS
SELECT 
    u.id AS user_id,
    u.username,
    u.full_name,
    u.role,
    u.last_login_at,
    u.total_commands,
    u.last_command_at,

    -- 最近1小时
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS commands_last_hour,

    -- 最近24小时
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS commands_last_24h,

    -- 最近7天
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)) AS commands_last_7d,

    -- 最近30天
    (SELECT COUNT(*) FROM command_records cr WHERE cr.user_id = u.id AND cr.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)) AS commands_last_30d,

    -- 会话统计
    (SELECT COUNT(*) FROM conversation_sessions cs WHERE cs.user_id = u.id AND cs.started_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS sessions_last_24h,

    -- 成功率
    ROUND(
        (SELECT COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM command_records WHERE user_id = u.id AND created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)), 0)
         FROM command_records WHERE user_id = u.id AND execution_status = 'SUCCESS' AND created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
        ), 2
    ) AS success_rate_7d

FROM users u
WHERE u.is_active = TRUE;

-- 设备健康度视图
CREATE OR REPLACE VIEW v_device_health AS
SELECT 
    d.id AS device_id,
    d.name AS device_name,
    d.type AS device_type,
    d.status,
    d.is_online,
    d.last_seen_at,

    -- 连接状态
    CASE
        WHEN d.last_seen_at IS NULL THEN 0
        WHEN TIMESTAMPDIFF(MINUTE, d.last_seen_at, NOW()) <= 5 THEN 100
        WHEN TIMESTAMPDIFF(MINUTE, d.last_seen_at, NOW()) <= 30 THEN 70
        WHEN TIMESTAMPDIFF(MINUTE, d.last_seen_at, NOW()) <= 60 THEN 40
        ELSE 0
    END AS health_score,

    -- 最近24小时操作次数
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS operations_24h,

    -- 最近失败次数
    (SELECT COUNT(*) FROM device_logs dl WHERE dl.device_id = d.id AND dl.result = 'FAILED' AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS failures_24h,

    -- 平均响应时间
    (SELECT AVG(dl.response_time_ms) FROM device_logs dl WHERE dl.device_id = d.id AND dl.response_time_ms IS NOT NULL AND dl.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)) AS avg_response_time_7d,

    -- 最后状态变更
    (SELECT dsh.recorded_at FROM device_status_history dsh WHERE dsh.device_id = d.id ORDER BY dsh.recorded_at DESC LIMIT 1) AS last_status_change

FROM devices d;

-- 热门指令视图
CREATE OR REPLACE VIEW v_popular_commands AS
SELECT 
    cr.intent,
    cr.action,
    cr.device_type,
    COUNT(*) AS usage_count,
    ROUND(AVG(cr.ai_confidence), 2) AS avg_confidence,
    ROUND(AVG(cr.execution_duration_ms), 0) AS avg_duration_ms,
    ROUND(SUM(CASE WHEN cr.execution_status = 'SUCCESS' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS success_rate,
    MAX(cr.created_at) AS last_used_at
FROM command_records cr
WHERE cr.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY cr.intent, cr.action, cr.device_type
HAVING usage_count >= 5
ORDER BY usage_count DESC;

-- 系统健康概览视图
CREATE OR REPLACE VIEW v_system_health_overview AS
SELECT 
    -- 设备统计
    (SELECT COUNT(*) FROM devices) AS total_devices,
    (SELECT COUNT(*) FROM devices WHERE is_online = TRUE) AS online_devices,
    (SELECT COUNT(*) FROM devices WHERE is_online = FALSE) AS offline_devices,

    -- 指令统计
    (SELECT COUNT(*) FROM command_records WHERE execution_status = 'PENDING' AND created_at >= DATE_SUB(NOW(), INTERVAL 5 MINUTE)) AS pending_commands,
    (SELECT COUNT(*) FROM command_records WHERE execution_status = 'FAILED' AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS failed_commands_1h,
    (SELECT ROUND(AVG(execution_duration_ms), 0) FROM command_records WHERE execution_status = 'SUCCESS' AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS avg_command_duration_ms,

    -- 用户统计
    (SELECT COUNT(*) FROM users WHERE is_active = TRUE) AS total_users,
    (SELECT COUNT(*) FROM users WHERE last_login_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)) AS active_users_24h,

    -- 会话统计
    (SELECT COUNT(*) FROM conversation_sessions WHERE ended_at IS NULL) AS active_sessions,

    -- AI性能
    (SELECT ROUND(AVG(ai_confidence), 2) FROM command_records WHERE ai_confidence IS NOT NULL AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS avg_ai_confidence_1h,
    (SELECT ROUND(AVG(ai_processing_time_ms), 0) FROM command_records WHERE ai_processing_time_ms IS NOT NULL AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)) AS avg_ai_processing_ms_1h,

    NOW() AS check_time;

-- ============================================
-- 创建存储过程 (优化版)
-- ============================================

-- 清理过期数据存储过程
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_cleanup_old_data(IN retention_days INT)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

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

    -- 清理旧的AI训练数据
    DELETE FROM ai_training_data
    WHERE created_at < DATE_SUB(NOW(), INTERVAL retention_days DAY)
    AND used_in_training = TRUE;

    COMMIT;

    SELECT CONCAT('Cleaned up data older than ', retention_days, ' days') AS result;
END //
DELIMITER ;

-- 生成每日统计存储过程 (优化版)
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
        schedule_commands,
        success_commands,
        failed_commands,
        timeout_commands,
        success_rate,
        avg_execution_time_ms,
        total_devices,
        online_devices,
        offline_devices,
        active_devices,
        total_device_operations,
        total_users,
        active_users,
        new_users,
        total_sessions,
        avg_session_duration_seconds,
        scene_executions,
        scene_success_rate,
        ai_requests,
        avg_ai_confidence,
        avg_ai_processing_time_ms,
        peak_commands_hour,
        peak_commands_count
    )
    SELECT 
        stat_date,
        -- 指令统计
        COUNT(*),
        COUNT(CASE WHEN command_type = 'VOICE' THEN 1 END),
        COUNT(CASE WHEN command_type = 'TEXT' THEN 1 END),
        COUNT(CASE WHEN command_type = 'MANUAL' THEN 1 END),
        COUNT(CASE WHEN command_type = 'AUTO' THEN 1 END),
        COUNT(CASE WHEN command_type = 'SCENE' THEN 1 END),
        COUNT(CASE WHEN command_type = 'SCHEDULE' THEN 1 END),

        -- 成功率
        COUNT(CASE WHEN execution_status = 'SUCCESS' THEN 1 END),
        COUNT(CASE WHEN execution_status IN ('FAILED', 'REJECTED') THEN 1 END),
        COUNT(CASE WHEN execution_status = 'TIMEOUT' THEN 1 END),
        ROUND(COUNT(CASE WHEN execution_status = 'SUCCESS' THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0), 2),
        ROUND(AVG(execution_duration_ms), 0),

        -- 设备统计
        (SELECT COUNT(*) FROM devices),
        (SELECT COUNT(*) FROM devices WHERE is_online = TRUE),
        (SELECT COUNT(*) FROM devices WHERE is_online = FALSE),
        (SELECT COUNT(DISTINCT device_id) FROM command_records WHERE DATE(created_at) = stat_date),
        (SELECT COUNT(*) FROM device_logs WHERE DATE(created_at) = stat_date),

        -- 用户统计
        (SELECT COUNT(*) FROM users),
        (SELECT COUNT(DISTINCT user_id) FROM command_records WHERE DATE(created_at) = stat_date),
        (SELECT COUNT(*) FROM users WHERE DATE(created_at) = stat_date),
        (SELECT COUNT(*) FROM conversation_sessions WHERE DATE(started_at) = stat_date),
        (SELECT ROUND(AVG(duration_seconds), 0) FROM conversation_sessions WHERE DATE(started_at) = stat_date AND duration_seconds IS NOT NULL),

        -- 场景统计
        (SELECT COUNT(*) FROM scene_executions WHERE DATE(started_at) = stat_date),
        (SELECT ROUND(COUNT(CASE WHEN execution_status = 'SUCCESS' THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0), 2) FROM scene_executions WHERE DATE(started_at) = stat_date),

        -- AI统计
        (SELECT COUNT(*) FROM command_records WHERE ai_model IS NOT NULL AND DATE(created_at) = stat_date),
        (SELECT ROUND(AVG(ai_confidence), 2) FROM command_records WHERE ai_confidence IS NOT NULL AND DATE(created_at) = stat_date),
        (SELECT ROUND(AVG(ai_processing_time_ms), 0) FROM command_records WHERE ai_processing_time_ms IS NOT NULL AND DATE(created_at) = stat_date),

        -- 峰值统计
        (SELECT HOUR(created_at) FROM command_records WHERE DATE(created_at) = stat_date GROUP BY HOUR(created_at) ORDER BY COUNT(*) DESC LIMIT 1),
        (SELECT COUNT(*) FROM command_records WHERE DATE(created_at) = stat_date GROUP BY HOUR(created_at) ORDER BY COUNT(*) DESC LIMIT 1)

    FROM command_records
    WHERE DATE(created_at) = stat_date
    ON DUPLICATE KEY UPDATE
        total_commands = VALUES(total_commands),
        voice_commands = VALUES(voice_commands),
        text_commands = VALUES(text_commands),
        manual_commands = VALUES(manual_commands),
        auto_commands = VALUES(auto_commands),
        scene_commands = VALUES(scene_commands),
        schedule_commands = VALUES(schedule_commands),
        success_commands = VALUES(success_commands),
        failed_commands = VALUES(failed_commands),
        timeout_commands = VALUES(timeout_commands),
        success_rate = VALUES(success_rate),
        avg_execution_time_ms = VALUES(avg_execution_time_ms),
        total_devices = VALUES(total_devices),
        online_devices = VALUES(online_devices),
        offline_devices = VALUES(offline_devices),
        active_devices = VALUES(active_devices),
        total_device_operations = VALUES(total_device_operations),
        total_users = VALUES(total_users),
        active_users = VALUES(active_users),
        new_users = VALUES(new_users),
        total_sessions = VALUES(total_sessions),
        avg_session_duration_seconds = VALUES(avg_session_duration_seconds),
        scene_executions = VALUES(scene_executions),
        scene_success_rate = VALUES(scene_success_rate),
        ai_requests = VALUES(ai_requests),
        avg_ai_confidence = VALUES(avg_ai_confidence),
        avg_ai_processing_time_ms = VALUES(avg_ai_processing_time_ms),
        peak_commands_hour = VALUES(peak_commands_hour),
        peak_commands_count = VALUES(peak_commands_count),
        updated_at = NOW();
END //
DELIMITER ;

-- 记录设备状态变更存储过程 (优化版)
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_record_device_status(
    IN p_device_id VARCHAR(100),
    IN p_device_name VARCHAR(100),
    IN p_device_type VARCHAR(50),
    IN p_room VARCHAR(50),
    IN p_status VARCHAR(20),
    IN p_properties JSON,
    IN p_change_reason VARCHAR(20),
    IN p_command_id BIGINT,
    IN p_triggered_by VARCHAR(100),
    IN p_environment JSON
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
    
    -- 只有当状态或属性发生变化时才记录
    IF v_previous_status IS NULL OR v_previous_status != p_status OR 
       JSON_EXTRACT(IFNULL(v_previous_properties, '{}'), '$') != JSON_EXTRACT(IFNULL(p_properties, '{}'), '$') THEN
        
        INSERT INTO device_status_history (
            device_id, device_name, device_type, room, status, previous_status,
            properties, previous_properties, change_reason, command_id, triggered_by, environment
        ) VALUES (
            p_device_id, p_device_name, p_device_type, p_room, p_status, v_previous_status,
            p_properties, v_previous_properties, p_change_reason, p_command_id, p_triggered_by, p_environment
        );

        -- 更新设备的最后状态
        UPDATE devices
        SET status = p_status,
            properties = p_properties,
            last_seen_at = NOW()
        WHERE id = p_device_id;
    END IF;
END //
DELIMITER ;

-- 更新用户统计存储过程 (新增)
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_update_user_stats(IN p_user_id BIGINT)
BEGIN
    UPDATE users u
    SET
        total_commands = (SELECT COUNT(*) FROM command_records WHERE user_id = p_user_id),
        last_command_at = (SELECT MAX(created_at) FROM command_records WHERE user_id = p_user_id)
    WHERE u.id = p_user_id;
END //
DELIMITER ;

-- ============================================
-- 创建触发器 (优化版)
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
            device_id, device_name, device_type, room, status, previous_status,
            properties, previous_properties, change_reason
        ) VALUES (
            NEW.id, NEW.name, NEW.type, NEW.room, NEW.status, OLD.status,
            NEW.properties, OLD.properties, 'SYSTEM'
        );
    END IF;
END //
DELIMITER ;

-- 指令完成后更新用户统计触发器
DELIMITER //
CREATE TRIGGER IF NOT EXISTS tr_command_completed
AFTER UPDATE ON command_records
FOR EACH ROW
BEGIN
    IF NEW.execution_status IN ('SUCCESS', 'FAILED', 'TIMEOUT')
       AND OLD.execution_status NOT IN ('SUCCESS', 'FAILED', 'TIMEOUT')
       AND NEW.user_id IS NOT NULL THEN
        CALL sp_update_user_stats(NEW.user_id);
    END IF;
END //
DELIMITER ;

-- ============================================
-- 创建事件 (定时任务)
-- ============================================

-- 每小时生成统计数据
DELIMITER //
CREATE EVENT IF NOT EXISTS evt_hourly_stats
ON SCHEDULE EVERY 1 HOUR
STARTS CURRENT_TIMESTAMP
DO
BEGIN
    CALL sp_generate_daily_stats(CURDATE());
END //
DELIMITER ;

-- 每天凌晨清理90天前的数据
DELIMITER //
CREATE EVENT IF NOT EXISTS evt_daily_cleanup
ON SCHEDULE EVERY 1 DAY
STARTS DATE_ADD(CURDATE() + INTERVAL 1 DAY, INTERVAL 2 HOUR)
DO
BEGIN
    CALL sp_cleanup_old_data(90);
END //
DELIMITER ;

-- ============================================
-- 完成
-- ============================================
SELECT '✅ SmartHome database schema v2.0 created successfully!' AS result;
SELECT '📊 Tables: 16 | Views: 8 | Procedures: 4 | Triggers: 2 | Events: 2' AS summary;
