package com.example.data

import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

data class DetectedMaskMatch(
    val categoryName: String,
    val complianceFramework: String,
    val rawMatchedValue: String,
    val placeholderToken: String,
    val severity: String
)

data class LiveMaskingPreview(
    val rawText: String,
    val maskedText: String,
    val prunedAndMaskedText: String,
    val detectedMatches: List<DetectedMaskMatch>,
    val rawTokenEstimate: Int,
    val postMaskAndPruneTokenEstimate: Int,
    val tokensSavedCount: Int
)

data class PayloadInspectionResult(
    val originalPrompt: String,
    val maskedAndPrunedPrompt: String,
    val matchedDlpRules: List<Pair<String, String>>,
    val originalTokens: Int,
    val prunedTokens: Int,
    val finalTokensCharged: Int,
    val requestedModel: String,
    val executedModel: String,
    val wasSmartDowngraded: Boolean,
    val wasContextPruned: Boolean,
    val wasSemanticCacheHit: Boolean,
    val wasCircuitBroken: Boolean,
    val geoNodeUsed: String,
    val zdrHeaderAttached: Boolean,
    val estimatedCostUsd: Double,
    val costSavedUsd: Double,
    val hsmHash: String,
    val optimizationSummary: String
)

class GatewayRepository(private val dao: GatewayDao) {

    val routingRules: Flow<List<RoutingRuleEntity>> = dao.getAllRoutingRules()
    val dlpRules: Flow<List<DlpMaskingRuleEntity>> = dao.getAllDlpRules()
    val egressNodes: Flow<List<EgressNodeEntity>> = dao.getAllEgressNodes()
    val auditLogs: Flow<List<AuditVaultLogEntity>> = dao.getAllAuditLogs()
    val tokenUsageHistory: Flow<List<TokenUsageHistoryEntity>> = dao.getAllTokenUsageHistory()

    private val semanticCacheMemory = mutableMapOf<String, PayloadInspectionResult>()

    private val conversationalFluffPhrases = listOf(
        "could you please kindly",
        "please kindly",
        "as an ai language model",
        "thank you so much in advance for your help",
        "i was wondering if you could",
        "if it is not too much trouble",
        "basically what i need is"
    )

    fun computeLiveMaskingPreview(
        rawText: String,
        activeDlpRules: List<DlpMaskingRuleEntity>,
        enableContextPruning: Boolean
    ): LiveMaskingPreview {
        if (rawText.isBlank()) {
            return LiveMaskingPreview("", "", "", emptyList(), 0, 0, 0)
        }

        var workingText = rawText
        val matchesList = mutableListOf<DetectedMaskMatch>()

        for (rule in activeDlpRules.filter { it.isEnabled }) {
            try {
                val regex = Regex(rule.regexPattern, RegexOption.IGNORE_CASE)
                val found = regex.findAll(workingText).toList()
                for (match in found) {
                    matchesList.add(
                        DetectedMaskMatch(
                            categoryName = rule.categoryName,
                            complianceFramework = rule.complianceFramework,
                            rawMatchedValue = match.value,
                            placeholderToken = rule.syntheticPlaceholder,
                            severity = rule.severity
                        )
                    )
                }
                if (found.isNotEmpty()) {
                    workingText = regex.replace(workingText, rule.syntheticPlaceholder)
                }
            } catch (_: Exception) {
                // Skip invalid custom regex
            }
        }

        var prunedText = workingText
        if (enableContextPruning) {
            for (phrase in conversationalFluffPhrases) {
                prunedText = prunedText.replace(Regex(phrase, RegexOption.IGNORE_CASE), "")
            }
            prunedText = prunedText.replace(Regex("""\s+"""), " ").trim()
        }

        val rawTokens = ((rawText.length / 3.6).toInt().coerceAtLeast(4)) + 12
        val finalTokens = if (enableContextPruning && prunedText.length < workingText.length) {
            ((prunedText.length / 3.8).toInt().coerceAtLeast(4)) + 8
        } else {
            ((workingText.length / 3.6).toInt().coerceAtLeast(4)) + 12
        }

        return LiveMaskingPreview(
            rawText = rawText,
            maskedText = workingText,
            prunedAndMaskedText = prunedText,
            detectedMatches = matchesList,
            rawTokenEstimate = rawTokens,
            postMaskAndPruneTokenEstimate = finalTokens.coerceAtMost(rawTokens),
            tokensSavedCount = (rawTokens - finalTokens).coerceAtLeast(0)
        )
    }

    suspend fun ensureSeeded() {
        if (dao.getRoutingRuleCount() > 0) return

        dao.insertRoutingRules(
            listOf(
                RoutingRuleEntity(
                    groupName = "R&D Core AI Engineering",
                    roleCode = "ROLE_RND_PRINCIPAL",
                    modelTier = "PREMIUM_FRONTIER",
                    idpSource = "Okta SSO + SCIM",
                    scimStatus = "SYNCED (412 seats)",
                    primaryModel = "Claude 3.7 Sonnet",
                    fallbackModel = "Claude 3.5 Haiku",
                    monthlyBudgetCapUsd = 25000.0,
                    currentSpendUsd = 21450.0,
                    warningThresholdPercent = 80,
                    downgradeThresholdPercent = 90,
                    tpmLimit = 180000,
                    currentTpm = 142000,
                    geoRingFence = "US-East (Virginia) SOC2",
                    autoContextPruning = true,
                    semanticCacheEnabled = true,
                    zdrHeaderEnforced = true,
                    circuitBreakerState = "ACTIVE"
                ),
                RoutingRuleEntity(
                    groupName = "Global Customer Support",
                    roleCode = "ROLE_SUPPORT_AGENT",
                    modelTier = "EFFICIENT_LOW_COST",
                    idpSource = "Microsoft Entra ID",
                    scimStatus = "SYNCED (1,280 seats)",
                    primaryModel = "GPT-4o (Azure)",
                    fallbackModel = "GPT-4o-mini (Azure)",
                    monthlyBudgetCapUsd = 8000.0,
                    currentSpendUsd = 7860.0,
                    warningThresholdPercent = 75,
                    downgradeThresholdPercent = 90,
                    tpmLimit = 90000,
                    currentTpm = 68400,
                    geoRingFence = "EU-Central (Frankfurt) GDPR",
                    autoContextPruning = true,
                    semanticCacheEnabled = true,
                    zdrHeaderEnforced = true,
                    circuitBreakerState = "ACTIVE"
                ),
                RoutingRuleEntity(
                    groupName = "EU Legal & M&A Advisory",
                    roleCode = "ROLE_EU_COUNSEL",
                    modelTier = "SOVEREIGN_RING_FENCED",
                    idpSource = "Okta Verify Zero-Trust",
                    scimStatus = "SYNCED (94 seats)",
                    primaryModel = "Mistral Large 2 (EU)",
                    fallbackModel = "Llama-3.3-70B (Frankfurt)",
                    monthlyBudgetCapUsd = 15000.0,
                    currentSpendUsd = 6200.0,
                    warningThresholdPercent = 85,
                    downgradeThresholdPercent = 95,
                    tpmLimit = 60000,
                    currentTpm = 19500,
                    geoRingFence = "EU-Central (Frankfurt) GDPR",
                    autoContextPruning = false,
                    semanticCacheEnabled = false,
                    zdrHeaderEnforced = true,
                    circuitBreakerState = "ACTIVE"
                ),
                RoutingRuleEntity(
                    groupName = "Autonomous CI/CD Agents",
                    roleCode = "ROLE_DEVSECOPS_BOT",
                    modelTier = "BALANCED_ENTERPRISE",
                    idpSource = "Ping Identity Workload",
                    scimStatus = "SYNCED (68 bots)",
                    primaryModel = "DeepSeek-R1 Enterprise",
                    fallbackModel = "Qwen-2.5-Coder-32B",
                    monthlyBudgetCapUsd = 12000.0,
                    currentSpendUsd = 11910.0,
                    warningThresholdPercent = 80,
                    downgradeThresholdPercent = 90,
                    tpmLimit = 250000,
                    currentTpm = 248900,
                    geoRingFence = "US-West (Oregon) FedRAMP",
                    autoContextPruning = true,
                    semanticCacheEnabled = true,
                    zdrHeaderEnforced = true,
                    circuitBreakerState = "TRIPPED"
                )
            )
        )

        dao.insertDlpRules(
            listOf(
                DlpMaskingRuleEntity(
                    categoryName = "PCI-DSS Payment Card (PAN)",
                    complianceFramework = "PCI-DSS v4.0",
                    regexPattern = """\b(?:\d[ -]*?){13,16}\b""",
                    syntheticPlaceholder = "<SYNTH_PCI_PAN_8842>",
                    severity = "CRITICAL",
                    isEnabled = true,
                    interceptedCount = 1428
                ),
                DlpMaskingRuleEntity(
                    categoryName = "PII National ID / US SSN",
                    complianceFramework = "GDPR / CCPA",
                    regexPattern = """\b\d{3}-\d{2}-\d{4}\b""",
                    syntheticPlaceholder = "<SYNTH_PII_SSN_091A>",
                    severity = "CRITICAL",
                    isEnabled = true,
                    interceptedCount = 3190
                ),
                DlpMaskingRuleEntity(
                    categoryName = "Cloud & API Secret Keys",
                    complianceFramework = "Zero-Trust DLP",
                    regexPattern = """(?:sk-[a-zA-Z0-9_-]{10,}|AKIA[0-9A-Z]{12,}|ghp_[a-zA-Z0-9]{10,})""",
                    syntheticPlaceholder = "<SYNTH_HSM_SECRET_VAULT>",
                    severity = "CRITICAL",
                    isEnabled = true,
                    interceptedCount = 892
                ),
                DlpMaskingRuleEntity(
                    categoryName = "PHI Clinical Record & MRN",
                    complianceFramework = "HIPAA / GDPR",
                    regexPattern = """\bMRN-\d{5,8}\b""",
                    syntheticPlaceholder = "<SYNTH_PHI_PATIENT_MRN>",
                    severity = "HIGH",
                    isEnabled = true,
                    interceptedCount = 614
                ),
                DlpMaskingRuleEntity(
                    categoryName = "Corporate Email & Identity",
                    complianceFramework = "GDPR / PIPL",
                    regexPattern = """[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}""",
                    syntheticPlaceholder = "<SYNTH_CORP_EMAIL_ID>",
                    severity = "MEDIUM",
                    isEnabled = true,
                    interceptedCount = 9410
                ),
                DlpMaskingRuleEntity(
                    categoryName = "Proprietary IP & M&A Codename",
                    complianceFramework = "Trade Secret Shield",
                    regexPattern = """\b(?:Project[ _-]?Chronos|CONFIDENTIAL_ALGO_V4|PROD_DB_MASTER)\b""",
                    syntheticPlaceholder = "<SYNTH_IP_CODENAME_X9>",
                    severity = "HIGH",
                    isEnabled = true,
                    interceptedCount = 407
                )
            )
        )

        dao.insertEgressNodes(
            listOf(
                EgressNodeEntity(
                    providerName = "Azure OpenAI Enterprise",
                    regionCode = "US-East (Virginia)",
                    failoverProvider = "AWS Bedrock (US-East)",
                    activeKeyCount = 12,
                    keyRotationEpoch = 48,
                    status = "HEALTHY",
                    latencyMs = 38,
                    loadPercent = 64,
                    complianceBadge = "SOC2 Type II • ZDR"
                ),
                EgressNodeEntity(
                    providerName = "AWS Bedrock Anthropic",
                    regionCode = "EU-Central (Frankfurt)",
                    failoverProvider = "Mistral Sovereign EU",
                    activeKeyCount = 8,
                    keyRotationEpoch = 31,
                    status = "HEALTHY",
                    latencyMs = 41,
                    loadPercent = 52,
                    complianceBadge = "GDPR Ring-Fenced • ZDR"
                ),
                EgressNodeEntity(
                    providerName = "Azure OpenAI APAC",
                    regionCode = "AP-East (Singapore)",
                    failoverProvider = "GCP Vertex AI (SG)",
                    activeKeyCount = 6,
                    keyRotationEpoch = 19,
                    status = "RATE_LIMITED",
                    latencyMs = 64,
                    loadPercent = 91,
                    complianceBadge = "PIPL • MAS-TRM • ZDR"
                )
            )
        )

        val now = System.currentTimeMillis()
        dao.insertAuditLogs(
            listOf(
                AuditVaultLogEntity(
                    timestampEpochMs = now - 45_000L,
                    employeeGroup = "Global Customer Support",
                    regionNode = "EU-Central (Frankfurt) GDPR",
                    rawPromptSnippet = "Refund request for user klaus.weber@corp.eu card 4532-8910-2234-9901 SSN 412-88-9012.",
                    sanitizedPromptSnippet = "Refund request for user <SYNTH_CORP_EMAIL_ID> card <SYNTH_PCI_PAN_8842> SSN <SYNTH_PII_SSN_091A>.",
                    detectedDlpTokens = 3,
                    maskedEntitiesSummary = "PCI-DSS Card, PII SSN, Corporate Email",
                    originalTokens = 420,
                    finalTokens = 285,
                    requestedModel = "GPT-4o (Azure)",
                    executedModel = "GPT-4o-mini (Azure)",
                    optimizationApplied = "Smart Model Downgrade (98% Cap) + Context Pruned (-32%)",
                    estimatedSavingsUsd = 0.048,
                    zdrVerified = true,
                    hsmSignatureHash = "HSM-SHA256:9f84c2a1e77b09d3812f"
                ),
                AuditVaultLogEntity(
                    timestampEpochMs = now - 180_000L,
                    employeeGroup = "R&D Core AI Engineering",
                    regionNode = "US-East (Virginia) SOC2",
                    rawPromptSnippet = "Optimize CONFIDENTIAL_ALGO_V4 using key sk-live-9948102aBcDeFgHiJkLmN in staging.",
                    sanitizedPromptSnippet = "Optimize <SYNTH_IP_CODENAME_X9> using key <SYNTH_HSM_SECRET_VAULT> in staging.",
                    detectedDlpTokens = 2,
                    maskedEntitiesSummary = "Proprietary IP Codename, Cloud API Secret Key",
                    originalTokens = 1280,
                    finalTokens = 910,
                    requestedModel = "Claude 3.7 Sonnet",
                    executedModel = "Claude 3.7 Sonnet",
                    optimizationApplied = "Dynamic Prompt Pruner (-29% tokens, 85% Warning Zone)",
                    estimatedSavingsUsd = 0.031,
                    zdrVerified = true,
                    hsmSignatureHash = "HSM-SHA256:3c71b094d2e8a1654f90"
                )
            )
        )

        dao.insertTokenUsageHistoryBatch(
            listOf(
                TokenUsageHistoryEntity(
                    recordedAtEpochMs = now - 45_000L,
                    employeeRole = "Global Customer Support (ROLE_SUPPORT_AGENT)",
                    assignedModelTier = "EFFICIENT_LOW_COST",
                    executedModelName = "GPT-4o-mini (Azure)",
                    promptInputTokens = 285,
                    completionOutputTokens = 190,
                    prunedTokensSaved = 135,
                    cachedTokensSaved = 0,
                    preCallEstimatedCostUsd = 0.062,
                    postCallReconciledCostUsd = 0.014,
                    tpmSnapshot = 68400,
                    wasSmartDowngraded = true,
                    vaultEnvelopeCipher = "AES-256-GCM:HSM-SLOT-01#a8f4"
                ),
                TokenUsageHistoryEntity(
                    recordedAtEpochMs = now - 180_000L,
                    employeeRole = "R&D Core AI Engineering (ROLE_RND_PRINCIPAL)",
                    assignedModelTier = "PREMIUM_FRONTIER",
                    executedModelName = "Claude 3.7 Sonnet",
                    promptInputTokens = 910,
                    completionOutputTokens = 640,
                    prunedTokensSaved = 370,
                    cachedTokensSaved = 0,
                    preCallEstimatedCostUsd = 0.098,
                    postCallReconciledCostUsd = 0.067,
                    tpmSnapshot = 142000,
                    wasSmartDowngraded = false,
                    vaultEnvelopeCipher = "AES-256-GCM:HSM-SLOT-01#c391"
                )
            )
        )
    }

    suspend fun updateRoutingRule(rule: RoutingRuleEntity) = dao.updateRoutingRule(rule)
    suspend fun addRoutingRule(rule: RoutingRuleEntity) = dao.insertRoutingRule(rule)
    suspend fun updateDlpRule(rule: DlpMaskingRuleEntity) = dao.updateDlpRule(rule)
    suspend fun addDlpRule(rule: DlpMaskingRuleEntity) = dao.insertDlpRule(rule)

    suspend fun toggleEgressFailover(node: EgressNodeEntity) {
        val nextStatus = if (node.status == "FAILOVER_ACTIVE") "HEALTHY" else "FAILOVER_ACTIVE"
        dao.updateEgressNode(
            node.copy(
                status = nextStatus,
                latencyMs = if (nextStatus == "FAILOVER_ACTIVE") 29 else 38,
                loadPercent = if (nextStatus == "FAILOVER_ACTIVE") 34 else 62
            )
        )
    }

    suspend fun rotateEgressKeys(node: EgressNodeEntity) {
        dao.updateEgressNode(
            node.copy(
                keyRotationEpoch = node.keyRotationEpoch + 1,
                status = "HEALTHY",
                loadPercent = (node.loadPercent - 18).coerceAtLeast(25)
            )
        )
    }

    suspend fun inspectAndRoutePayload(
        rawPrompt: String,
        groupRule: RoutingRuleEntity,
        activeDlpRules: List<DlpMaskingRuleEntity>
    ): PayloadInspectionResult {
        val now = System.currentTimeMillis()
        val cacheKey = "${groupRule.groupName}:${rawPrompt.trim().lowercase()}"
        if (groupRule.semanticCacheEnabled && semanticCacheMemory.containsKey(cacheKey)) {
            val cached = semanticCacheMemory.getValue(cacheKey)
            val cachedResult = cached.copy(
                finalTokensCharged = 0,
                executedModel = "Team Semantic Cache (Local Edge)",
                wasSemanticCacheHit = true,
                estimatedCostUsd = 0.0,
                costSavedUsd = (cached.originalTokens * 0.000045).coerceAtLeast(0.015),
                optimizationSummary = "Team Semantic Cache Hit • 0 Tokens Billed"
            )
            dao.insertAuditLog(
                AuditVaultLogEntity(
                    timestampEpochMs = now,
                    employeeGroup = groupRule.groupName,
                    regionNode = groupRule.geoRingFence,
                    rawPromptSnippet = rawPrompt.take(120),
                    sanitizedPromptSnippet = cachedResult.maskedAndPrunedPrompt.take(120),
                    detectedDlpTokens = cachedResult.matchedDlpRules.size,
                    maskedEntitiesSummary = if (cachedResult.matchedDlpRules.isEmpty()) "Clean" else cachedResult.matchedDlpRules.joinToString { it.first },
                    originalTokens = cachedResult.originalTokens,
                    finalTokens = 0,
                    requestedModel = groupRule.primaryModel,
                    executedModel = cachedResult.executedModel,
                    optimizationApplied = cachedResult.optimizationSummary,
                    estimatedSavingsUsd = cachedResult.costSavedUsd,
                    zdrVerified = groupRule.zdrHeaderEnforced,
                    hsmSignatureHash = computeHsmSignature(rawPrompt, groupRule.groupName)
                )
            )
            return cachedResult
        }

        var workingText = rawPrompt
        val matchedRules = mutableListOf<Pair<String, String>>()

        for (rule in activeDlpRules.filter { it.isEnabled }) {
            try {
                val regex = Regex(rule.regexPattern, RegexOption.IGNORE_CASE)
                val matches = regex.findAll(workingText).toList()
                if (matches.isNotEmpty()) {
                    matchedRules.add(rule.categoryName to rule.syntheticPlaceholder)
                    workingText = regex.replace(workingText, rule.syntheticPlaceholder)
                    dao.updateDlpRule(rule.copy(interceptedCount = rule.interceptedCount + matches.size))
                }
            } catch (_: Exception) {
                // Skip invalid custom regex
            }
        }

        val estimatedRawTokens = ((rawPrompt.length / 3.6).toInt().coerceAtLeast(18)) + 40
        val isRunawayLoop = groupRule.circuitBreakerState == "TRIPPED" ||
            rawPrompt.contains("[LOOP", ignoreCase = true) ||
            rawPrompt.contains("recursive retry", ignoreCase = true)

        if (isRunawayLoop) {
            val hsmHash = computeHsmSignature(workingText, groupRule.groupName)
            val saved = (estimatedRawTokens * 0.00006).coerceAtLeast(0.08)
            val result = PayloadInspectionResult(
                originalPrompt = rawPrompt,
                maskedAndPrunedPrompt = "[CIRCUIT BREAKER INTERCEPTED] $workingText",
                matchedDlpRules = matchedRules,
                originalTokens = estimatedRawTokens,
                prunedTokens = 0,
                finalTokensCharged = 0,
                requestedModel = groupRule.primaryModel,
                executedModel = "PAUSED • Circuit Breaker",
                wasSmartDowngraded = false,
                wasContextPruned = false,
                wasSemanticCacheHit = false,
                wasCircuitBroken = true,
                geoNodeUsed = groupRule.geoRingFence,
                zdrHeaderAttached = groupRule.zdrHeaderEnforced,
                estimatedCostUsd = 0.0,
                costSavedUsd = saved,
                hsmHash = hsmHash,
                optimizationSummary = "Runaway Agent Circuit Breaker Paused Recursive Call"
            )
            dao.insertAuditLog(
                AuditVaultLogEntity(
                    timestampEpochMs = now,
                    employeeGroup = groupRule.groupName,
                    regionNode = groupRule.geoRingFence,
                    rawPromptSnippet = rawPrompt.take(120),
                    sanitizedPromptSnippet = workingText.take(120),
                    detectedDlpTokens = matchedRules.size,
                    maskedEntitiesSummary = if (matchedRules.isEmpty()) "Circuit Loop Signature" else matchedRules.joinToString { it.first },
                    originalTokens = estimatedRawTokens,
                    finalTokens = 0,
                    requestedModel = groupRule.primaryModel,
                    executedModel = result.executedModel,
                    optimizationApplied = result.optimizationSummary,
                    estimatedSavingsUsd = saved,
                    zdrVerified = groupRule.zdrHeaderEnforced,
                    hsmSignatureHash = hsmHash
                )
            )
            return result
        }

        var prunedText = workingText
        val shouldPrune = groupRule.autoContextPruning &&
            (groupRule.budgetUsagePercent >= groupRule.warningThresholdPercent || workingText.length > 90)
        if (shouldPrune) {
            for (phrase in conversationalFluffPhrases) {
                prunedText = prunedText.replace(Regex(phrase, RegexOption.IGNORE_CASE), "")
            }
            prunedText = prunedText.replace(Regex("""\s+"""), " ").trim()
        }
        val prunedTokens = if (shouldPrune) (estimatedRawTokens * 0.68).toInt().coerceAtLeast(12) else estimatedRawTokens
        val smartDowngraded = groupRule.budgetUsagePercent >= groupRule.downgradeThresholdPercent
        val executedModel = if (smartDowngraded) groupRule.fallbackModel else groupRule.primaryModel

        val baseCostUsd = estimatedRawTokens * 0.00006
        val actualCostUsd = if (smartDowngraded) prunedTokens * 0.000012 else prunedTokens * 0.000045
        val savedUsd = (baseCostUsd - actualCostUsd).coerceAtLeast(0.008)

        val summaryParts = mutableListOf<String>()
        if (matchedRules.isNotEmpty()) summaryParts.add("DLP Masked (${matchedRules.size})")
        if (shouldPrune) summaryParts.add("Context Pruned (-32%)")
        if (smartDowngraded) summaryParts.add("Smart Routed -> ${groupRule.fallbackModel}")
        if (summaryParts.isEmpty()) summaryParts.add("Zero-Trust Pass + ZDR Header")

        val hsmHash = computeHsmSignature(prunedText, groupRule.groupName)
        val result = PayloadInspectionResult(
            originalPrompt = rawPrompt,
            maskedAndPrunedPrompt = prunedText,
            matchedDlpRules = matchedRules,
            originalTokens = estimatedRawTokens,
            prunedTokens = prunedTokens,
            finalTokensCharged = prunedTokens,
            requestedModel = groupRule.primaryModel,
            executedModel = executedModel,
            wasSmartDowngraded = smartDowngraded,
            wasContextPruned = shouldPrune,
            wasSemanticCacheHit = false,
            wasCircuitBroken = false,
            geoNodeUsed = groupRule.geoRingFence,
            zdrHeaderAttached = groupRule.zdrHeaderEnforced,
            estimatedCostUsd = actualCostUsd,
            costSavedUsd = savedUsd,
            hsmHash = hsmHash,
            optimizationSummary = summaryParts.joinToString(" • ")
        )

        if (groupRule.semanticCacheEnabled) {
            semanticCacheMemory[cacheKey] = result
        }

        val updatedTpm = (groupRule.currentTpm + prunedTokens).coerceAtMost(groupRule.tpmLimit)
        dao.updateRoutingRule(
            groupRule.copy(
                currentSpendUsd = (groupRule.currentSpendUsd + (actualCostUsd * 100)).coerceAtMost(groupRule.monthlyBudgetCapUsd * 1.05),
                currentTpm = updatedTpm
            )
        )

        dao.insertAuditLog(
            AuditVaultLogEntity(
                timestampEpochMs = now,
                employeeGroup = groupRule.groupName,
                regionNode = groupRule.geoRingFence,
                rawPromptSnippet = rawPrompt.take(140),
                sanitizedPromptSnippet = prunedText.take(140),
                detectedDlpTokens = matchedRules.size,
                maskedEntitiesSummary = if (matchedRules.isEmpty()) "Clean Payload" else matchedRules.joinToString { it.first },
                originalTokens = estimatedRawTokens,
                finalTokens = prunedTokens,
                requestedModel = groupRule.primaryModel,
                executedModel = executedModel,
                optimizationApplied = result.optimizationSummary,
                estimatedSavingsUsd = savedUsd,
                zdrVerified = groupRule.zdrHeaderEnforced,
                hsmSignatureHash = hsmHash
            )
        )

        dao.insertTokenUsageRecord(
            TokenUsageHistoryEntity(
                recordedAtEpochMs = now,
                employeeRole = "${groupRule.groupName} (${groupRule.roleCode})",
                assignedModelTier = groupRule.modelTier,
                executedModelName = executedModel,
                promptInputTokens = prunedTokens,
                completionOutputTokens = (prunedTokens * 0.65).toInt().coerceAtLeast(24),
                prunedTokensSaved = (estimatedRawTokens - prunedTokens).coerceAtLeast(0),
                cachedTokensSaved = 0,
                preCallEstimatedCostUsd = baseCostUsd,
                postCallReconciledCostUsd = actualCostUsd,
                tpmSnapshot = updatedTpm,
                wasSmartDowngraded = smartDowngraded,
                vaultEnvelopeCipher = "AES-256-GCM:HSM-SLOT-01#${hsmHash.takeLast(4)}"
            )
        )

        return result
    }

    private fun computeHsmSignature(payload: String, group: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$group|$payload|${System.currentTimeMillis() / 60000}".toByteArray())
        val hex = bytes.take(10).joinToString("") { "%02x".format(it) }
        return "HSM-SHA256:$hex"
    }
}
