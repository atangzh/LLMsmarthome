package com.company.smarthome.core.data.local.dao

import androidx.room.*
import com.company.smarthome.core.data.local.entity.LumoraAutomationRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LumoraAutomationDao {
    @Query("SELECT * FROM automation_rules")
    fun getAllRules(): Flow<List<LumoraAutomationRuleEntity>>

    @Query("SELECT * FROM automation_rules WHERE id = :ruleId")
    suspend fun getRule(ruleId: String): LumoraAutomationRuleEntity?

    @Query("SELECT * FROM automation_rules WHERE enabled = 1")
    fun getEnabledRules(): Flow<List<LumoraAutomationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: LumoraAutomationRuleEntity)

    @Delete
    suspend fun deleteRule(rule: LumoraAutomationRuleEntity)

    @Query("UPDATE automation_rules SET enabled = :enabled WHERE id = :ruleId")
    suspend fun updateRuleEnabled(ruleId: String, enabled: Boolean)
}
