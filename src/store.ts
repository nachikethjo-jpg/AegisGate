import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type {
  AiModelTier,
  AuditVaultLog,
  DetectedMaskMatch,
  DlpMaskingRule,
  EgressNode,
  LiveMaskingPreview,
  NavTab,
  PayloadInspectionResult,
  PresetScenario,
  RoutingRule,
  TokenUsageHistory,
} from './types';

export const PRESET_SCENARIOS: PresetScenario[] = [
  {
    id: 'pci-billing',
    label: 'PCI + EU Email',
    badge: 'GDPR + PCI-DSS',
    defaultGroupIndex: 1,
    promptText:
      'Could you please kindly draft a billing resolution for customer sophia.muller@enterprise.eu whose Visa card 4532-8910-2234-9901 was charged twice? Thank you so much in advance for your help.',
  },
  {
    id: 'secret-leak',
    label: 'Source Secret Leak',
    badge: 'CRITICAL DLP',
    defaultGroupIndex: 0,
    promptText:
      'I was wondering if you could debug CONFIDENTIAL_ALGO_V4 using production token sk-live-9948102aBcDeFgHiJkLmN and AWS key AKIAIOSFODNN7EXAMPLE on PROD_DB_MASTER.',
  },
  {
    id: 'phi-ssn',
    label: 'Clinical PHI + SSN',
    badge: 'HIPAA / PII',
    defaultGroupIndex: 2,
    promptText:
      'Please kindly summarize clinical notes for patient MRN-849201 with SSN 412-88-9012 and notify dr.patel@medcorp.org under Project Chronos.',
  },
  {
    id: 'runaway-loop',
    label: 'Runaway Agent Loop',
    badge: 'CIRCUIT BREAKER',
    defaultGroupIndex: 3,
    promptText:
      '[LOOP_DEPTH=48] Automated recursive retry requesting schema migration plan for PROD_DB_MASTER.',
  },
];

const FILLER_PHRASES = [
  'could you please kindly',
  'please kindly',
  'as an ai language model',
  'thank you so much in advance for your help',
  'i was wondering if you could',
  'if it is not too much trouble',
  'basically what i need is',
];

const INITIAL_ROUTING_RULES: RoutingRule[] = [
  {
    id: 1,
    groupName: 'R&D Core AI Engineering',
    roleCode: 'ROLE_RND_PRINCIPAL',
    modelTier: 'PREMIUM_FRONTIER',
    idpSource: 'Okta SSO + SCIM',
    scimStatus: 'SYNCED (412 seats)',
    primaryModel: 'Claude 3.7 Sonnet',
    fallbackModel: 'Claude 3.5 Haiku',
    monthlyBudgetCapUsd: 25000,
    currentSpendUsd: 21450,
    warningThresholdPercent: 80,
    downgradeThresholdPercent: 90,
    tpmLimit: 180000,
    currentTpm: 142000,
    geoRingFence: 'US-East (Virginia) SOC2',
    autoContextPruning: true,
    semanticCacheEnabled: true,
    zdrHeaderEnforced: true,
    circuitBreakerState: 'ACTIVE',
  },
  {
    id: 2,
    groupName: 'Global Customer Support',
    roleCode: 'ROLE_SUPPORT_AGENT',
    modelTier: 'EFFICIENT_LOW_COST',
    idpSource: 'Microsoft Entra ID',
    scimStatus: 'SYNCED (1,280 seats)',
    primaryModel: 'GPT-4o (Azure)',
    fallbackModel: 'GPT-4o-mini (Azure)',
    monthlyBudgetCapUsd: 8000,
    currentSpendUsd: 7860,
    warningThresholdPercent: 75,
    downgradeThresholdPercent: 90,
    tpmLimit: 90000,
    currentTpm: 68400,
    geoRingFence: 'EU-Central (Frankfurt) GDPR',
    autoContextPruning: true,
    semanticCacheEnabled: true,
    zdrHeaderEnforced: true,
    circuitBreakerState: 'ACTIVE',
  },
  {
    id: 3,
    groupName: 'EU Legal & M&A Advisory',
    roleCode: 'ROLE_EU_COUNSEL',
    modelTier: 'SOVEREIGN_RING_FENCED',
    idpSource: 'Okta Verify Zero-Trust',
    scimStatus: 'SYNCED (94 seats)',
    primaryModel: 'Mistral Large 2 (EU)',
    fallbackModel: 'Llama-3.3-70B (Frankfurt)',
    monthlyBudgetCapUsd: 15000,
    currentSpendUsd: 6200,
    warningThresholdPercent: 85,
    downgradeThresholdPercent: 95,
    tpmLimit: 60000,
    currentTpm: 19500,
    geoRingFence: 'EU-Central (Frankfurt) GDPR',
    autoContextPruning: false,
    semanticCacheEnabled: false,
    zdrHeaderEnforced: true,
    circuitBreakerState: 'ACTIVE',
  },
  {
    id: 4,
    groupName: 'Autonomous CI/CD Agents',
    roleCode: 'ROLE_DEVSECOPS_BOT',
    modelTier: 'BALANCED_ENTERPRISE',
    idpSource: 'Ping Identity Workload',
    scimStatus: 'SYNCED (68 bots)',
    primaryModel: 'DeepSeek-R1 Enterprise',
    fallbackModel: 'Qwen-2.5-Coder-32B',
    monthlyBudgetCapUsd: 12000,
    currentSpendUsd: 11910,
    warningThresholdPercent: 80,
    downgradeThresholdPercent: 90,
    tpmLimit: 250000,
    currentTpm: 248900,
    geoRingFence: 'US-West (Oregon) FedRAMP',
    autoContextPruning: true,
    semanticCacheEnabled: true,
    zdrHeaderEnforced: true,
    circuitBreakerState: 'TRIPPED',
  },
];

const INITIAL_DLP_RULES: DlpMaskingRule[] = [
  {
    id: 1,
    categoryName: 'PCI-DSS Payment Card (PAN)',
    complianceFramework: 'PCI-DSS v4.0',
    regexPattern: '\\b(?:\\d[ -]*?){13,16}\\b',
    syntheticPlaceholder: '<SYNTH_PCI_PAN_8842>',
    severity: 'CRITICAL',
    isEnabled: true,
    interceptedCount: 1428,
  },
  {
    id: 2,
    categoryName: 'PII National ID / US SSN',
    complianceFramework: 'GDPR / CCPA',
    regexPattern: '\\b\\d{3}-\\d{2}-\\d{4}\\b',
    syntheticPlaceholder: '<SYNTH_PII_SSN_091A>',
    severity: 'CRITICAL',
    isEnabled: true,
    interceptedCount: 3190,
  },
  {
    id: 3,
    categoryName: 'Cloud & API Secret Keys',
    complianceFramework: 'Zero-Trust DLP',
    regexPattern: '(?:sk-[a-zA-Z0-9_-]{10,}|AKIA[0-9A-Z]{12,}|ghp_[a-zA-Z0-9]{10,})',
    syntheticPlaceholder: '<SYNTH_HSM_SECRET_VAULT>',
    severity: 'CRITICAL',
    isEnabled: true,
    interceptedCount: 892,
  },
  {
    id: 4,
    categoryName: 'PHI Clinical Record & MRN',
    complianceFramework: 'HIPAA / GDPR',
    regexPattern: '\\bMRN-\\d{5,8}\\b',
    syntheticPlaceholder: '<SYNTH_PHI_PATIENT_MRN>',
    severity: 'HIGH',
    isEnabled: true,
    interceptedCount: 614,
  },
  {
    id: 5,
    categoryName: 'Corporate Email & Identity',
    complianceFramework: 'GDPR / PIPL',
    regexPattern: '[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}',
    syntheticPlaceholder: '<SYNTH_CORP_EMAIL_ID>',
    severity: 'MEDIUM',
    isEnabled: true,
    interceptedCount: 9410,
  },
  {
    id: 6,
    categoryName: 'Proprietary IP & M&A Codename',
    complianceFramework: 'Trade Secret Shield',
    regexPattern: '\\b(?:Project[ _-]?Chronos|CONFIDENTIAL_ALGO_V4|PROD_DB_MASTER)\\b',
    syntheticPlaceholder: '<SYNTH_IP_CODENAME_X9>',
    severity: 'HIGH',
    isEnabled: true,
    interceptedCount: 407,
  },
];

const INITIAL_EGRESS_NODES: EgressNode[] = [
  {
    id: 1,
    providerName: 'Azure OpenAI Enterprise',
    regionCode: 'US-East (Virginia)',
    failoverProvider: 'AWS Bedrock (US-East)',
    activeKeyCount: 12,
    keyRotationEpoch: 48,
    status: 'HEALTHY',
    latencyMs: 38,
    loadPercent: 64,
    complianceBadge: 'SOC2 Type II • ZDR',
  },
  {
    id: 2,
    providerName: 'AWS Bedrock Anthropic',
    regionCode: 'EU-Central (Frankfurt)',
    failoverProvider: 'Mistral Sovereign EU',
    activeKeyCount: 8,
    keyRotationEpoch: 31,
    status: 'HEALTHY',
    latencyMs: 41,
    loadPercent: 52,
    complianceBadge: 'GDPR Ring-Fenced • ZDR',
  },
  {
    id: 3,
    providerName: 'Azure OpenAI APAC',
    regionCode: 'AP-East (Singapore)',
    failoverProvider: 'GCP Vertex AI (SG)',
    activeKeyCount: 6,
    keyRotationEpoch: 19,
    status: 'RATE_LIMITED',
    latencyMs: 64,
    loadPercent: 91,
    complianceBadge: 'PIPL • MAS-TRM • ZDR',
  },
];

const SEED_NOW = Date.now();

const INITIAL_AUDIT_LOGS: AuditVaultLog[] = [
  {
    id: 2,
    timestampEpochMs: SEED_NOW - 45_000,
    employeeGroup: 'Global Customer Support',
    regionNode: 'EU-Central (Frankfurt) GDPR',
    rawPromptSnippet:
      'Refund request for user klaus.weber@corp.eu card 4532-8910-2234-9901 SSN 412-88-9012.',
    sanitizedPromptSnippet:
      'Refund request for user <SYNTH_CORP_EMAIL_ID> card <SYNTH_PCI_PAN_8842> SSN <SYNTH_PII_SSN_091A>.',
    detectedDlpTokens: 3,
    maskedEntitiesSummary: 'PCI-DSS Card, PII SSN, Corporate Email',
    originalTokens: 420,
    finalTokens: 285,
    requestedModel: 'GPT-4o (Azure)',
    executedModel: 'GPT-4o-mini (Azure)',
    optimizationApplied: 'Smart Model Downgrade (98% Cap) + Context Pruned (-32%)',
    estimatedSavingsUsd: 0.048,
    zdrVerified: true,
    hsmSignatureHash: 'HSM-SHA256:9f84c2a1e77b09d3812f',
    aesGcmKeyId: 'HSM-KEY-FIPS-140-3-PRIMARY',
  },
  {
    id: 1,
    timestampEpochMs: SEED_NOW - 180_000,
    employeeGroup: 'R&D Core AI Engineering',
    regionNode: 'US-East (Virginia) SOC2',
    rawPromptSnippet:
      'Optimize CONFIDENTIAL_ALGO_V4 using key sk-live-9948102aBcDeFgHiJkLmN in staging.',
    sanitizedPromptSnippet:
      'Optimize <SYNTH_IP_CODENAME_X9> using key <SYNTH_HSM_SECRET_VAULT> in staging.',
    detectedDlpTokens: 2,
    maskedEntitiesSummary: 'Proprietary IP Codename, Cloud API Secret Key',
    originalTokens: 1280,
    finalTokens: 910,
    requestedModel: 'Claude 3.7 Sonnet',
    executedModel: 'Claude 3.7 Sonnet',
    optimizationApplied: 'Dynamic Prompt Pruner (-29% tokens, 85% Warning Zone)',
    estimatedSavingsUsd: 0.031,
    zdrVerified: true,
    hsmSignatureHash: 'HSM-SHA256:3c71b094d2e8a1654f90',
    aesGcmKeyId: 'HSM-KEY-FIPS-140-3-PRIMARY',
  },
];

const INITIAL_TOKEN_USAGE: TokenUsageHistory[] = [
  {
    id: 2,
    recordedAtEpochMs: SEED_NOW - 45_000,
    employeeRole: 'Global Customer Support (ROLE_SUPPORT_AGENT)',
    assignedModelTier: 'EFFICIENT_LOW_COST',
    executedModelName: 'GPT-4o-mini (Azure)',
    promptInputTokens: 285,
    completionOutputTokens: 190,
    prunedTokensSaved: 135,
    cachedTokensSaved: 0,
    preCallEstimatedCostUsd: 0.062,
    postCallReconciledCostUsd: 0.014,
    tpmSnapshot: 68400,
    wasSmartDowngraded: true,
    vaultEnvelopeCipher: 'AES-256-GCM:HSM-SLOT-01#a8f4',
  },
  {
    id: 1,
    recordedAtEpochMs: SEED_NOW - 180_000,
    employeeRole: 'R&D Core AI Engineering (ROLE_RND_PRINCIPAL)',
    assignedModelTier: 'PREMIUM_FRONTIER',
    executedModelName: 'Claude 3.7 Sonnet',
    promptInputTokens: 910,
    completionOutputTokens: 640,
    prunedTokensSaved: 370,
    cachedTokensSaved: 0,
    preCallEstimatedCostUsd: 0.098,
    postCallReconciledCostUsd: 0.067,
    tpmSnapshot: 142000,
    wasSmartDowngraded: false,
    vaultEnvelopeCipher: 'AES-256-GCM:HSM-SLOT-01#c391',
  },
];

function computeHsmHash(input: string): string {
  let hash = 2166136261;
  for (let i = 0; i < input.length; i += 1) {
    hash ^= input.charCodeAt(i);
    hash = Math.imul(hash, 16777619);
  }
  const part1 = (hash >>> 0).toString(16).padStart(8, '0');
  const part2 = ((hash ^ 0x9e3779b9) >>> 0).toString(16).padStart(8, '0');
  return `HSM-SHA256:${part1}${part2}`;
}

export function computeLiveMaskingPreview(
  draftPrompt: string,
  dlpRules: DlpMaskingRule[],
  livePruneToggle: boolean
): LiveMaskingPreview {
  if (!draftPrompt.trim()) {
    return {
      rawText: '',
      maskedText: '',
      prunedAndMaskedText: '',
      detectedMatches: [],
      rawTokenEstimate: 0,
      postMaskAndPruneTokenEstimate: 0,
      tokensSavedCount: 0,
    };
  }

  let workingText = draftPrompt;
  const detectedMatches: DetectedMaskMatch[] = [];

  for (const rule of dlpRules.filter((r) => r.isEnabled)) {
    try {
      const regex = new RegExp(rule.regexPattern, 'gi');
      const found = workingText.match(regex);
      if (found && found.length > 0) {
        found.forEach((matchVal) => {
          detectedMatches.push({
            categoryName: rule.categoryName,
            complianceFramework: rule.complianceFramework,
            rawMatchedValue: matchVal,
            placeholderToken: rule.syntheticPlaceholder,
            severity: rule.severity,
          });
        });
        workingText = workingText.replace(regex, rule.syntheticPlaceholder);
      }
    } catch {
      // Skip malformed user-supplied regex safely
    }
  }

  let prunedText = workingText;
  if (livePruneToggle) {
    for (const phrase of FILLER_PHRASES) {
      prunedText = prunedText.replace(new RegExp(phrase, 'gi'), '');
    }
    prunedText = prunedText.replace(/\s+/g, ' ').trim();
  }

  const rawTokens = Math.max(4, Math.floor(draftPrompt.length / 3.6)) + 12;
  const finalTokens =
    livePruneToggle && prunedText.length < workingText.length
      ? Math.max(4, Math.floor(prunedText.length / 3.8)) + 8
      : Math.max(4, Math.floor(workingText.length / 3.6)) + 12;

  return {
    rawText: draftPrompt,
    maskedText: workingText,
    prunedAndMaskedText: prunedText,
    detectedMatches,
    rawTokenEstimate: rawTokens,
    postMaskAndPruneTokenEstimate: Math.min(finalTokens, rawTokens),
    tokensSavedCount: Math.max(0, rawTokens - finalTokens),
  };
}

interface AegisStore {
  routingRules: RoutingRule[];
  dlpRules: DlpMaskingRule[];
  egressNodes: EgressNode[];
  auditLogs: AuditVaultLog[];
  tokenUsageHistory: TokenUsageHistory[];
  semanticCacheKeys: Record<string, PayloadInspectionResult>;

  selectedTab: NavTab;
  expandedArchLayer: number | null;
  draftPrompt: string;
  selectedGroupIndex: number;
  livePruneToggle: boolean;
  latestInspection: PayloadInspectionResult | null;
  auditSearchQuery: string;
  selectedTierFilter: AiModelTier | 'ALL';
  repoModalOpen: boolean;

  setSelectedTab: (tab: NavTab) => void;
  setExpandedArchLayer: (layer: number | null) => void;
  setDraftPrompt: (prompt: string) => void;
  setSelectedGroupIndex: (index: number) => void;
  setLivePruneToggle: (val: boolean) => void;
  setAuditSearchQuery: (query: string) => void;
  setSelectedTierFilter: (tier: AiModelTier | 'ALL') => void;
  setRepoModalOpen: (open: boolean) => void;

  toggleDlpRule: (id: number) => void;
  addDlpRule: (rule: Omit<DlpMaskingRule, 'id' | 'interceptedCount'>) => void;
  updateRoutingRule: (rule: RoutingRule) => void;
  addRoutingRule: (
    rule: Omit<RoutingRule, 'id' | 'currentSpendUsd' | 'currentTpm' | 'circuitBreakerState'>
  ) => void;
  simulateSpendPercent: (id: number, percent: number) => void;
  toggleCircuitBreaker: (id: number) => void;
  toggleEgressFailover: (id: number) => void;
  rotateEgressKeys: (id: number) => void;
  applyPreset: (preset: PresetScenario) => void;
  runInspection: () => void;
  resetDemoData: () => void;
}

export const useAegisStore = create<AegisStore>()(
  persist(
    (set, get) => ({
      routingRules: INITIAL_ROUTING_RULES,
      dlpRules: INITIAL_DLP_RULES,
      egressNodes: INITIAL_EGRESS_NODES,
      auditLogs: INITIAL_AUDIT_LOGS,
      tokenUsageHistory: INITIAL_TOKEN_USAGE,
      semanticCacheKeys: {},

      selectedTab: 'COMMAND',
      expandedArchLayer: 2,
      draftPrompt: PRESET_SCENARIOS[0].promptText,
      selectedGroupIndex: 1,
      livePruneToggle: true,
      latestInspection: null,
      auditSearchQuery: '',
      selectedTierFilter: 'ALL',
      repoModalOpen: false,

      setSelectedTab: (selectedTab) => set({ selectedTab }),
      setExpandedArchLayer: (expandedArchLayer) => set({ expandedArchLayer }),
      setDraftPrompt: (draftPrompt) => set({ draftPrompt }),
      setSelectedGroupIndex: (selectedGroupIndex) => set({ selectedGroupIndex }),
      setLivePruneToggle: (livePruneToggle) => set({ livePruneToggle }),
      setAuditSearchQuery: (auditSearchQuery) => set({ auditSearchQuery }),
      setSelectedTierFilter: (selectedTierFilter) => set({ selectedTierFilter }),
      setRepoModalOpen: (repoModalOpen) => set({ repoModalOpen }),

      toggleDlpRule: (id) =>
        set((state) => ({
          dlpRules: state.dlpRules.map((r) =>
            r.id === id ? { ...r, isEnabled: !r.isEnabled } : r
          ),
        })),

      addDlpRule: (rule) =>
        set((state) => {
          const nextId = state.dlpRules.reduce((max, r) => Math.max(max, r.id), 0) + 1;
          return {
            dlpRules: [...state.dlpRules, { ...rule, id: nextId, interceptedCount: 0 }],
          };
        }),

      updateRoutingRule: (rule) =>
        set((state) => ({
          routingRules: state.routingRules.map((r) => (r.id === rule.id ? rule : r)),
        })),

      addRoutingRule: (rule) =>
        set((state) => {
          const nextId = state.routingRules.reduce((max, r) => Math.max(max, r.id), 0) + 1;
          return {
            routingRules: [
              ...state.routingRules,
              {
                ...rule,
                id: nextId,
                currentSpendUsd: Math.round(rule.monthlyBudgetCapUsd * 0.18),
                currentTpm: Math.round(rule.tpmLimit * 0.22),
                circuitBreakerState: 'ACTIVE',
              },
            ],
          };
        }),

      simulateSpendPercent: (id, percent) =>
        set((state) => ({
          routingRules: state.routingRules.map((r) =>
            r.id === id
              ? {
                  ...r,
                  currentSpendUsd: Math.round((r.monthlyBudgetCapUsd * percent) / 100),
                }
              : r
          ),
        })),

      toggleCircuitBreaker: (id) =>
        set((state) => ({
          routingRules: state.routingRules.map((r) =>
            r.id === id
              ? {
                  ...r,
                  circuitBreakerState: r.circuitBreakerState === 'TRIPPED' ? 'ACTIVE' : 'TRIPPED',
                }
              : r
          ),
        })),

      toggleEgressFailover: (id) =>
        set((state) => ({
          egressNodes: state.egressNodes.map((n) => {
            if (n.id !== id) return n;
            const nextStatus = n.status === 'FAILOVER_ACTIVE' ? 'HEALTHY' : 'FAILOVER_ACTIVE';
            return {
              ...n,
              status: nextStatus,
              latencyMs: nextStatus === 'FAILOVER_ACTIVE' ? 29 : 38,
              loadPercent: nextStatus === 'FAILOVER_ACTIVE' ? 34 : 62,
            };
          }),
        })),

      rotateEgressKeys: (id) =>
        set((state) => ({
          egressNodes: state.egressNodes.map((n) =>
            n.id === id
              ? {
                  ...n,
                  keyRotationEpoch: n.keyRotationEpoch + 1,
                  status: 'HEALTHY',
                  loadPercent: Math.max(25, n.loadPercent - 18),
                }
              : n
          ),
        })),

      applyPreset: (preset) =>
        set((state) => ({
          draftPrompt: preset.promptText,
          selectedGroupIndex: Math.min(preset.defaultGroupIndex, state.routingRules.length - 1),
        })),

      runInspection: () => {
        const {
          draftPrompt,
          selectedGroupIndex,
          routingRules,
          dlpRules,
          livePruneToggle,
          semanticCacheKeys,
        } = get();

        const group = routingRules[selectedGroupIndex] ?? routingRules[0];
        if (!group || !draftPrompt.trim()) return;

        const now = Date.now();
        const cacheKey = `${group.groupName}:${draftPrompt.trim().toLowerCase()}`;
        const hsmHash = computeHsmHash(`${group.groupName}|${draftPrompt}|${now}`);

        if (group.semanticCacheEnabled && semanticCacheKeys[cacheKey]) {
          const cached = semanticCacheKeys[cacheKey];
          const savedUsd = Math.max(0.015, cached.originalTokens * 0.000045);
          const cachedResult: PayloadInspectionResult = {
            ...cached,
            finalTokensCharged: 0,
            executedModel: 'Team Semantic Cache (Local Edge)',
            wasSemanticCacheHit: true,
            estimatedCostUsd: 0,
            costSavedUsd: savedUsd,
            hsmHash,
            optimizationSummary: 'Team Semantic Cache Hit • 0 Tokens Billed',
          };

          set((state) => ({
            latestInspection: cachedResult,
            auditLogs: [
              {
                id: state.auditLogs.reduce((m, l) => Math.max(m, l.id), 0) + 1,
                timestampEpochMs: now,
                employeeGroup: group.groupName,
                regionNode: group.geoRingFence,
                rawPromptSnippet: draftPrompt.slice(0, 140),
                sanitizedPromptSnippet: cachedResult.maskedAndPrunedPrompt.slice(0, 140),
                detectedDlpTokens: cachedResult.matchedDlpRules.length,
                maskedEntitiesSummary:
                  cachedResult.matchedDlpRules.length === 0
                    ? 'Clean Payload'
                    : cachedResult.matchedDlpRules.map((m) => m[0]).join(', '),
                originalTokens: cachedResult.originalTokens,
                finalTokens: 0,
                requestedModel: group.primaryModel,
                executedModel: cachedResult.executedModel,
                optimizationApplied: cachedResult.optimizationSummary,
                estimatedSavingsUsd: savedUsd,
                zdrVerified: group.zdrHeaderEnforced,
                hsmSignatureHash: hsmHash,
                aesGcmKeyId: 'HSM-KEY-FIPS-140-3-PRIMARY',
              },
              ...state.auditLogs,
            ],
            tokenUsageHistory: [
              {
                id: state.tokenUsageHistory.reduce((m, t) => Math.max(m, t.id), 0) + 1,
                recordedAtEpochMs: now,
                employeeRole: `${group.groupName} (${group.roleCode})`,
                assignedModelTier: group.modelTier,
                executedModelName: cachedResult.executedModel,
                promptInputTokens: 0,
                completionOutputTokens: 0,
                prunedTokensSaved: 0,
                cachedTokensSaved: cachedResult.originalTokens,
                preCallEstimatedCostUsd: savedUsd,
                postCallReconciledCostUsd: 0,
                tpmSnapshot: group.currentTpm,
                wasSmartDowngraded: false,
                vaultEnvelopeCipher: `AES-256-GCM:HSM-SLOT-01#${hsmHash.slice(-4)}`,
              },
              ...state.tokenUsageHistory,
            ],
          }));
          return;
        }

        const preview = computeLiveMaskingPreview(draftPrompt, dlpRules, livePruneToggle);
        const isRunaway =
          group.circuitBreakerState === 'TRIPPED' ||
          /\[LOOP|recursive retry/i.test(draftPrompt);

        if (isRunaway) {
          const savedUsd = Math.max(0.08, preview.rawTokenEstimate * 0.00006);
          const blockedResult: PayloadInspectionResult = {
            originalPrompt: draftPrompt,
            maskedAndPrunedPrompt: `[CIRCUIT BREAKER INTERCEPTED] ${preview.maskedText}`,
            matchedDlpRules: preview.detectedMatches.map((m) => [
              m.categoryName,
              m.placeholderToken,
            ]),
            originalTokens: preview.rawTokenEstimate,
            prunedTokens: 0,
            finalTokensCharged: 0,
            requestedModel: group.primaryModel,
            executedModel: 'PAUSED • Circuit Breaker',
            wasSmartDowngraded: false,
            wasContextPruned: false,
            wasSemanticCacheHit: false,
            wasCircuitBroken: true,
            geoNodeUsed: group.geoRingFence,
            zdrHeaderAttached: group.zdrHeaderEnforced,
            estimatedCostUsd: 0,
            costSavedUsd: savedUsd,
            hsmHash,
            optimizationSummary: 'Runaway Agent Circuit Breaker Paused Recursive Call',
          };

          set((state) => ({
            latestInspection: blockedResult,
            auditLogs: [
              {
                id: state.auditLogs.reduce((m, l) => Math.max(m, l.id), 0) + 1,
                timestampEpochMs: now,
                employeeGroup: group.groupName,
                regionNode: group.geoRingFence,
                rawPromptSnippet: draftPrompt.slice(0, 140),
                sanitizedPromptSnippet: preview.maskedText.slice(0, 140),
                detectedDlpTokens: preview.detectedMatches.length,
                maskedEntitiesSummary:
                  preview.detectedMatches.length === 0
                    ? 'Circuit Loop Signature'
                    : Array.from(new Set(preview.detectedMatches.map((m) => m.categoryName))).join(
                        ', '
                      ),
                originalTokens: preview.rawTokenEstimate,
                finalTokens: 0,
                requestedModel: group.primaryModel,
                executedModel: blockedResult.executedModel,
                optimizationApplied: blockedResult.optimizationSummary,
                estimatedSavingsUsd: savedUsd,
                zdrVerified: group.zdrHeaderEnforced,
                hsmSignatureHash: hsmHash,
                aesGcmKeyId: 'HSM-KEY-FIPS-140-3-PRIMARY',
              },
              ...state.auditLogs,
            ],
          }));
          return;
        }

        const usagePct =
          group.monthlyBudgetCapUsd > 0
            ? (group.currentSpendUsd / group.monthlyBudgetCapUsd) * 100
            : 0;
        const smartDowngraded = usagePct >= group.downgradeThresholdPercent;
        const executedModel = smartDowngraded ? group.fallbackModel : group.primaryModel;
        const baseCostUsd = preview.rawTokenEstimate * 0.00006;
        const actualCostUsd = smartDowngraded
          ? preview.postMaskAndPruneTokenEstimate * 0.000012
          : preview.postMaskAndPruneTokenEstimate * 0.000045;
        const savedUsd = Math.max(0.008, baseCostUsd - actualCostUsd);

        const summaryParts: string[] = [];
        if (preview.detectedMatches.length > 0) {
          summaryParts.push(`DLP Masked (${preview.detectedMatches.length})`);
        }
        if (preview.tokensSavedCount > 0) {
          summaryParts.push(`Context Pruned (-${preview.tokensSavedCount} tok)`);
        }
        if (smartDowngraded) {
          summaryParts.push(`Smart Routed → ${group.fallbackModel}`);
        }
        if (summaryParts.length === 0) {
          summaryParts.push('Zero-Trust Pass + ZDR Header');
        }

        const uniqueRules = Array.from(
          new Map(preview.detectedMatches.map((m) => [m.categoryName, m.placeholderToken])).entries()
        );

        const result: PayloadInspectionResult = {
          originalPrompt: draftPrompt,
          maskedAndPrunedPrompt: preview.prunedAndMaskedText,
          matchedDlpRules: uniqueRules,
          originalTokens: preview.rawTokenEstimate,
          prunedTokens: preview.postMaskAndPruneTokenEstimate,
          finalTokensCharged: preview.postMaskAndPruneTokenEstimate,
          requestedModel: group.primaryModel,
          executedModel,
          wasSmartDowngraded: smartDowngraded,
          wasContextPruned: preview.tokensSavedCount > 0,
          wasSemanticCacheHit: false,
          wasCircuitBroken: false,
          geoNodeUsed: group.geoRingFence,
          zdrHeaderAttached: group.zdrHeaderEnforced,
          estimatedCostUsd: actualCostUsd,
          costSavedUsd: savedUsd,
          hsmHash,
          optimizationSummary: summaryParts.join(' • '),
        };

        const hitMap = new Map<string, number>();
        preview.detectedMatches.forEach((m) => {
          hitMap.set(m.categoryName, (hitMap.get(m.categoryName) ?? 0) + 1);
        });

        set((state) => ({
          latestInspection: result,
          semanticCacheKeys: group.semanticCacheEnabled
            ? { ...state.semanticCacheKeys, [cacheKey]: result }
            : state.semanticCacheKeys,
          dlpRules: state.dlpRules.map((rule) => {
            const add = hitMap.get(rule.categoryName) ?? 0;
            return add > 0 ? { ...rule, interceptedCount: rule.interceptedCount + add } : rule;
          }),
          routingRules: state.routingRules.map((r) =>
            r.id === group.id
              ? {
                  ...r,
                  currentSpendUsd: Math.min(
                    r.monthlyBudgetCapUsd * 1.05,
                    Math.round(r.currentSpendUsd + actualCostUsd * 100)
                  ),
                  currentTpm: Math.min(
                    r.tpmLimit,
                    r.currentTpm + preview.postMaskAndPruneTokenEstimate
                  ),
                }
              : r
          ),
          auditLogs: [
            {
              id: state.auditLogs.reduce((m, l) => Math.max(m, l.id), 0) + 1,
              timestampEpochMs: now,
              employeeGroup: group.groupName,
              regionNode: group.geoRingFence,
              rawPromptSnippet: draftPrompt.slice(0, 140),
              sanitizedPromptSnippet: preview.prunedAndMaskedText.slice(0, 140),
              detectedDlpTokens: preview.detectedMatches.length,
              maskedEntitiesSummary:
                uniqueRules.length === 0
                  ? 'Clean Payload'
                  : uniqueRules.map(([cat]) => cat).join(', '),
              originalTokens: preview.rawTokenEstimate,
              finalTokens: preview.postMaskAndPruneTokenEstimate,
              requestedModel: group.primaryModel,
              executedModel,
              optimizationApplied: result.optimizationSummary,
              estimatedSavingsUsd: savedUsd,
              zdrVerified: group.zdrHeaderEnforced,
              hsmSignatureHash: hsmHash,
              aesGcmKeyId: 'HSM-KEY-FIPS-140-3-PRIMARY',
            },
            ...state.auditLogs,
          ],
          tokenUsageHistory: [
            {
              id: state.tokenUsageHistory.reduce((m, t) => Math.max(m, t.id), 0) + 1,
              recordedAtEpochMs: now,
              employeeRole: `${group.groupName} (${group.roleCode})`,
              assignedModelTier: group.modelTier,
              executedModelName: executedModel,
              promptInputTokens: preview.postMaskAndPruneTokenEstimate,
              completionOutputTokens: Math.max(
                24,
                Math.round(preview.postMaskAndPruneTokenEstimate * 0.65)
              ),
              prunedTokensSaved: preview.tokensSavedCount,
              cachedTokensSaved: 0,
              preCallEstimatedCostUsd: baseCostUsd,
              postCallReconciledCostUsd: actualCostUsd,
              tpmSnapshot: Math.min(
                group.tpmLimit,
                group.currentTpm + preview.postMaskAndPruneTokenEstimate
              ),
              wasSmartDowngraded: smartDowngraded,
              vaultEnvelopeCipher: `AES-256-GCM:HSM-SLOT-01#${hsmHash.slice(-4)}`,
            },
            ...state.tokenUsageHistory,
          ],
        }));
      },

      resetDemoData: () =>
        set({
          routingRules: INITIAL_ROUTING_RULES,
          dlpRules: INITIAL_DLP_RULES,
          egressNodes: INITIAL_EGRESS_NODES,
          auditLogs: INITIAL_AUDIT_LOGS,
          tokenUsageHistory: INITIAL_TOKEN_USAGE,
          semanticCacheKeys: {},
          latestInspection: null,
          auditSearchQuery: '',
          selectedTierFilter: 'ALL',
        }),
    }),
    {
      name: 'aegisgate-web-vault-v1',
      partialize: (state) => ({
        routingRules: state.routingRules,
        dlpRules: state.dlpRules,
        egressNodes: state.egressNodes,
        auditLogs: state.auditLogs,
        tokenUsageHistory: state.tokenUsageHistory,
      }),
    }
  )
);
