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
-- 13. 设备类型定义表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS device_type_definitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_type VARCHAR(50) NOT NULL UNIQUE,
    device_name VARCHAR(100) NOT NULL,
    category ENUM('LIGHTING', 'ENVIRONMENT', 'SECURITY', 'KITCHEN', 'ENTERTAINMENT', 'OTHER') NOT NULL,
    description TEXT,
    icon VARCHAR(100),
    
    -- 属性定义 (JSON格式存储属性列表)
    property_definitions JSON,
    
    -- 默认属性值
    default_properties JSON,
    
    -- 是否启用
    is_active BOOLEAN DEFAULT TRUE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_device_type (device_type),
    INDEX idx_category (category),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备类型定义表';

-- ============================================
-- 14. 设备属性定义表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS device_property_definitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_type VARCHAR(50) NOT NULL,
    property_name VARCHAR(50) NOT NULL,
    property_label VARCHAR(100) NOT NULL,
    property_type ENUM('STRING', 'NUMBER', 'BOOLEAN', 'ENUM', 'RANGE', 'COLOR') NOT NULL,
    
    -- 数值范围 (对于NUMBER和RANGE类型)
    min_value DECIMAL(10,2),
    max_value DECIMAL(10,2),
    default_value VARCHAR(255),
    unit VARCHAR(20),
    
    -- 枚举选项 (对于ENUM类型，JSON数组)
    enum_options JSON,
    
    -- 是否可控制
    is_controllable BOOLEAN DEFAULT TRUE,
    -- 是否只读
    is_readonly BOOLEAN DEFAULT FALSE,
    -- 是否可见
    is_visible BOOLEAN DEFAULT TRUE,
    
    -- 控制组件类型
    control_component VARCHAR(50),
    
    -- 排序
    sort_order INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_device_property (device_type, property_name),
    INDEX idx_device_type (device_type),
    INDEX idx_property_name (property_name),
    INDEX idx_property_type (property_type),
    INDEX idx_is_controllable (is_controllable),
    
    FOREIGN KEY (device_type) REFERENCES device_type_definitions(device_type) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备属性定义表';

-- ============================================
-- 15. 响应模板表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS response_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_code VARCHAR(100) NOT NULL UNIQUE,
    template_name VARCHAR(100) NOT NULL,
    
    -- 适用设备类型 (null表示通用)
    device_type VARCHAR(50),
    -- 适用操作类型
    action_type VARCHAR(50),
    -- 适用场景
    scenario VARCHAR(100),
    
    -- 响应内容模板
    response_template TEXT NOT NULL,
    -- 响应类型
    response_type ENUM('SUCCESS', 'ERROR', 'INFO', 'WARNING') DEFAULT 'SUCCESS',
    
    -- 优先级 (数字越大优先级越高)
    priority INT DEFAULT 0,
    -- 是否启用
    is_active BOOLEAN DEFAULT TRUE,
    
    -- 使用次数统计
    usage_count INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_template_code (template_code),
    INDEX idx_device_type (device_type),
    INDEX idx_action_type (action_type),
    INDEX idx_scenario (scenario),
    INDEX idx_response_type (response_type),
    INDEX idx_priority (priority),
    INDEX idx_is_active (is_active),
    
    FOREIGN KEY (device_type) REFERENCES device_type_definitions(device_type) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='响应模板表';

-- ============================================
-- 16. 语音指令模式表 (新增)
-- ============================================
CREATE TABLE IF NOT EXISTS voice_command_patterns (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pattern_code VARCHAR(100) NOT NULL UNIQUE,
    
    -- 匹配模式 (正则表达式或关键词)
    pattern TEXT NOT NULL,
    pattern_type ENUM('REGEX', 'KEYWORD', 'SIMILARITY') DEFAULT 'KEYWORD',
    
    -- 适用设备类型
    device_type VARCHAR(50),
    -- 识别出的意图
    intent VARCHAR(50) NOT NULL,
    -- 识别出的操作
    action VARCHAR(50),
    -- 默认参数
    default_parameters JSON,
    
    -- 匹配优先级
    priority INT DEFAULT 0,
    -- 匹配阈值 (对于相似度匹配)
    similarity_threshold DECIMAL(3,2) DEFAULT 0.80,
    
    -- 是否启用
    is_active BOOLEAN DEFAULT TRUE,
    -- 使用次数
    usage_count INT DEFAULT 0,
    -- 成功次数
    success_count INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_pattern_code (pattern_code),
    INDEX idx_device_type (device_type),
    INDEX idx_intent (intent),
    INDEX idx_action (action),
    INDEX idx_pattern_type (pattern_type),
    INDEX idx_priority (priority),
    INDEX idx_is_active (is_active),
    
    FOREIGN KEY (device_type) REFERENCES device_type_definitions(device_type) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='语音指令模式表';

-- ============================================
-- 17. 对话历史详细表 (增强版)
-- ============================================
CREATE TABLE IF NOT EXISTS conversation_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    
    -- 消息序列号
    sequence_number INT NOT NULL,
    
    -- 消息角色
    role ENUM('user', 'assistant', 'system') NOT NULL,
    
    -- 原始消息内容
    original_content TEXT,
    -- 处理后内容 (如语音识别结果)
    processed_content TEXT,
    
    -- 消息类型
    message_type ENUM('TEXT', 'VOICE', 'COMMAND', 'RESPONSE', 'ERROR', 'CLARIFICATION') DEFAULT 'TEXT',
    
    -- 关联指令
    command_id BIGINT,
    
    -- AI处理信息
    ai_model VARCHAR(50),
    ai_confidence DECIMAL(3,2),
    ai_intent VARCHAR(50),
    ai_response_json JSON,
    
    -- 上下文信息
    context_json JSON,
    
    -- 响应时间 (毫秒)
    response_time_ms INT,
    
    -- 是否成功处理
    is_successful BOOLEAN DEFAULT TRUE,
    error_message TEXT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_session_id (session_id),
    INDEX idx_sequence (session_id, sequence_number),
    INDEX idx_role (role),
    INDEX idx_message_type (message_type),
    INDEX idx_command_id (command_id),
    INDEX idx_created_at (created_at),
    INDEX idx_is_successful (is_successful),
    
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    FOREIGN KEY (command_id) REFERENCES command_records(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话历史详细表';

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
-- 插入设备类型定义
-- ============================================
INSERT INTO device_type_definitions (device_type, device_name, category, description, icon, property_definitions, default_properties) VALUES
('air_conditioner', '智能空调', 'ENVIRONMENT', '空调设备，支持温度调节、模式切换等功能', 'AirConditioner', 
 '[{"name":"temp","label":"温度","type":"range","min":16,"max":32,"unit":"°C"},{"name":"mode","label":"模式","type":"enum","options":["cool","heat","auto","fan","dry","sleep"]},{"name":"speed","label":"风速","type":"enum","options":["low","medium","high"]}]',
 '{"temp":26,"mode":"auto","speed":"medium"}'),
('ceiling_light', '智能顶灯', 'LIGHTING', '天花板照明设备，支持亮度调节', 'Light',
 '[{"name":"brightness","label":"亮度","type":"range","min":0,"max":100,"unit":"%"},{"name":"color","label":"颜色","type":"enum","options":["white","warm","cool"]}]',
 '{"brightness":80,"color":"white"}'),
('curtain', '智能窗帘', 'LIGHTING', '电动窗帘，支持开合度调节', 'Curtain',
 '[{"name":"openPercent","label":"开合度","type":"range","min":0,"max":100,"unit":"%"}]',
 '{"openPercent":0}'),
('smart_tv', '智能电视', 'ENTERTAINMENT', '电视设备，支持频道切换、音量调节', 'TV',
 '[{"name":"volume","label":"音量","type":"range","min":0,"max":100},{"name":"channel","label":"频道","type":"number"},{"name":"input","label":"输入源","type":"enum","options":["HDMI1","HDMI2","AV"]}]',
 '{"volume":60,"channel":1,"input":"HDMI1"}'),
('smart_speaker', '智能音箱', 'ENTERTAINMENT', '音响设备，支持音量调节、播放控制', 'Speaker',
 '[{"name":"volume","label":"音量","type":"range","min":0,"max":100},{"name":"playing","label":"播放状态","type":"boolean"}]',
 '{"volume":60,"playing":false}'),
('air_purifier', '空气净化器', 'ENVIRONMENT', '空气净化设备，支持风速调节', 'AirPurifier',
 '[{"name":"speed","label":"风速","type":"enum","options":["low","medium","high"]},{"name":"mode","label":"模式","type":"enum","options":["auto","sleep"]}]',
 '{"speed":"medium","mode":"auto"}'),
('humidifier', '加湿器', 'ENVIRONMENT', '加湿设备，支持湿度调节', 'Humidifier',
 '[{"name":"humidity","label":"湿度","type":"range","min":30,"max":80,"unit":"%"},{"name":"speed","label":"风速","type":"enum","options":["low","medium","high"]}]',
 '{"humidity":60,"speed":"medium"}'),
('smart_lock', '智能门锁', 'SECURITY', '智能门锁设备', 'Lock',
 '[{"name":"status","label":"状态","type":"enum","options":["locked","unlocked"],"readonly":true},{"name":"battery","label":"电量","type":"range","min":0,"max":100,"unit":"%","readonly":true}]',
 '{"status":"locked","battery":100}'),
('camera', '智能摄像头', 'SECURITY', '监控摄像头设备', 'Camera',
 '[{"name":"status","label":"状态","type":"enum","options":["recording","idle"]},{"name":"resolution","label":"分辨率","type":"enum","options":["1080p","4k"]}]',
 '{"status":"idle","resolution":"1080p"}')
ON DUPLICATE KEY UPDATE device_name=device_name;

-- ============================================
-- 插入响应模板
-- ============================================
INSERT INTO response_templates (template_code, template_name, device_type, action_type, scenario, response_template, response_type, priority) VALUES
-- 空调响应模板
('AC_TURN_ON_1', '空调开启响应1', 'air_conditioner', 'turn_on', NULL, '空调已开启，正在为您调节室温', 'SUCCESS', 1),
('AC_TURN_ON_2', '空调开启响应2', 'air_conditioner', 'turn_on', NULL, '空调启动了，稍等一下就会凉快起来', 'SUCCESS', 1),
('AC_TURN_ON_3', '空调开启响应3', 'air_conditioner', 'turn_on', NULL, '好的，空调已打开，正在制冷中', 'SUCCESS', 1),
('AC_TURN_OFF_1', '空调关闭响应1', 'air_conditioner', 'turn_off', NULL, '空调已关闭，节约能源从我做起', 'SUCCESS', 1),
('AC_TURN_OFF_2', '空调关闭响应2', 'air_conditioner', 'turn_off', NULL, '空调关掉了，需要时再叫我', 'SUCCESS', 1),
('AC_SET_TEMP_1', '空调调温响应1', 'air_conditioner', 'set_property', 'temperature', '温度已调节，马上就能感受到变化', 'SUCCESS', 1),
('AC_SET_TEMP_2', '空调调温响应2', 'air_conditioner', 'set_property', 'temperature', '空调温度设置好了，正在为您调节', 'SUCCESS', 1),
('AC_SET_TEMP_3', '空调调温响应3', 'air_conditioner', 'set_property', 'temperature', '温度调整完成，稍等一下就会舒适了', 'SUCCESS', 1),

-- 灯光响应模板
('LIGHT_TURN_ON_1', '灯光开启响应1', 'ceiling_light', 'turn_on', NULL, '灯已点亮，希望光线让您满意', 'SUCCESS', 1),
('LIGHT_TURN_ON_2', '灯光开启响应2', 'ceiling_light', 'turn_on', NULL, '灯光已开启，房间亮起来了', 'SUCCESS', 1),
('LIGHT_TURN_OFF_1', '灯光关闭响应1', 'ceiling_light', 'turn_off', NULL, '灯已熄灭，祝您休息愉快', 'SUCCESS', 1),
('LIGHT_TURN_OFF_2', '灯光关闭响应2', 'ceiling_light', 'turn_off', NULL, '灯光已关闭', 'SUCCESS', 1),
('LIGHT_SET_BRIGHTNESS_1', '灯光亮度调节1', 'ceiling_light', 'set_property', 'brightness', '亮度已调节，希望这个光线让您满意', 'SUCCESS', 1),
('LIGHT_SET_BRIGHTNESS_2', '灯光亮度调节2', 'ceiling_light', 'set_property', 'brightness', '灯光亮度调整好了', 'SUCCESS', 1),

-- 窗帘响应模板
('CURTAIN_OPEN_1', '窗帘开启响应1', 'curtain', 'turn_on', NULL, '窗帘已拉开，阳光照进来了', 'SUCCESS', 1),
('CURTAIN_OPEN_2', '窗帘开启响应2', 'curtain', 'turn_on', NULL, '窗帘打开了，享受美好景色吧', 'SUCCESS', 1),
('CURTAIN_CLOSE_1', '窗帘关闭响应1', 'curtain', 'turn_off', NULL, '窗帘已拉上，保护您的隐私', 'SUCCESS', 1),
('CURTAIN_CLOSE_2', '窗帘关闭响应2', 'curtain', 'turn_off', NULL, '窗帘关闭了，营造私密空间', 'SUCCESS', 1),
('CURTAIN_SET_1', '窗帘开合度调节1', 'curtain', 'set_property', 'openPercent', '窗帘位置已调整', 'SUCCESS', 1),
('CURTAIN_SET_2', '窗帘开合度调节2', 'curtain', 'set_property', 'openPercent', '窗帘开合度已调节好', 'SUCCESS', 1),

-- 通用响应模板
('GENERIC_TURN_ON', '通用开启响应', NULL, 'turn_on', NULL, '{device}已开启，希望您使用愉快', 'SUCCESS', 0),
('GENERIC_TURN_OFF', '通用关闭响应', NULL, 'turn_off', NULL, '{device}已关闭', 'SUCCESS', 0),
('GENERIC_SET_PROPERTY', '通用属性调节', NULL, 'set_property', NULL, '{device}已按您的要求调整', 'SUCCESS', 0),
('ERROR_UNKNOWN_COMMAND', '未知指令错误', NULL, NULL, 'error', '抱歉，我没有理解您的指令，请再说一次', 'ERROR', 0),
('ERROR_DEVICE_OFFLINE', '设备离线错误', NULL, NULL, 'offline', '设备当前离线，请检查设备连接', 'ERROR', 0)
ON DUPLICATE KEY UPDATE response_template=response_template;

-- ============================================
-- 插入语音指令模式
-- ============================================
INSERT INTO voice_command_patterns (pattern_code, pattern, pattern_type, device_type, intent, action, default_parameters, priority) VALUES
-- 空调温度调节模式
('AC_TEMP_SET', '(调到|设为|设置|改成|变成|调到|设定)(\\d+)(度|°)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp"}', 10),
('AC_TEMP_UP', '(再热|再暖|调高|温度高|热一点|暖一点)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp","adjust":2}', 9),
('AC_TEMP_DOWN', '(再冷|再凉|调低|温度低|冷一点|凉一点)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp","adjust":-2}', 9),
('AC_HOT_FEELING', '(好热|太热了|有点热|热死了|热啊|今天好热)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp","value":24}', 8),
('AC_COLD_FEELING', '(好冷|太冷了|有点冷|冷死了|冷啊|今天好冷)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp","value":28}', 8),

-- 灯光亮度调节模式
('LIGHT_BRIGHTNESS_SET', '(亮度|调到|设为|设置)(\\d+)', 'REGEX', 'ceiling_light', 'device_control', 'set_property', '{"property":"brightness"}', 10),
('LIGHT_BRIGHT_UP', '(再亮|调亮|亮一点)', 'REGEX', 'ceiling_light', 'device_control', 'set_property', '{"property":"brightness","adjust":20}', 9),
('LIGHT_BRIGHT_DOWN', '(再暗|调暗|暗一点)', 'REGEX', 'ceiling_light', 'device_control', 'set_property', '{"property":"brightness","adjust":-20}', 9),
('LIGHT_DARK_FEELING', '(太暗|有点黑|看不清|太黑了)', 'REGEX', 'ceiling_light', 'device_control', 'set_property', '{"property":"brightness","value":80}', 8),
('LIGHT_BRIGHT_FEELING', '(太亮|有点刺眼|光线太强)', 'REGEX', 'ceiling_light', 'device_control', 'set_property', '{"property":"brightness","value":40}', 8),

-- 窗帘控制模式
('CURTAIN_OPEN', '(打开窗帘|拉开窗帘|开窗帘)', 'REGEX', 'curtain', 'device_control', 'set_property', '{"property":"openPercent","value":100}', 10),
('CURTAIN_CLOSE', '(关闭窗帘|拉上窗帘|关窗帘)', 'REGEX', 'curtain', 'device_control', 'set_property', '{"property":"openPercent","value":0}', 10),
('CURTAIN_HALF', '(窗帘半开|窗帘半闭|开一半)', 'REGEX', 'curtain', 'device_control', 'set_property', '{"property":"openPercent","value":50}', 9),
('CURTAIN_MORE_OPEN', '(再开一点|开大一点)', 'REGEX', 'curtain', 'device_control', 'set_property', '{"property":"openPercent","adjust":20}', 8),
('CURTAIN_MORE_CLOSE', '(再关一点|关小一点)', 'REGEX', 'curtain', 'device_control', 'set_property', '{"property":"openPercent","adjust":-20}', 8),

-- 开关控制模式
('DEVICE_TURN_ON', '(打开|开|启动|开启)', 'KEYWORD', NULL, 'device_control', 'turn_on', '{}', 5),
('DEVICE_TURN_OFF', '(关闭|关|停止|关掉)', 'KEYWORD', NULL, 'device_control', 'turn_off', '{}', 5),

-- 语音识别容错模式
('AC_TEMP_VOICE_ERROR1', '(找到|收到|倒到|早到)(\\d+)(度|°)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp"}', 10),
('AC_TEMP_VOICE_ERROR2', '(\\d+)(度|°)', 'REGEX', 'air_conditioner', 'device_control', 'set_property', '{"property":"temp"}', 7)
ON DUPLICATE KEY UPDATE pattern=pattern;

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
