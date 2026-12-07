package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GatewayDao {
    @Query("SELECT * FROM routing_rules ORDER BY id ASC")
    fun getAllRoutingRules(): Flow<List<RoutingRuleEntity>>

    @Query("SELECT COUNT(*) FROM routing_rules")
    suspend fun getRoutingRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutingRules(rules: List<RoutingRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutingRule(rule: RoutingRuleEntity)

    @Update
    suspend fun updateRoutingRule(rule: RoutingRuleEntity)

    @Query("SELECT * FROM dlp_masking_rules ORDER BY id ASC")
    fun getAllDlpRules(): Flow<List<DlpMaskingRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDlpRules(rules: List<DlpMaskingRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDlpRule(rule: DlpMaskingRuleEntity)

    @Update
    suspend fun updateDlpRule(rule: DlpMaskingRuleEntity)

    @Query("SELECT * FROM egress_nodes ORDER BY id ASC")
    fun getAllEgressNodes(): Flow<List<EgressNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEgressNodes(nodes: List<EgressNodeEntity>)

    @Update
    suspend fun updateEgressNode(node: EgressNodeEntity)

    @Query("SELECT * FROM audit_vault_logs ORDER BY timestampEpochMs DESC")
    fun getAllAuditLogs(): Flow<List<AuditVaultLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditVaultLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditVaultLogEntity)

    @Query("SELECT * FROM token_usage_history ORDER BY recordedAtEpochMs DESC")
    fun getAllTokenUsageHistory(): Flow<List<TokenUsageHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTokenUsageHistoryBatch(records: List<TokenUsageHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTokenUsageRecord(record: TokenUsageHistoryEntity)
}
