package com.company.smarthome.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "automation_rules")
data class LumoraAutomationRuleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val triggerType: String,
    val triggerCondition: String,
    val actions: String,
    val enabled: Boolean,
    val createdAt: Long
)
