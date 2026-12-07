import React, { useState } from 'react';
import {
  ArrowRightLeft,
  Download,
  Globe,
  History,
  KeyRound,
  RotateCcw,
  Search,
} from 'lucide-react';
import { motion } from 'framer-motion';
import { useAegisStore } from '../store';
import { Badge, Card } from './SharedUi';

export const AuditVaultAndEgress: React.FC = () => {
  const {
    auditLogs,
    tokenUsageHistory,
    egressNodes,
    auditSearchQuery,
    setAuditSearchQuery,
    toggleEgressFailover,
    rotateEgressKeys,
    resetDemoData,
  } = useAegisStore();

  const [subTab, setSubTab] = useState<'LOGS' | 'TOKENS' | 'EGRESS'>('LOGS');

  const query = auditSearchQuery.trim().toLowerCase();
  const filteredLogs = auditLogs.filter(
    (log) =>
      !query ||
      log.employeeGroup.toLowerCase().includes(query) ||
      log.sanitizedPromptSnippet.toLowerCase().includes(query) ||
      log.executedModel.toLowerCase().includes(query) ||
      log.hsmSignatureHash.toLowerCase().includes(query)
  );

  const filteredTokens = tokenUsageHistory.filter(
    (row) =>
      !query ||
      row.employeeRole.toLowerCase().includes(query) ||
      row.executedModelName.toLowerCase().includes(query) ||
      row.vaultEnvelopeCipher.toLowerCase().includes(query)
  );

  const handleExportJson = () => {
    const payload = {
      exportedAt: new Date().toISOString(),
      vaultEngine: 'AegisGate Web HSM-AES-256-GCM Ledger',
      accessLogs: auditLogs,
      tokenUsageHistory,
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `aegisgate-audit-vault-${Date.now()}.json`;
    a.click();
    URL.revokeObjectURL(url);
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
            <Badge tone="blue">HSM Audit Vault</Badge>
            <Badge tone="emerald">AES-256-GCM Local Ledger</Badge>
          </div>
          <h2 className="text-3xl font-display mt-2 text-slate-100">
            Audit Vault &amp; Provider Egress
          </h2>
          <p className="text-sm text-slate-400 mt-1">
            Inspect signed DLP interceptions, token cost reconciliation, and multi-cloud failover
            pools.
          </p>
        </div>

        <div className="flex items-center gap-2 self-start sm:self-auto">
          <button
            type="button"
            onClick={handleExportJson}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl text-xs font-bold bg-professional-blue/15 text-professional-blue border border-professional-blue/35 hover:bg-professional-blue/25 transition-colors"
          >
            <Download size={14} /> Export JSON
          </button>
          <button
            type="button"
            onClick={resetDemoData}
            title="Reset demo state"
            className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs font-bold bg-obsidian-surface text-slate-400 border border-obsidian-outline/40 hover:text-slate-100 transition-colors"
          >
            <RotateCcw size={14} /> Reset
          </button>
        </div>
      </header>

      <div className="inline-flex flex-wrap p-1 bg-obsidian-surface rounded-xl border border-obsidian-outline/30 gap-1">
        {(
          [
            { id: 'LOGS', label: `Access Logs (${auditLogs.length})` },
            { id: 'TOKENS', label: `Token Usage (${tokenUsageHistory.length})` },
            { id: 'EGRESS', label: `Egress HA (${egressNodes.length})` },
          ] as const
        ).map((item) => (
          <button
            key={item.id}
            type="button"
            onClick={() => setSubTab(item.id)}
            className={`px-4 py-2 rounded-lg text-xs font-bold transition-all ${
              subTab === item.id
                ? 'bg-obsidian-elevated text-professional-blue shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            {item.label}
          </button>
        ))}
      </div>

      {subTab !== 'EGRESS' && (
        <div className="relative">
          <Search
            className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500"
            size={16}
          />
          <input
            type="text"
            value={auditSearchQuery}
            onChange={(e) => setAuditSearchQuery(e.target.value)}
            placeholder="Filter by employee group, model, sanitized snippet, or HSM hash..."
            className="w-full bg-obsidian-surface/50 border border-obsidian-outline/40 rounded-xl py-2.5 pl-11 pr-4 text-sm text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-professional-blue"
          />
        </div>
      )}

      {subTab === 'LOGS' && (
        <div className="space-y-3">
          {filteredLogs.length === 0 ? (
            <div className="text-center py-16 bg-obsidian-surface/30 rounded-2xl border border-dashed border-obsidian-outline/40">
              <History className="mx-auto text-slate-600 mb-3" size={36} />
              <p className="text-sm text-slate-400">No encrypted vault entries match your filter.</p>
            </div>
          ) : (
            filteredLogs.map((log) => (
              <Card key={log.id} className="p-4 border-l-4 border-l-professional-emerald space-y-3">
                <div className="flex flex-wrap justify-between items-start gap-2">
                  <div>
                    <h4 className="font-bold text-slate-100 text-sm">{log.employeeGroup}</h4>
                    <p className="text-[11px] text-slate-400 font-mono">
                      {new Date(log.timestampEpochMs).toLocaleTimeString()} • {log.regionNode}
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    <Badge tone="blue">{log.detectedDlpTokens} Masked</Badge>
                    <Badge tone="emerald">{log.zdrVerified ? 'ZDR Verified' : 'Standard'}</Badge>
                  </div>
                </div>

                <div className="bg-obsidian-bg/85 p-3 rounded-xl border border-obsidian-outline/20 font-mono text-xs text-slate-300 break-words">
                  {log.sanitizedPromptSnippet}
                </div>

                <div className="flex flex-wrap items-center justify-between gap-4 text-xs">
                  <div className="flex flex-wrap gap-5">
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase font-bold block">
                        Routed Model
                      </span>
                      <span className="font-mono font-semibold text-professional-blue">
                        {log.executedModel}
                      </span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase font-bold block">
                        Optimization
                      </span>
                      <span className="text-slate-200">{log.optimizationApplied}</span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-500 uppercase font-bold block">
                        Est. Savings
                      </span>
                      <span className="font-mono font-semibold text-professional-emerald">
                        +${log.estimatedSavingsUsd.toFixed(4)}
                      </span>
                    </div>
                  </div>
                  <div className="text-left sm:text-right">
                    <span className="text-[10px] text-slate-500 uppercase font-bold block">
                      HSM Signature
                    </span>
                    <span className="font-mono text-[11px] text-slate-400">
                      {log.hsmSignatureHash}
                    </span>
                  </div>
                </div>
              </Card>
            ))
          )}
        </div>
      )}

      {subTab === 'TOKENS' && (
        <div className="space-y-3">
          {filteredTokens.map((row) => (
            <Card key={row.id} className="p-4 space-y-3">
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div>
                  <h4 className="text-sm font-bold text-slate-100">{row.employeeRole}</h4>
                  <p className="text-[11px] font-mono text-slate-400">
                    {new Date(row.recordedAtEpochMs).toLocaleTimeString()} • {row.vaultEnvelopeCipher}
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <Badge tone={row.wasSmartDowngraded ? 'amber' : 'blue'}>
                    {row.executedModelName}
                  </Badge>
                </div>
              </div>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
                <div className="p-2.5 rounded-xl bg-obsidian-bg/80 border border-obsidian-outline/20">
                  <span className="text-[10px] text-slate-500 uppercase font-bold block">
                    In / Out Tokens
                  </span>
                  <span className="font-mono font-semibold text-slate-100">
                    {row.promptInputTokens} / {row.completionOutputTokens}
                  </span>
                </div>
                <div className="p-2.5 rounded-xl bg-obsidian-bg/80 border border-obsidian-outline/20">
                  <span className="text-[10px] text-slate-500 uppercase font-bold block">
                    Saved Tokens
                  </span>
                  <span className="font-mono font-semibold text-professional-emerald">
                    -{row.prunedTokensSaved + row.cachedTokensSaved}
                  </span>
                </div>
                <div className="p-2.5 rounded-xl bg-obsidian-bg/80 border border-obsidian-outline/20">
                  <span className="text-[10px] text-slate-500 uppercase font-bold block">
                    Reconciled Cost
                  </span>
                  <span className="font-mono font-semibold text-professional-blue">
                    ${row.postCallReconciledCostUsd.toFixed(4)}
                  </span>
                </div>
                <div className="p-2.5 rounded-xl bg-obsidian-bg/80 border border-obsidian-outline/20">
                  <span className="text-[10px] text-slate-500 uppercase font-bold block">
                    TPM Snapshot
                  </span>
                  <span className="font-mono font-semibold text-slate-200">
                    {row.tpmSnapshot.toLocaleString()}
                  </span>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {subTab === 'EGRESS' && (
        <div className="grid md:grid-cols-2 gap-4">
          {egressNodes.map((node) => (
            <Card key={node.id} className="p-5 space-y-4">
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-start gap-3">
                  <div
                    className={`p-2.5 rounded-xl ${
                      node.status === 'HEALTHY'
                        ? 'bg-professional-emerald/15 text-professional-emerald'
                        : 'bg-professional-amber/15 text-professional-amber'
                    }`}
                  >
                    <Globe size={20} />
                  </div>
                  <div>
                    <h4 className="font-display font-bold text-base text-slate-100">
                      {node.providerName}
                    </h4>
                    <p className="text-xs text-slate-400">
                      {node.regionCode} • {node.complianceBadge}
                    </p>
                  </div>
                </div>
                <Badge tone={node.status === 'HEALTHY' ? 'emerald' : 'amber'}>
                  {node.status.replace('_', ' ')}
                </Badge>
              </div>

              <div className="grid grid-cols-3 gap-3 p-3 rounded-xl bg-obsidian-bg/75 border border-obsidian-outline/20 text-xs">
                <div>
                  <span className="text-[10px] text-slate-500 font-bold uppercase block">
                    Latency
                  </span>
                  <span className="font-mono font-bold text-slate-100">{node.latencyMs}ms</span>
                </div>
                <div>
                  <span className="text-[10px] text-slate-500 font-bold uppercase block">
                    Key Epoch
                  </span>
                  <span className="font-mono font-bold text-professional-blue">
                    #{node.keyRotationEpoch} ({node.activeKeyCount}k)
                  </span>
                </div>
                <div>
                  <span className="text-[10px] text-slate-500 font-bold uppercase block">Load</span>
                  <span className="font-mono font-bold text-slate-100">{node.loadPercent}%</span>
                </div>
              </div>

              <p className="text-[11px] text-slate-400">
                DR Failover Target:{' '}
                <span className="font-semibold text-slate-200">{node.failoverProvider}</span>
              </p>

              <div className="flex gap-2.5">
                <button
                  type="button"
                  onClick={() => rotateEgressKeys(node.id)}
                  className="flex-1 py-2.5 px-3 bg-obsidian-elevated hover:bg-professional-blue/20 hover:text-professional-blue text-xs font-bold rounded-xl border border-obsidian-outline/30 transition-all inline-flex items-center justify-center gap-1.5"
                >
                  <KeyRound size={14} /> Rotate Keys
                </button>
                <button
                  type="button"
                  onClick={() => toggleEgressFailover(node.id)}
                  className={`flex-1 py-2.5 px-3 text-xs font-bold rounded-xl border transition-all inline-flex items-center justify-center gap-1.5 ${
                    node.status === 'FAILOVER_ACTIVE'
                      ? 'bg-professional-amber/20 text-professional-amber border-professional-amber/40'
                      : 'bg-obsidian-elevated hover:bg-professional-amber/15 hover:text-professional-amber border-obsidian-outline/30'
                  }`}
                >
                  <ArrowRightLeft size={14} />
                  {node.status === 'FAILOVER_ACTIVE' ? 'Restore Primary' : 'Failover Test'}
                </button>
              </div>
            </Card>
          ))}
        </div>
      )}
    </motion.div>
  );
};
