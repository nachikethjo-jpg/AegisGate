import React, { useState } from 'react';
import { AlertTriangle, Edit3, Plus, RefreshCw, ShieldAlert } from 'lucide-react';
import { motion } from 'framer-motion';
import { useAegisStore } from '../store';
import type { AiModelTier, RoutingRule } from '../types';
import { Badge, Card, Modal } from './SharedUi';

const TIER_META: Record<
  AiModelTier,
  { label: string; primary: string; fallback: string; tone: 'blue' | 'emerald' | 'amber' | 'violet' }
> = {
  PREMIUM_FRONTIER: {
    label: 'Premium Frontier',
    primary: 'Claude 3.7 Sonnet',
    fallback: 'Claude 3.5 Haiku',
    tone: 'blue',
  },
  BALANCED_ENTERPRISE: {
    label: 'Balanced Enterprise',
    primary: 'DeepSeek-R1 Enterprise',
    fallback: 'Qwen-2.5-Coder-32B',
    tone: 'violet',
  },
  EFFICIENT_LOW_COST: {
    label: 'Efficient Low-Cost',
    primary: 'GPT-4o (Azure)',
    fallback: 'GPT-4o-mini (Azure)',
    tone: 'emerald',
  },
  SOVEREIGN_RING_FENCED: {
    label: 'Sovereign EU Ring-Fenced',
    primary: 'Mistral Large 2 (EU)',
    fallback: 'Llama-3.3-70B (Frankfurt)',
    tone: 'amber',
  },
};

export const SmartRoutingMatrix: React.FC = () => {
  const {
    routingRules,
    selectedTierFilter,
    setSelectedTierFilter,
    updateRoutingRule,
    addRoutingRule,
    simulateSpendPercent,
    toggleCircuitBreaker,
  } = useAegisStore();

  const [editingRule, setEditingRule] = useState<RoutingRule | null>(null);
  const [addModalOpen, setAddModalOpen] = useState(false);

  const [newGroupName, setNewGroupName] = useState('');
  const [newRoleCode, setNewRoleCode] = useState('ROLE_FINOPS_ANALYST');
  const [newTier, setNewTier] = useState<AiModelTier>('BALANCED_ENTERPRISE');
  const [newBudget, setNewBudget] = useState('10000');
  const [newTpm, setNewTpm] = useState('120000');
  const [newGeo, setNewGeo] = useState('EU-Central (Frankfurt) GDPR');

  const filteredRules =
    selectedTierFilter === 'ALL'
      ? routingRules
      : routingRules.filter((r) => r.modelTier === selectedTierFilter);

  const smartDowngradedCount = routingRules.filter(
    (r) => (r.currentSpendUsd / Math.max(1, r.monthlyBudgetCapUsd)) * 100 >= r.downgradeThresholdPercent
  ).length;
  const trippedCount = routingRules.filter((r) => r.circuitBreakerState === 'TRIPPED').length;

  const handleSaveEdit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!editingRule) return;
    updateRoutingRule(editingRule);
    setEditingRule(null);
  };

  const handleCreateRole = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newGroupName.trim()) return;
    const tierDefaults = TIER_META[newTier];
    addRoutingRule({
      groupName: newGroupName.trim(),
      roleCode: newRoleCode.trim().toUpperCase() || 'ROLE_CUSTOM_TEAM',
      modelTier: newTier,
      idpSource: 'Okta SSO + SCIM',
      scimStatus: 'SYNCED (Active)',
      primaryModel: tierDefaults.primary,
      fallbackModel: tierDefaults.fallback,
      monthlyBudgetCapUsd: Math.max(500, Number(newBudget) || 10000),
      warningThresholdPercent: 80,
      downgradeThresholdPercent: 90,
      tpmLimit: Math.max(10000, Number(newTpm) || 100000),
      geoRingFence: newGeo,
      autoContextPruning: true,
      semanticCacheEnabled: true,
      zdrHeaderEnforced: true,
    });
    setNewGroupName('');
    setAddModalOpen(false);
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -8 }}
      transition={{ duration: 0.2 }}
      className="space-y-6"
    >
      <header className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <Badge tone="emerald">RBAC Policy Matrix</Badge>
            {smartDowngradedCount > 0 && (
              <Badge tone="amber">{smartDowngradedCount} Smart-Downgraded</Badge>
            )}
            {trippedCount > 0 && <Badge tone="crimson">{trippedCount} Circuit Tripped</Badge>}
          </div>
          <h2 className="text-3xl font-display mt-2 text-slate-100">Smart Routing Matrix</h2>
          <p className="text-sm text-slate-400 mt-1">
            Map employee roles to AI model tiers, monthly USD caps, TPM limits, and automatic
            fallback rules.
          </p>
        </div>

        <button
          type="button"
          onClick={() => setAddModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold bg-professional-emerald text-obsidian-bg hover:bg-emerald-300 transition-colors self-start sm:self-auto"
        >
          <Plus size={16} /> Add Employee Role
        </button>
      </header>

      <div className="flex flex-wrap gap-2">
        {(['ALL', 'PREMIUM_FRONTIER', 'BALANCED_ENTERPRISE', 'EFFICIENT_LOW_COST', 'SOVEREIGN_RING_FENCED'] as const).map(
          (tier) => (
            <button
              key={tier}
              type="button"
              onClick={() => setSelectedTierFilter(tier)}
              className={`px-3.5 py-1.5 rounded-xl text-xs font-bold border transition-all ${
                selectedTierFilter === tier
                  ? 'bg-professional-blue/20 text-professional-blue border-professional-blue/50'
                  : 'bg-obsidian-surface/60 text-slate-400 border-obsidian-outline/30 hover:text-slate-200'
              }`}
            >
              {tier === 'ALL' ? `All Groups (${routingRules.length})` : TIER_META[tier].label}
            </button>
          )
        )}
      </div>

      <div className="grid gap-4">
        {filteredRules.map((rule) => {
          const usagePct = Math.min(
            100,
            (rule.currentSpendUsd / Math.max(1, rule.monthlyBudgetCapUsd)) * 100
          );
          const isTripped = rule.circuitBreakerState === 'TRIPPED';
          const isDowngraded = usagePct >= rule.downgradeThresholdPercent;
          const isWarning = usagePct >= rule.warningThresholdPercent && !isDowngraded;
          const statusTone = isTripped
            ? 'crimson'
            : isDowngraded || isWarning
              ? 'amber'
              : 'emerald';

          return (
            <Card key={rule.id} className="p-5 space-y-4">
              <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
                <div className="flex items-start gap-3.5">
                  <div
                    className={`p-2.5 rounded-xl shrink-0 ${
                      isTripped
                        ? 'bg-professional-crimson/15 text-professional-crimson'
                        : isDowngraded
                          ? 'bg-professional-amber/15 text-professional-amber'
                          : 'bg-professional-emerald/15 text-professional-emerald'
                    }`}
                  >
                    {isTripped ? <ShieldAlert size={22} /> : <RefreshCw size={22} />}
                  </div>
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <h3 className="text-lg font-display text-slate-100">{rule.groupName}</h3>
                      <Badge tone={statusTone}>{rule.roleCode}</Badge>
                      <Badge tone={TIER_META[rule.modelTier].tone}>
                        {TIER_META[rule.modelTier].label}
                      </Badge>
                    </div>
                    <p className="text-xs text-slate-400 mt-1">
                      {rule.idpSource} • {rule.scimStatus} • {rule.geoRingFence}
                    </p>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => setEditingRule(rule)}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-bold bg-obsidian-elevated text-slate-200 hover:text-professional-blue border border-obsidian-outline/40 self-start"
                >
                  <Edit3 size={13} /> Edit Limits
                </button>
              </div>

              <div className="grid sm:grid-cols-3 gap-3">
                <div className="p-3 rounded-xl bg-obsidian-bg/75 border border-obsidian-outline/25">
                  <p className="text-[10px] font-bold uppercase text-slate-500">Primary Model</p>
                  <p className="text-xs font-mono font-semibold text-slate-100 mt-0.5">
                    {rule.primaryModel}
                  </p>
                </div>
                <div className="p-3 rounded-xl bg-obsidian-bg/75 border border-obsidian-outline/25">
                  <p className="text-[10px] font-bold uppercase text-slate-500">
                    Fallback Route ({rule.downgradeThresholdPercent}%+)
                  </p>
                  <p className="text-xs font-mono font-semibold text-professional-amber mt-0.5">
                    {rule.fallbackModel}
                  </p>
                </div>
                <div className="p-3 rounded-xl bg-obsidian-bg/75 border border-obsidian-outline/25">
                  <p className="text-[10px] font-bold uppercase text-slate-500">Live Routing Verdict</p>
                  <p
                    className={`text-xs font-bold mt-0.5 ${
                      isTripped
                        ? 'text-professional-crimson'
                        : isDowngraded
                          ? 'text-professional-amber'
                          : 'text-professional-emerald'
                    }`}
                  >
                    {isTripped
                      ? 'PAUSED BY CIRCUIT BREAKER'
                      : isDowngraded
                        ? `ACTIVE FALLBACK → ${rule.fallbackModel}`
                        : isWarning
                          ? 'WARNING ZONE • PRUNING ARMED'
                          : 'PRIMARY TIER OPTIMAL'}
                  </p>
                </div>
              </div>

              <div className="space-y-2">
                <div className="flex flex-wrap justify-between gap-2 text-xs">
                  <span className="font-bold text-slate-400">
                    MONTHLY BUDGET &amp; TPM ({rule.currentTpm.toLocaleString()} /{' '}
                    {rule.tpmLimit.toLocaleString()} TPM)
                  </span>
                  <span
                    className={`font-mono font-bold ${
                      isDowngraded
                        ? 'text-professional-amber'
                        : isWarning
                          ? 'text-professional-blue'
                          : 'text-slate-200'
                    }`}
                  >
                    ${rule.currentSpendUsd.toLocaleString()} / $
                    {rule.monthlyBudgetCapUsd.toLocaleString()} ({usagePct.toFixed(1)}%)
                  </span>
                </div>
                <div className="h-2.5 w-full bg-obsidian-elevated rounded-full overflow-hidden">
                  <motion.div
                    initial={false}
                    animate={{ width: `${usagePct}%` }}
                    transition={{ type: 'spring', stiffness: 160, damping: 22 }}
                    className={`h-full rounded-full ${
                      isTripped
                        ? 'bg-professional-crimson'
                        : isDowngraded
                          ? 'bg-professional-amber'
                          : isWarning
                            ? 'bg-professional-blue'
                            : 'bg-professional-emerald'
                    }`}
                  />
                </div>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-3 pt-1 border-t border-obsidian-outline/20">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="text-[10px] font-bold uppercase tracking-wider text-slate-500">
                    Simulate Spend:
                  </span>
                  {[
                    { pct: 45, label: '45% Healthy' },
                    { pct: 84, label: '84% Warn' },
                    { pct: 97, label: '97% Downgrade' },
                  ].map((sim) => (
                    <button
                      key={sim.pct}
                      type="button"
                      onClick={() => simulateSpendPercent(rule.id, sim.pct)}
                      className="px-2.5 py-1 rounded-lg text-[11px] font-semibold bg-obsidian-bg border border-obsidian-outline/40 hover:border-professional-blue text-slate-300 hover:text-professional-blue transition-colors"
                    >
                      {sim.label}
                    </button>
                  ))}
                </div>

                <button
                  type="button"
                  onClick={() => toggleCircuitBreaker(rule.id)}
                  className={`inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-xl text-xs font-bold border transition-all ${
                    isTripped
                      ? 'bg-professional-crimson/20 text-professional-crimson border-professional-crimson/50 hover:bg-professional-crimson/30'
                      : 'bg-obsidian-elevated text-slate-300 border-obsidian-outline/40 hover:text-professional-crimson hover:border-professional-crimson/40'
                  }`}
                >
                  <AlertTriangle size={13} />
                  {isTripped ? 'Resume Traffic' : 'Trip Circuit Breaker'}
                </button>
              </div>
            </Card>
          );
        })}
      </div>

      <Modal
        open={Boolean(editingRule)}
        onClose={() => setEditingRule(null)}
        title="Edit Routing & Budget Limits"
        subtitle={editingRule?.groupName}
      >
        {editingRule && (
          <form onSubmit={handleSaveEdit} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">AI Model Tier</label>
              <select
                value={editingRule.modelTier}
                onChange={(e) => {
                  const nextTier = e.target.value as AiModelTier;
                  setEditingRule({
                    ...editingRule,
                    modelTier: nextTier,
                    primaryModel: TIER_META[nextTier].primary,
                    fallbackModel: TIER_META[nextTier].fallback,
                  });
                }}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100"
              >
                {Object.entries(TIER_META).map(([key, meta]) => (
                  <option key={key} value={key}>
                    {meta.label} ({meta.primary} → {meta.fallback})
                  </option>
                ))}
              </select>
            </div>
            <div className="grid sm:grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-bold text-slate-300 mb-1">
                  Monthly Cap (USD)
                </label>
                <input
                  type="number"
                  min={500}
                  step={500}
                  value={editingRule.monthlyBudgetCapUsd}
                  onChange={(e) =>
                    setEditingRule({
                      ...editingRule,
                      monthlyBudgetCapUsd: Math.max(500, Number(e.target.value) || 500),
                    })
                  }
                  className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-300 mb-1">TPM Limit</label>
                <input
                  type="number"
                  min={10000}
                  step={10000}
                  value={editingRule.tpmLimit}
                  onChange={(e) =>
                    setEditingRule({
                      ...editingRule,
                      tpmLimit: Math.max(10000, Number(e.target.value) || 10000),
                    })
                  }
                  className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
                />
              </div>
            </div>
            <div className="grid sm:grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-bold text-slate-300 mb-1">
                  Warning Zone (%)
                </label>
                <input
                  type="number"
                  min={50}
                  max={90}
                  value={editingRule.warningThresholdPercent}
                  onChange={(e) =>
                    setEditingRule({
                      ...editingRule,
                      warningThresholdPercent: Number(e.target.value) || 80,
                    })
                  }
                  className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-300 mb-1">
                  Auto-Downgrade (%)
                </label>
                <input
                  type="number"
                  min={60}
                  max={100}
                  value={editingRule.downgradeThresholdPercent}
                  onChange={(e) =>
                    setEditingRule({
                      ...editingRule,
                      downgradeThresholdPercent: Number(e.target.value) || 90,
                    })
                  }
                  className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
                />
              </div>
            </div>
            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setEditingRule(null)}
                className="px-4 py-2 rounded-xl text-xs font-bold text-slate-300 hover:bg-obsidian-elevated"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="px-5 py-2 rounded-xl text-xs font-bold bg-professional-blue text-obsidian-bg hover:bg-sky-300"
              >
                Update Policy
              </button>
            </div>
          </form>
        )}
      </Modal>

      <Modal
        open={addModalOpen}
        onClose={() => setAddModalOpen(false)}
        title="Add Employee Group Role"
        subtitle="Provision a new RBAC mapping into the Smart Routing Matrix."
      >
        <form onSubmit={handleCreateRole} className="space-y-4">
          <div className="grid sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">Group Name</label>
              <input
                type="text"
                required
                value={newGroupName}
                onChange={(e) => setNewGroupName(e.target.value)}
                placeholder="e.g. Global FinOps Analytics"
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">RBAC Role Code</label>
              <input
                type="text"
                value={newRoleCode}
                onChange={(e) => setNewRoleCode(e.target.value)}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
              />
            </div>
          </div>
          <div>
            <label className="block text-xs font-bold text-slate-300 mb-1">Assigned Model Tier</label>
            <select
              value={newTier}
              onChange={(e) => setNewTier(e.target.value as AiModelTier)}
              className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100"
            >
              {Object.entries(TIER_META).map(([key, meta]) => (
                <option key={key} value={key}>
                  {meta.label} ({meta.primary})
                </option>
              ))}
            </select>
          </div>
          <div className="grid sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">
                Monthly Budget (USD)
              </label>
              <input
                type="number"
                value={newBudget}
                onChange={(e) => setNewBudget(e.target.value)}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">TPM Limit</label>
              <input
                type="number"
                value={newTpm}
                onChange={(e) => setNewTpm(e.target.value)}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100"
              />
            </div>
          </div>
          <div>
            <label className="block text-xs font-bold text-slate-300 mb-1">Geo Ring-Fence</label>
            <input
              type="text"
              value={newGeo}
              onChange={(e) => setNewGeo(e.target.value)}
              className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100"
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={() => setAddModalOpen(false)}
              className="px-4 py-2 rounded-xl text-xs font-bold text-slate-300 hover:bg-obsidian-elevated"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2 rounded-xl text-xs font-bold bg-professional-emerald text-obsidian-bg hover:bg-emerald-300"
            >
              Provision Role
            </button>
          </div>
        </form>
      </Modal>
    </motion.div>
  );
};
