package com.company.smarthome.ui.devicecontrol

/**
 * 设备状态翻译工具
 * 将英文的状态键和值转换为中文显示
 */
object DeviceStateTranslator {
    
    /**
     * 状态键的中文映射
     */
    private val keyTranslations = mapOf(
        // 通用状态
        "status" to "状态",
        "power" to "电源",
        "online" to "在线状态",
        "running" to "运行状态",
        
        // 灯光相关
        "brightness" to "亮度",
        "color" to "颜色",
        "color_temp" to "色温",
        "mode" to "模式",
        
        // 温度相关
        "temperature" to "温度",
        "target_temperature" to "目标温度",
        "current_temperature" to "当前温度",
        
        // 空调相关
        "fan_speed" to "风速",
        "swing" to "摆风",
        
        // 湿度相关
        "humidity" to "湿度",
        "target_humidity" to "目标湿度",
        
        // 空气质量
        "pm25" to "PM2.5",
        "pm10" to "PM10",
        "co2" to "二氧化碳",
        "tvoc" to "TVOC",
        "aqi" to "空气质量指数",
        
        // 安防相关
        "locked" to "锁定状态",
        "motion_detected" to "运动检测",
        "door_open" to "门状态",
        "smoke_detected" to "烟雾检测",
        "water_leak" to "漏水检测",
        "alarm" to "警报",
        
        // 家电相关
        "washing_mode" to "洗涤模式",
        "remaining_time" to "剩余时间",
        "water_temperature" to "水温",
        "spin_speed" to "转速",
        
        // 其他
        "battery" to "电量",
        "signal_strength" to "信号强度",
        "last_update" to "最后更新"
    )
    
    /**
     * 状态值的中文映射
     */
    private val valueTranslations = mapOf(
        // 开关状态
        "on" to "开启",
        "off" to "关闭",
        "true" to "是",
        "false" to "否",
        
        // 在线状态
        "online" to "在线",
        "offline" to "离线",
        
        // 运行状态
        "running" to "运行中",
        "stopped" to "已停止",
        "idle" to "空闲",
        "paused" to "已暂停",
        
        // 锁定状态
        "locked" to "已锁定",
        "unlocked" to "已解锁",
        
        // 门状态
        "open" to "打开",
        "closed" to "关闭",
        
        // 检测状态
        "detected" to "检测到",
        "not_detected" to "未检测到",
        
        // 模式
        "auto" to "自动",
        "manual" to "手动",
        "cool" to "制冷",
        "heat" to "制热",
        "fan" to "送风",
        "dry" to "除湿",
        
        // 风速
        "low" to "低速",
        "medium" to "中速",
        "high" to "高速",
        
        // 洗涤模式
        "normal" to "标准",
        "quick" to "快洗",
        "delicate" to "轻柔",
        "heavy" to "强力"
    )
    
    /**
     * 翻译状态键
     */
    fun translateKey(key: String): String {
        return keyTranslations[key.lowercase()] ?: key
    }
    
    /**
     * 翻译状态值
     */
    fun translateValue(value: Any): String {
        val valueStr = value.toString().lowercase()
        
        // 如果是数字,添加适当的单位
        return when {
            // 检查是否是已知的翻译值
            valueTranslations.containsKey(valueStr) -> valueTranslations[valueStr]!!
            
            // 温度值
            valueStr.matches(Regex("\\d+(\\.\\d+)?")) && value.toString().toDoubleOrNull() != null -> {
                val num = value.toString().toDouble()
                when {
                    num in 0.0..100.0 && num % 1 == 0.0 -> "${num.toInt()}%" // 可能是百分比
                    num in 10.0..50.0 -> "${num}°C" // 可能是温度
                    else -> value.toString()
                }
            }
            
            // 布尔值
            valueStr == "true" -> "是"
            valueStr == "false" -> "否"
            
            // 默认返回原值
            else -> value.toString()
        }
    }
    
    /**
     * 翻译整个状态映射
     */
    fun translateState(state: Map<String, Any>): List<Pair<String, String>> {
        return state.map { (key, value) ->
            translateKey(key) to translateValue(value)
        }.sortedBy { it.first } // 按键名排序
    }
}
