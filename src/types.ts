export type AiModelTier =
  | 'PREMIUM_FRONTIER'
  | 'BALANCED_ENTERPRISE'
  | 'EFFICIENT_LOW_COST'
  | 'SOVEREIGN_RING_FENCED';

export type NavTab = 'COMMAND' | 'DLP_MASKING' | 'SMART_ROUTING' | 'AUDIT_VAULT';

export interface RoutingRule {
  id: number;
  groupName: string;
  roleCode: string;
  modelTier: AiModelTier;
  idpSource: string;
  scimStatus: string;
  primaryModel: string;
  fallbackModel: string;
  monthlyBudgetCapUsd: number;
  currentSpendUsd: number;
  warningThresholdPercent: number;
  downgradeThresholdPercent: number;
  tpmLimit: number;
  currentTpm: number;
  geoRingFence: string;
  autoContextPruning: boolean;
  semanticCacheEnabled: boolean;
  zdrHeaderEnforced: boolean;
  circuitBreakerState: 'ACTIVE' | 'WARNING' | 'TRIPPED';
}

export interface DlpMaskingRule {
  id: number;
  categoryName: string;
  complianceFramework: string;
  regexPattern: string;
  syntheticPlaceholder: string;
  severity: 'CRITICAL' | 'HIGH' | 'MEDIUM';
  isEnabled: boolean;
  interceptedCount: number;
}

export interface EgressNode {
  id: number;
  providerName: string;
  regionCode: string;
  failoverProvider: string;
  activeKeyCount: number;
  keyRotationEpoch: number;
  status: 'HEALTHY' | 'RATE_LIMITED' | 'FAILOVER_ACTIVE';
  latencyMs: number;
  loadPercent: number;
  complianceBadge: string;
}

export interface AuditVaultLog {
  id: number;
  timestampEpochMs: number;
  employeeGroup: string;
  regionNode: string;
  rawPromptSnippet: string;
  sanitizedPromptSnippet: string;
  detectedDlpTokens: number;
  maskedEntitiesSummary: string;
  originalTokens: number;
  finalTokens: number;
  requestedModel: string;
  executedModel: string;
  optimizationApplied: string;
  estimatedSavingsUsd: number;
  zdrVerified: boolean;
  hsmSignatureHash: string;
  aesGcmKeyId: string;
}

export interface TokenUsageHistory {
  id: number;
  recordedAtEpochMs: number;
  employeeRole: string;
  assignedModelTier: AiModelTier;
  executedModelName: string;
  promptInputTokens: number;
  completionOutputTokens: number;
  prunedTokensSaved: number;
  cachedTokensSaved: number;
  preCallEstimatedCostUsd: number;
  postCallReconciledCostUsd: number;
  tpmSnapshot: number;
  wasSmartDowngraded: boolean;
  vaultEnvelopeCipher: string;
}

export interface DetectedMaskMatch {
  categoryName: string;
  complianceFramework: string;
  rawMatchedValue: string;
  placeholderToken: string;
  severity: 'CRITICAL' | 'HIGH' | 'MEDIUM';
}

export interface LiveMaskingPreview {
  rawText: string;
  maskedText: string;
  prunedAndMaskedText: string;
  detectedMatches: DetectedMaskMatch[];
  rawTokenEstimate: number;
  postMaskAndPruneTokenEstimate: number;
  tokensSavedCount: number;
}

export interface PayloadInspectionResult {
  originalPrompt: string;
  maskedAndPrunedPrompt: string;
  matchedDlpRules: Array<[string, string]>;
  originalTokens: number;
  prunedTokens: number;
  finalTokensCharged: number;
  requestedModel: string;
  executedModel: string;
  wasSmartDowngraded: boolean;
  wasContextPruned: boolean;
  wasSemanticCacheHit: boolean;
  wasCircuitBroken: boolean;
  geoNodeUsed: string;
  zdrHeaderAttached: boolean;
  estimatedCostUsd: number;
  costSavedUsd: number;
  hsmHash: string;
  optimizationSummary: string;
}

export interface PresetScenario {
  id: string;
  label: string;
  badge: string;
  defaultGroupIndex: number;
  promptText: string;
}
