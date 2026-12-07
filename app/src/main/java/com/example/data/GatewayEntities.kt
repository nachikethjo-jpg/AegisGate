package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "routing_rules")
data class RoutingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupName: String,
    val roleCode: String = "ROLE_ENTERPRISE",
    val modelTier: String = "PREMIUM_FRONTIER",
    val idpSource: String,
    val scimStatus: String,
    val primaryModel: String,
    val fallbackModel: String,
    val monthlyBudgetCapUsd: Double,
    val currentSpendUsd: Double,
    val warningThresholdPercent: Int = 80,
    val downgradeThresholdPercent: Int = 90,
    val tpmLimit: Int,
    val currentTpm: Int,
    val geoRingFence: String,
    val autoContextPruning: Boolean,
    val semanticCacheEnabled: Boolean,
    val zdrHeaderEnforced: Boolean,
    val circuitBreakerState: String
) {
    val budgetUsagePercent: Float
        get() = if (monthlyBudgetCapUsd > 0) {
            ((currentSpendUsd / monthlyBudgetCapUsd) * 100.0).toFloat().coerceIn(0f, 100f)
        } else 0f

    val isInWarningZone: Boolean
        get() = budgetUsagePercent >= warningThresholdPercent && budgetUsagePercent < downgradeThresholdPercent

    val isOverSmartRouteThreshold: Boolean
        get() = budgetUsagePercent >= downgradeThresholdPercent
}

@Entity(tableName = "dlp_masking_rules")
data class DlpMaskingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryName: String,
    val complianceFramework: String,
    val regexPattern: String,
    val syntheticPlaceholder: String,
    val severity: String,
    val isEnabled: Boolean,
    val interceptedCount: Int
)

@Entity(tableName = "egress_nodes")
data class EgressNodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val providerName: String,
    val regionCode: String,
    val failoverProvider: String,
    val activeKeyCount: Int,
    val keyRotationEpoch: Int,
    val status: String,
    val latencyMs: Int,
    val loadPercent: Int,
    val complianceBadge: String
)

@Entity(
    tableName = "audit_vault_logs",
    indices = [Index(value = ["employeeGroup"]), Index(value = ["timestampEpochMs"])]
)
data class AuditVaultLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestampEpochMs: Long,
    val employeeGroup: String,
    val regionNode: String,
    val rawPromptSnippet: String,
    val sanitizedPromptSnippet: String,
    val detectedDlpTokens: Int,
    val maskedEntitiesSummary: String,
    val originalTokens: Int,
    val finalTokens: Int,
    val requestedModel: String,
    val executedModel: String,
    val optimizationApplied: String,
    val estimatedSavingsUsd: Double,
    val zdrVerified: Boolean,
    val hsmSignatureHash: String,
    val aesGcmKeyId: String = "HSM-KEY-FIPS-140-3-PRIMARY"
)

@Entity(
    tableName = "token_usage_history",
    indices = [Index(value = ["employeeRole"]), Index(value = ["recordedAtEpochMs"])]
)
data class TokenUsageHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recordedAtEpochMs: Long,
    val employeeRole: String,
    val assignedModelTier: String,
    val executedModelName: String,
    val promptInputTokens: Int,
    val completionOutputTokens: Int,
    val prunedTokensSaved: Int,
    val cachedTokensSaved: Int,
    val preCallEstimatedCostUsd: Double,
    val postCallReconciledCostUsd: Double,
    val tpmSnapshot: Int,
    val wasSmartDowngraded: Boolean,
    val vaultEnvelopeCipher: String
)
