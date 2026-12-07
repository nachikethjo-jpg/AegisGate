import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  Fingerprint,
  Plus,
  Scissors,
  Shield,
  ShieldAlert,
  Sparkles,
} from 'lucide-react';
import { motion } from 'framer-motion';
import { computeLiveMaskingPreview, PRESET_SCENARIOS, useAegisStore } from '../store';
import { Badge, Card, Modal } from './SharedUi';

export const DlpMaskingStudio: React.FC = () => {
  const {
    draftPrompt,
    setDraftPrompt,
    dlpRules,
    toggleDlpRule,
    addDlpRule,
    livePruneToggle,
    setLivePruneToggle,
    routingRules,
    selectedGroupIndex,
    setSelectedGroupIndex,
    applyPreset,
    runInspection,
    latestInspection,
  } = useAegisStore();

  const [ruleModalOpen, setRuleModalOpen] = useState(false);
  const [categoryName, setCategoryName] = useState('');
  const [complianceFramework, setComplianceFramework] = useState('GDPR / Custom Policy');
  const [regexPattern, setRegexPattern] = useState('');
  const [syntheticPlaceholder, setSyntheticPlaceholder] = useState('<SYNTH_CUSTOM_TOKEN>');
  const [severity, setSeverity] = useState<'CRITICAL' | 'HIGH' | 'MEDIUM'>('HIGH');
  const [regexError, setRegexError] = useState('');

  const preview = useMemo(
    () => computeLiveMaskingPreview(draftPrompt, dlpRules, livePruneToggle),
    [draftPrompt, dlpRules, livePruneToggle]
  );

  const highlightMasked = (text: string) => {
    const parts = text.split(/(<SYNTH_[A-Z0-9_]+>)/g);
    return parts.map((part, idx) =>
      part.startsWith('<SYNTH_') ? (
        <span
          key={idx}
          className="inline-block px-1.5 py-0.5 mx-0.5 rounded-md bg-professional-blue/20 text-professional-blue border border-professional-blue/45 font-mono text-xs font-semibold"
        >
          {part}
        </span>
      ) : (
        <span key={idx}>{part}</span>
      )
    );
  };

  const handleCreateRule = (e: React.FormEvent) => {
    e.preventDefault();
    if (!categoryName.trim() || !regexPattern.trim()) {
      setRegexError('Category name and regex pattern are required.');
      return;
    }
    try {
      // Validate syntax before saving
      new RegExp(regexPattern.trim(), 'gi');
    } catch {
      setRegexError('Invalid regular expression syntax.');
      return;
    }

    const formattedPlaceholder = syntheticPlaceholder.trim().startsWith('<SYNTH_')
      ? syntheticPlaceholder.trim().toUpperCase()
      : `<SYNTH_${syntheticPlaceholder.trim().replace(/[^a-zA-Z0-9_]/g, '_').toUpperCase()}>`;

    addDlpRule({
      categoryName: categoryName.trim(),
      complianceFramework: complianceFramework.trim() || 'Enterprise DLP',
      regexPattern: regexPattern.trim(),
      syntheticPlaceholder: formattedPlaceholder,
      severity,
      isEnabled: true,
    });

    setCategoryName('');
    setRegexPattern('');
    setSyntheticPlaceholder('<SYNTH_CUSTOM_TOKEN>');
    setRegexError('');
    setRuleModalOpen(false);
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
            <Badge tone="blue">Inline Security Proxy</Badge>
            <Badge tone="emerald">ZDR Headers Armed</Badge>
          </div>
          <h2 className="text-3xl font-display mt-2 text-slate-100">DLP Token Masking Studio</h2>
          <p className="text-sm text-slate-400 mt-1">
            Live split-view de-identification swaps PII, PCI, secrets, and trade IP before upstream
            AI egress.
          </p>
        </div>

        <button
          type="button"
          onClick={() => setLivePruneToggle(!livePruneToggle)}
          className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold border transition-all self-start sm:self-auto ${
            livePruneToggle
              ? 'bg-professional-emerald/15 text-professional-emerald border-professional-emerald/40'
              : 'bg-obsidian-surface text-slate-400 border-obsidian-outline/40'
          }`}
        >
          <Scissors size={14} />
          Dynamic Prompt Pruner: {livePruneToggle ? 'ON' : 'OFF'}
        </button>
      </header>

      <div className="flex flex-wrap items-center gap-2">
        <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400 mr-1">
          Presets:
        </span>
        {PRESET_SCENARIOS.map((preset) => (
          <button
            key={preset.id}
            type="button"
            onClick={() => applyPreset(preset)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold bg-obsidian-surface border border-obsidian-outline/40 hover:border-professional-blue/60 hover:text-professional-blue text-slate-200 transition-colors"
          >
            <Sparkles size={12} className="text-professional-blue" />
            {preset.label}
          </button>
        ))}
      </div>

      <Card className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="text-xs text-slate-300">
          <span className="font-bold text-slate-100">Active Employee Group Policy:</span> Used for
          budget caps, geo ring-fencing, smart downgrade, and HSM audit signing.
        </div>
        <select
          aria-label="Select employee group"
          value={selectedGroupIndex}
          onChange={(e) => setSelectedGroupIndex(Number(e.target.value))}
          className="bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3 py-2 text-xs font-semibold text-slate-100 focus:outline-none focus:border-professional-blue"
        >
          {routingRules.map((rule, idx) => (
            <option key={rule.id} value={idx}>
              {rule.groupName} ({rule.geoRingFence})
            </option>
          ))}
        </select>
      </Card>

      <div className="grid lg:grid-cols-2 gap-5">
        <div className="space-y-2.5">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-bold uppercase tracking-widest text-slate-400">
              Pane A • Raw Outbound Prompt
            </h3>
            <span className="text-xs font-mono text-slate-400">
              {preview.rawTokenEstimate} est. tokens
            </span>
          </div>
          <div className="relative">
            <textarea
              value={draftPrompt}
              onChange={(e) => setDraftPrompt(e.target.value)}
              rows={7}
              placeholder="Enter or paste an enterprise prompt containing sensitive data..."
              className="w-full bg-obsidian-surface/60 border border-obsidian-outline/40 rounded-2xl p-4 text-sm text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-professional-blue focus:ring-1 focus:ring-professional-blue/30 transition-all resize-none leading-relaxed"
            />
            {preview.detectedMatches.length > 0 && (
              <div className="absolute top-3 right-3 inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-professional-crimson/20 border border-professional-crimson/40 text-professional-crimson text-[10px] font-bold">
                <ShieldAlert size={12} />
                {preview.detectedMatches.length} Sensitive Match
                {preview.detectedMatches.length === 1 ? '' : 'es'}
              </div>
            )}
          </div>
        </div>

        <div className="space-y-2.5">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-bold uppercase tracking-widest text-professional-blue">
              Pane B • Sanitized Egress Payload
            </h3>
            <span className="text-xs font-mono text-professional-emerald">
              {preview.postMaskAndPruneTokenEstimate} tokens (-{preview.tokensSavedCount} pruned)
            </span>
          </div>
          <div className="min-h-[186px] bg-obsidian-bg border border-professional-blue/35 rounded-2xl p-4 text-sm font-mono text-slate-200 leading-relaxed overflow-y-auto">
            {draftPrompt.trim() ? (
              highlightMasked(preview.prunedAndMaskedText)
            ) : (
              <span className="text-slate-500">
                Waiting for outbound prompt input to run real-time DLP masking...
              </span>
            )}
          </div>
        </div>
      </div>

      {preview.detectedMatches.length > 0 && (
        <Card className="p-4 space-y-3 border-professional-blue/25">
          <div className="flex items-center justify-between">
            <h4 className="text-xs font-bold uppercase tracking-widest text-slate-300">
              Live Synthetic Replacement Mapping
            </h4>
            <Badge tone="blue">{preview.detectedMatches.length} Swapped</Badge>
          </div>
          <div className="grid sm:grid-cols-2 gap-2.5">
            {preview.detectedMatches.map((m, idx) => (
              <div
                key={`${m.placeholderToken}-${idx}`}
                className="flex items-center justify-between gap-3 p-2.5 rounded-xl bg-obsidian-bg/80 border border-obsidian-outline/25 text-xs"
              >
                <div className="min-w-0">
                  <p className="font-semibold text-slate-200 truncate">{m.categoryName}</p>
                  <p className="font-mono text-[11px] text-professional-crimson line-through truncate">
                    {m.rawMatchedValue}
                  </p>
                </div>
                <span className="font-mono text-[11px] font-semibold text-professional-blue shrink-0">
                  {m.placeholderToken}
                </span>
              </div>
            ))}
          </div>
        </Card>
      )}

      <button
        type="button"
        onClick={runInspection}
        disabled={!draftPrompt.trim()}
        className="w-full py-3.5 px-6 bg-professional-blue hover:bg-sky-300 disabled:opacity-40 text-obsidian-bg font-bold text-sm rounded-2xl transition-all flex items-center justify-center gap-2 active:scale-[0.99] shadow-lg shadow-professional-blue/15"
      >
        <Fingerprint size={18} />
        Inspect, Route &amp; Commit to Encrypted Audit Vault
      </button>

      {latestInspection && (
        <Card className="p-4 border-professional-emerald/40 bg-professional-emerald-container/15">
          <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
            <div className="flex items-center gap-2 text-professional-emerald text-xs font-bold">
              <CheckCircle2 size={16} />
              Committed &amp; HSM-Signed Verdict
            </div>
            <span className="text-[11px] font-mono text-slate-400">{latestInspection.hsmHash}</span>
          </div>
          <div className="grid sm:grid-cols-3 gap-3 text-xs">
            <div>
              <span className="text-slate-400 block text-[10px] uppercase font-bold">
                Executed Model
              </span>
              <span className="font-mono font-semibold text-slate-100">
                {latestInspection.executedModel}
              </span>
            </div>
            <div>
              <span className="text-slate-400 block text-[10px] uppercase font-bold">
                Geo Ring-Fence
              </span>
              <span className="font-semibold text-slate-100">{latestInspection.geoNodeUsed}</span>
            </div>
            <div>
              <span className="text-slate-400 block text-[10px] uppercase font-bold">
                Optimization Applied
              </span>
              <span className="font-semibold text-professional-emerald">
                {latestInspection.optimizationSummary}
              </span>
            </div>
          </div>
        </Card>
      )}

      <section className="space-y-3 pt-2">
        <div className="flex items-center justify-between">
          <h3 className="text-xs font-bold uppercase tracking-widest text-slate-400">
            Inline DLP Masking Rule Registry
          </h3>
          <button
            type="button"
            onClick={() => setRuleModalOpen(true)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-bold bg-professional-blue/15 text-professional-blue border border-professional-blue/35 hover:bg-professional-blue/25 transition-colors"
          >
            <Plus size={14} /> Add Custom Rule
          </button>
        </div>

        <div className="grid md:grid-cols-2 gap-3">
          {dlpRules.map((rule) => (
            <Card key={rule.id} className="p-4 flex items-center justify-between gap-4">
              <div className="flex items-start gap-3 min-w-0">
                <div
                  className={`p-2 rounded-xl shrink-0 ${
                    rule.isEnabled
                      ? 'bg-professional-blue/15 text-professional-blue'
                      : 'bg-obsidian-elevated text-slate-500'
                  }`}
                >
                  <Shield size={18} />
                </div>
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <p className="text-sm font-bold text-slate-100 truncate">{rule.categoryName}</p>
                    <Badge tone={rule.severity === 'CRITICAL' ? 'crimson' : 'amber'}>
                      {rule.complianceFramework}
                    </Badge>
                  </div>
                  <p className="text-[11px] font-mono text-professional-blue mt-1 truncate">
                    {rule.syntheticPlaceholder}
                  </p>
                  <p className="text-[10px] font-mono text-slate-500 mt-0.5 truncate">
                    {rule.regexPattern} • {rule.interceptedCount.toLocaleString()} hits
                  </p>
                </div>
              </div>

              <button
                type="button"
                role="switch"
                aria-checked={rule.isEnabled}
                aria-label={`Toggle ${rule.categoryName}`}
                onClick={() => toggleDlpRule(rule.id)}
                className={`w-11 h-6 rounded-full relative transition-colors shrink-0 ${
                  rule.isEnabled ? 'bg-professional-blue' : 'bg-slate-700'
                }`}
              >
                <span
                  className={`block w-4 h-4 rounded-full bg-white transition-transform ${
                    rule.isEnabled ? 'translate-x-6' : 'translate-x-1'
                  }`}
                />
              </button>
            </Card>
          ))}
        </div>
      </section>

      <Modal
        open={ruleModalOpen}
        onClose={() => setRuleModalOpen(false)}
        title="Add Custom DLP Masking Rule"
        subtitle="Define a live regex detector and synthetic token placeholder."
      >
        <form onSubmit={handleCreateRule} className="space-y-4">
          <div>
            <label className="block text-xs font-bold text-slate-300 mb-1">Category Name</label>
            <input
              type="text"
              value={categoryName}
              onChange={(e) => setCategoryName(e.target.value)}
              placeholder="e.g. Internal Employee Badge ID"
              className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 focus:outline-none focus:border-professional-blue"
            />
          </div>
          <div className="grid sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">
                Compliance Framework
              </label>
              <input
                type="text"
                value={complianceFramework}
                onChange={(e) => setComplianceFramework(e.target.value)}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 focus:outline-none focus:border-professional-blue"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-300 mb-1">Severity</label>
              <select
                value={severity}
                onChange={(e) => setSeverity(e.target.value as 'CRITICAL' | 'HIGH' | 'MEDIUM')}
                className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm text-slate-100 focus:outline-none focus:border-professional-blue"
              >
                <option value="CRITICAL">CRITICAL</option>
                <option value="HIGH">HIGH</option>
                <option value="MEDIUM">MEDIUM</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-xs font-bold text-slate-300 mb-1">Regex Pattern</label>
            <input
              type="text"
              value={regexPattern}
              onChange={(e) => {
                setRegexPattern(e.target.value);
                setRegexError('');
              }}
              placeholder="e.g. \bEMP-\d{6}\b"
              className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-slate-100 focus:outline-none focus:border-professional-blue"
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-slate-300 mb-1">
              Synthetic Placeholder
            </label>
            <input
              type="text"
              value={syntheticPlaceholder}
              onChange={(e) => setSyntheticPlaceholder(e.target.value)}
              className="w-full bg-obsidian-bg border border-obsidian-outline/50 rounded-xl px-3.5 py-2.5 text-sm font-mono text-professional-blue focus:outline-none focus:border-professional-blue"
            />
          </div>
          {regexError && <p className="text-xs text-professional-crimson">{regexError}</p>}
          <div className="flex justify-end gap-2 pt-2">
            <button
              type="button"
              onClick={() => setRuleModalOpen(false)}
              className="px-4 py-2 rounded-xl text-xs font-bold text-slate-300 hover:bg-obsidian-elevated"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2 rounded-xl text-xs font-bold bg-professional-blue text-obsidian-bg hover:bg-sky-300"
            >
              Save DLP Rule
            </button>
          </div>
        </form>
      </Modal>
    </motion.div>
  );
};
