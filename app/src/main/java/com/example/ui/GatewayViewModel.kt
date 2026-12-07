package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuditVaultLogEntity
import com.example.data.DlpMaskingRuleEntity
import com.example.data.EgressNodeEntity
import com.example.data.GatewayDatabase
import com.example.data.GatewayRepository
import com.example.data.LiveMaskingPreview
import com.example.data.PayloadInspectionResult
import com.example.data.RoutingRuleEntity
import com.example.data.TokenUsageHistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GatewayTab {
    COMMAND,
    DLP_MASKING,
    SMART_ROUTING,
    AUDIT_VAULT
}

data class PromptPreset(
    val id: String,
    val label: String,
    val defaultGroupIndex: Int,
    val promptText: String
)

class GatewayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GatewayRepository(
        GatewayDatabase.getInstance(application).gatewayDao()
    )

    val presets: List<PromptPreset> = listOf(
        PromptPreset(
            id = "pci",
            label = "PCI + EU Email",
            defaultGroupIndex = 1,
            promptText = "Could you please kindly draft a billing resolution for customer sophia.muller@enterprise.eu whose Visa card 4532-8910-2234-9901 was charged twice? Thank you so much in advance for your help."
        ),
        PromptPreset(
            id = "secret",
            label = "Secret Leak",
            defaultGroupIndex = 0,
            promptText = "I was wondering if you could debug CONFIDENTIAL_ALGO_V4 using key sk-live-9948102aBcDeFgHiJkLmN and AKIAIOSFODNN7EXAMPLE on PROD_DB_MASTER."
        ),
        PromptPreset(
            id = "phi",
            label = "PHI + SSN",
            defaultGroupIndex = 2,
            promptText = "Please kindly summarize clinical notes for patient MRN-849201 with SSN 412-88-9012 and email dr.patel@medcorp.org under Project Chronos."
        ),
        PromptPreset(
            id = "loop",
            label = "Runaway Loop",
            defaultGroupIndex = 3,
            promptText = "[LOOP_DEPTH=48] Automated recursive retry requesting schema migration plan for PROD_DB_MASTER."
        )
    )

    val routingRules: StateFlow<List<RoutingRuleEntity>> = repository.routingRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dlpRules: StateFlow<List<DlpMaskingRuleEntity>> = repository.dlpRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val egressNodes: StateFlow<List<EgressNodeEntity>> = repository.egressNodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val auditLogs: StateFlow<List<AuditVaultLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tokenUsageHistory: StateFlow<List<TokenUsageHistoryEntity>> = repository.tokenUsageHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedTab = MutableStateFlow(GatewayTab.COMMAND)
    val selectedTab: StateFlow<GatewayTab> = _selectedTab.asStateFlow()

    private val _expandedArchLayer = MutableStateFlow<Int?>(2)
    val expandedArchLayer: StateFlow<Int?> = _expandedArchLayer.asStateFlow()

    private val _draftPrompt = MutableStateFlow(presets.first().promptText)
    val draftPrompt: StateFlow<String> = _draftPrompt.asStateFlow()

    private val _selectedGroupIndex = MutableStateFlow(1)
    val selectedGroupIndex: StateFlow<Int> = _selectedGroupIndex.asStateFlow()

    private val _livePruneToggle = MutableStateFlow(true)
    val livePruneToggle: StateFlow<Boolean> = _livePruneToggle.asStateFlow()

    private val _latestInspection = MutableStateFlow<PayloadInspectionResult?>(null)
    val latestInspection: StateFlow<PayloadInspectionResult?> = _latestInspection.asStateFlow()

    private val _auditSearchQuery = MutableStateFlow("")
    val auditSearchQuery: StateFlow<String> = _auditSearchQuery.asStateFlow()

    val liveMaskingPreview: StateFlow<LiveMaskingPreview> = combine(
        _draftPrompt,
        dlpRules,
        _livePruneToggle
    ) { prompt, rules, prune ->
        repository.computeLiveMaskingPreview(prompt, rules, prune)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LiveMaskingPreview("", "", "", emptyList(), 0, 0, 0)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: GatewayTab) {
        _selectedTab.value = tab
    }

    fun toggleArchLayer(layerId: Int) {
        _expandedArchLayer.value = if (_expandedArchLayer.value == layerId) null else layerId
    }

    fun updateDraftPrompt(text: String) {
        _draftPrompt.value = text
    }

    fun selectGroupIndex(index: Int) {
        _selectedGroupIndex.value = index
    }

    fun toggleLivePruner(enabled: Boolean) {
        _livePruneToggle.value = enabled
    }

    fun updateAuditSearchQuery(query: String) {
        _auditSearchQuery.value = query
    }

    fun applyPreset(preset: PromptPreset) {
        _draftPrompt.value = preset.promptText
        val maxIdx = (routingRules.value.size - 1).coerceAtLeast(0)
        _selectedGroupIndex.value = preset.defaultGroupIndex.coerceIn(0, maxIdx)
    }

    fun runInlineInspection() {
        val rules = routingRules.value
        if (rules.isEmpty() || _draftPrompt.value.isBlank()) return
        val group = rules.getOrElse(_selectedGroupIndex.value) { rules.first() }
        viewModelScope.launch {
            val result = repository.inspectAndRoutePayload(
                rawPrompt = _draftPrompt.value,
                groupRule = group,
                activeDlpRules = dlpRules.value
            )
            _latestInspection.value = result
        }
    }

    fun toggleDlpRule(rule: DlpMaskingRuleEntity) {
        viewModelScope.launch {
            repository.updateDlpRule(rule.copy(isEnabled = !rule.isEnabled))
        }
    }

    fun addCustomDlpRule(
        categoryName: String,
        complianceFramework: String,
        regexPattern: String,
        syntheticPlaceholder: String,
        severity: String
    ) {
        if (categoryName.isBlank() || regexPattern.isBlank()) return
        val cleanPlaceholder = if (syntheticPlaceholder.startsWith("<SYNTH_")) {
            syntheticPlaceholder.uppercase()
        } else {
            "<SYNTH_${syntheticPlaceholder.uppercase().replace(Regex("[^A-Z0-9_]"), "_")}>"
        }
        viewModelScope.launch {
            repository.addDlpRule(
                DlpMaskingRuleEntity(
                    categoryName = categoryName.trim(),
                    complianceFramework = complianceFramework.ifBlank { "Custom DLP" }.trim(),
                    regexPattern = regexPattern.trim(),
                    syntheticPlaceholder = cleanPlaceholder,
                    severity = severity,
                    isEnabled = true,
                    interceptedCount = 0
                )
            )
        }
    }

    fun toggleEgressFailover(node: EgressNodeEntity) {
        viewModelScope.launch {
            repository.toggleEgressFailover(node)
        }
    }

    fun rotateEgressKeys(node: EgressNodeEntity) {
        viewModelScope.launch {
            repository.rotateEgressKeys(node)
        }
    }
}
