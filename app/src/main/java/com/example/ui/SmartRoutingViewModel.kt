package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GatewayDatabase
import com.example.data.GatewayRepository
import com.example.data.RoutingRuleEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AiModelTier(
    val displayLabel: String,
    val defaultPrimaryModel: String,
    val defaultFallbackModel: String
) {
    PREMIUM_FRONTIER("Premium Frontier", "Claude 3.7 Sonnet", "Claude 3.5 Haiku"),
    BALANCED_ENTERPRISE("Balanced Enterprise", "DeepSeek-R1 Enterprise", "Qwen-2.5-Coder-32B"),
    EFFICIENT_LOW_COST("Efficient Low-Cost", "GPT-4o (Azure)", "GPT-4o-mini (Azure)"),
    SOVEREIGN_RING_FENCED("Sovereign EU", "Mistral Large 2 (EU)", "Llama-3.3-70B (Frankfurt)");

    companion object {
        fun fromCode(code: String): AiModelTier =
            entries.firstOrNull { it.name == code } ?: BALANCED_ENTERPRISE
    }
}

data class RoleModelBudgetMapping(
    val entity: RoutingRuleEntity,
    val tier: AiModelTier
) {
    val activeVerdict: String
        get() = when {
            entity.circuitBreakerState == "TRIPPED" -> "PAUSED • CIRCUIT BREAKER"
            entity.isOverSmartRouteThreshold -> "SMART DOWNGRADED -> ${entity.fallbackModel}"
            entity.isInWarningZone -> "WARNING ZONE • PRUNER ARMED"
            else -> "PRIMARY TIER OPTIMAL"
        }
}

data class SmartRoutingMatrixSummary(
    val totalGroups: Int = 0,
    val smartDowngradedCount: Int = 0,
    val trippedCircuitBreakers: Int = 0,
    val totalMonthlyCapUsd: Double = 0.0,
    val totalCurrentSpendUsd: Double = 0.0
)

class SmartRoutingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GatewayRepository(
        GatewayDatabase.getInstance(application).gatewayDao()
    )

    private val _selectedTierFilter = MutableStateFlow<AiModelTier?>(null)
    val selectedTierFilter: StateFlow<AiModelTier?> = _selectedTierFilter.asStateFlow()

    val allMappings: StateFlow<List<RoleModelBudgetMapping>> = repository.routingRules
        .map { rules -> rules.map { RoleModelBudgetMapping(it, AiModelTier.fromCode(it.modelTier)) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredMappings: StateFlow<List<RoleModelBudgetMapping>> = combine(
        allMappings,
        _selectedTierFilter
    ) { mappings, filter ->
        if (filter == null) mappings else mappings.filter { it.tier == filter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val matrixSummary: StateFlow<SmartRoutingMatrixSummary> = allMappings
        .map { list ->
            SmartRoutingMatrixSummary(
                totalGroups = list.size,
                smartDowngradedCount = list.count { it.entity.isOverSmartRouteThreshold },
                trippedCircuitBreakers = list.count { it.entity.circuitBreakerState == "TRIPPED" },
                totalMonthlyCapUsd = list.sumOf { it.entity.monthlyBudgetCapUsd },
                totalCurrentSpendUsd = list.sumOf { it.entity.currentSpendUsd }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SmartRoutingMatrixSummary())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setTierFilter(tier: AiModelTier?) {
        _selectedTierFilter.value = tier
    }

    fun simulateSpendPercent(rule: RoutingRuleEntity, percent: Int) {
        val targetSpend = (rule.monthlyBudgetCapUsd * percent) / 100.0
        viewModelScope.launch {
            repository.updateRoutingRule(rule.copy(currentSpendUsd = targetSpend))
        }
    }

    fun toggleCircuitBreaker(rule: RoutingRuleEntity) {
        val next = if (rule.circuitBreakerState == "TRIPPED") "ACTIVE" else "TRIPPED"
        viewModelScope.launch {
            repository.updateRoutingRule(rule.copy(circuitBreakerState = next))
        }
    }

    fun updateRolePolicy(
        rule: RoutingRuleEntity,
        tier: AiModelTier,
        monthlyCapUsd: Double,
        tpmLimit: Int,
        warningThreshold: Int,
        downgradeThreshold: Int
    ) {
        viewModelScope.launch {
            repository.updateRoutingRule(
                rule.copy(
                    modelTier = tier.name,
                    primaryModel = tier.defaultPrimaryModel,
                    fallbackModel = tier.defaultFallbackModel,
                    monthlyBudgetCapUsd = monthlyCapUsd.coerceAtLeast(500.0),
                    tpmLimit = tpmLimit.coerceAtLeast(10_000),
                    warningThresholdPercent = warningThreshold.coerceIn(50, 90),
                    downgradeThresholdPercent = downgradeThreshold.coerceIn(60, 100)
                )
            )
        }
    }

    fun addRoleMapping(
        groupName: String,
        roleCode: String,
        tier: AiModelTier,
        monthlyCapUsd: Double,
        tpmLimit: Int,
        geoRingFence: String
    ) {
        if (groupName.isBlank()) return
        viewModelScope.launch {
            repository.addRoutingRule(
                RoutingRuleEntity(
                    groupName = groupName.trim(),
                    roleCode = roleCode.trim().uppercase().ifBlank { "ROLE_CUSTOM" },
                    modelTier = tier.name,
                    idpSource = "Okta SSO + SCIM",
                    scimStatus = "SYNCED (Active)",
                    primaryModel = tier.defaultPrimaryModel,
                    fallbackModel = tier.defaultFallbackModel,
                    monthlyBudgetCapUsd = monthlyCapUsd.coerceAtLeast(500.0),
                    currentSpendUsd = monthlyCapUsd * 0.2,
                    warningThresholdPercent = 80,
                    downgradeThresholdPercent = 90,
                    tpmLimit = tpmLimit.coerceAtLeast(10_000),
                    currentTpm = (tpmLimit * 0.2).toInt(),
                    geoRingFence = geoRingFence.ifBlank { "EU-Central (Frankfurt) GDPR" },
                    autoContextPruning = true,
                    semanticCacheEnabled = true,
                    zdrHeaderEnforced = true,
                    circuitBreakerState = "ACTIVE"
                )
            )
        }
    }
}
