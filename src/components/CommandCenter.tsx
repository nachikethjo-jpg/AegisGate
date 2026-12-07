import React from 'react';
import {
  ArrowUpRight,
  ChevronRight,
  Database,
  Globe,
  RefreshCw,
  Shield,
  Sliders,
  Zap,
} from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';
import { useAegisStore } from '../store';
import { Badge, Card } from './SharedUi';

const ARCHITECTURE_LAYERS = [
  {
    id: 1,
    title: 'Global Ingress Layer',
    subtitle: 'Zero-Trust Identity & Regional Geo-Routing',
    icon: Globe,
    badge: 'SSO / SCIM / RBAC',
    controls: [
      'SSO / IdP Integration: Authenticates users via Okta, Microsoft Entra ID, and Ping Identity.',
      'SCIM Lifecycle Provisioning: Automatically syncs onboarding, department transfers, and seat revocation.',
      'RBAC Policy Mapping: Assigns Support to efficient tiers and R&D / Legal to frontier or sovereign models.',
      'Global Traffic Manager: Geo-routes payloads to the nearest regional proxy node for sub-45ms overhead.',
    ],
  },
  {
    id: 2,
    title: 'Inline Security & Compliance Engine',
    subtitle: 'Real-Time DLP Inspection, Token Masking & HSM Audit Vault',
    icon: Shield,
    badge: 'GDPR • PCI • ZDR',
    controls: [
      'Real-Time DLP Inspection: Scans outbound text for PII, PHI, PCI-DSS PANs, secrets, and trade-secret IP.',
      'Synthetic Token Masking: Swaps sensitive tokens with reversible synthetic placeholders before egress.',
      'Geographic Ring-Fencing: Guarantees EU payloads never leave GDPR Frankfurt nodes.',
      'ZDR Enforcer & HSM Audit Vault: Injects Zero-Data-Retention headers and signs SHA-256 vault entries.',
    ],
  },
  {
    id: 3,
    title: 'Token Analytics & Budget Controller',
    subtitle: 'Pre-Call Estimation, Dual-Metric Quotas & Reconciliation',
    icon: Database,
    badge: 'TPM + USD CAPS',
    controls: [
      'Pre-Call Tokenization: Forecasts maximum prompt execution cost before hitting upstream providers.',
      'Dual-Metric Quota Tracker: Monitors TPM burst rates alongside rolling monthly department USD caps.',
      'Post-Call Reconciliation: Logs exact input/output tokens and reconciled spend per employee role.',
      'Multi-Stage Warning System: Escalates at 80% warning zone and enforces smart routing at 90%+ caps.',
    ],
  },
  {
    id: 4,
    title: 'Proprietary Optimization Engines',
    subtitle: 'Circuit Breaker, Dynamic Pruner, Smart Router & Semantic Cache',
    icon: Zap,
    badge: 'FINOPS CORE',
    controls: [
      'Runaway Agent Circuit Breaker: Detects recursive autonomous loops and forces an instant traffic pause.',
      'Dynamic Prompt Pruner: Compresses conversational fluff to trim token usage by up to 32% in warning zones.',
      'Cross-Model Smart Router: Transparently downgrades over-cap groups to cost-efficient fallback models.',
      'Team Semantic Cache: Serves matching repeat enterprise queries locally at zero upstream token cost.',
    ],
  },
  {
    id: 5,
    title: 'High-Availability Provider Egress',
    subtitle: 'Enterprise Key Load Balancer & Cross-Cloud Disaster Recovery',
    icon: RefreshCw,
    badge: '99.99% SLA',
    controls: [
      'Enterprise Key Load Balancer: Rotates across multi-contract corporate API keys to prevent 429 limits.',
      'Cross-Cloud Disaster Recovery: Fails over seamlessly from Azure OpenAI to AWS Bedrock or GCP Vertex AI.',
    ],
  },
];

export const CommandCenter: React.FC = () => {
  const {
    expandedArchLayer,
    setExpandedArchLayer,
    setSelectedTab,
    routingRules,
    dlpRules,
    egressNodes,
    auditLogs,
  } = useAegisStore();

  const totalSpend = routingRules.reduce((acc, r) => acc + r.currentSpendUsd, 0);
  const totalCap = routingRules.reduce((acc, r) => acc + r.monthlyBudgetCapUsd, 0);
  const usagePct = totalCap > 0 ? (totalSpend / totalCap) * 100 : 0;
  const totalRedacted = dlpRules.reduce((acc, r) => acc + r.interceptedCount, 0);
  const healthyNodes = egressNodes.filter((n) => n.status === 'HEALTHY').length;
  const totalSavings = auditLogs.reduce((acc, l) => acc + l.estimatedSavingsUsd, 0);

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
            <Badge tone="emerald">Gateway Online</Badge>
            <Badge tone="blue">5-Layer Zero-Trust</Badge>
          </div>
          <h2 className="text-3xl font-display mt-2 text-slate-100">Command Center</h2>
          <p className="text-sm text-slate-400 mt-1">
            Real-time enterprise proxy telemetry, DLP governance, and token FinOps control plane.
          </p>
        </div>
        <div className="text-left sm:text-right">
          <p className="text-[11px] text-slate-400 font-bold uppercase tracking-widest">
            Global Control SLA
          </p>
          <p className="text-lg text-professional-emerald font-mono font-semibold">
            99.99% • 38ms Avg
          </p>
        </div>
      </header>

      <Card className="p-6 bg-gradient-to-br from-obsidian-surface via-obsidian-surface to-professional-blue-container/25 border-professional-blue/25">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
          <div>
            <p className="text-[10px] text-slate-400 font-bold tracking-widest uppercase mb-1">
              DLP Tokens Redacted
            </p>
            <p className="text-2xl md:text-3xl font-display text-professional-blue">
              {totalRedacted.toLocaleString()}
            </p>
            <p className="text-[11px] text-slate-500 mt-1">
              {dlpRules.filter((r) => r.isEnabled).length}/{dlpRules.length} rules armed
            </p>
          </div>
          <div>
            <p className="text-[10px] text-slate-400 font-bold tracking-widest uppercase mb-1">
              Monthly Cap Util
            </p>
            <p className="text-2xl md:text-3xl font-display text-professional-amber">
              {usagePct.toFixed(1)}%
            </p>
            <p className="text-[11px] text-slate-500 mt-1">
              ${totalSpend.toLocaleString()} / ${totalCap.toLocaleString()}
            </p>
          </div>
          <div>
            <p className="text-[10px] text-slate-400 font-bold tracking-widest uppercase mb-1">
              Vault Reconciled Savings
            </p>
            <p className="text-2xl md:text-3xl font-display text-professional-emerald">
              ${(12480 + totalSavings * 100).toLocaleString(undefined, { maximumFractionDigits: 0 })}
            </p>
            <p className="text-[11px] text-slate-500 mt-1">Pruning + Smart Routing + Cache</p>
          </div>
          <div>
            <p className="text-[10px] text-slate-400 font-bold tracking-widest uppercase mb-1">
              Regional Egress Pools
            </p>
            <p className="text-2xl md:text-3xl font-display text-slate-100">
              {healthyNodes}/{egressNodes.length}
            </p>
            <p className="text-[11px] text-slate-500 mt-1">US-East • EU-FRA • AP-SG</p>
          </div>
        </div>
      </Card>

      <div className="grid md:grid-cols-2 gap-4">
        <Card
          onClick={() => setSelectedTab('DLP_MASKING')}
          className="p-5 flex items-start justify-between gap-4 border-professional-blue/25"
        >
          <div className="space-y-2">
            <div className="w-10 h-10 rounded-xl bg-professional-blue/15 text-professional-blue flex items-center justify-center">
              <Shield size={20} />
            </div>
            <h3 className="text-base font-display text-slate-100">
              Real-Time DLP Token Masking Studio
            </h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Test live split-view synthetic placeholder swapping for PCI cards, SSNs, secrets, and
              IP codenames before committing to the HSM audit vault.
            </p>
          </div>
          <ArrowUpRight className="text-professional-blue shrink-0" size={20} />
        </Card>

        <Card
          onClick={() => setSelectedTab('SMART_ROUTING')}
          className="p-5 flex items-start justify-between gap-4 border-professional-emerald/25"
        >
          <div className="space-y-2">
            <div className="w-10 h-10 rounded-xl bg-professional-emerald/15 text-professional-emerald flex items-center justify-center">
              <Sliders size={20} />
            </div>
            <h3 className="text-base font-display text-slate-100">
              Smart Routing &amp; RBAC Budget Matrix
            </h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Configure employee group model tiers, simulate 45% / 84% / 97% spend thresholds, and
              control runaway-agent circuit breakers.
            </p>
          </div>
          <ArrowUpRight className="text-professional-emerald shrink-0" size={20} />
        </Card>
      </div>

      <section className="space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-xs font-bold text-professional-blue uppercase tracking-widest">
            5-Layer Gateway Architecture Mind Map
          </h3>
          <span className="text-[11px] text-slate-500">Click any layer to inspect controls</span>
        </div>

        <div className="grid gap-3">
          {ARCHITECTURE_LAYERS.map((layer) => {
            const isOpen = expandedArchLayer === layer.id;
            const Icon = layer.icon;
            return (
              <div
                key={layer.id}
                className={`rounded-2xl border transition-all ${
                  isOpen
                    ? 'bg-obsidian-surface border-professional-blue/45 ring-1 ring-professional-blue/15'
                    : 'bg-obsidian-surface/45 border-obsidian-outline/25 hover:border-obsidian-outline/50'
                }`}
              >
                <button
                  type="button"
                  onClick={() => setExpandedArchLayer(isOpen ? null : layer.id)}
                  className="w-full flex items-center gap-4 p-4 text-left"
                >
                  <div
                    className={`w-10 h-10 rounded-xl flex items-center justify-center shrink-0 transition-colors ${
                      isOpen
                        ? 'bg-professional-blue text-obsidian-bg'
                        : 'bg-obsidian-elevated text-slate-300'
                    }`}
                  >
                    <Icon size={20} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-[11px] font-mono text-slate-500">0{layer.id}</span>
                      <span className="font-bold text-sm text-slate-100">{layer.title}</span>
                      <Badge tone={isOpen ? 'blue' : 'emerald'}>{layer.badge}</Badge>
                    </div>
                    <p className="text-xs text-slate-400 mt-0.5 truncate">{layer.subtitle}</p>
                  </div>
                  <ChevronRight
                    size={18}
                    className={`text-slate-400 shrink-0 transition-transform duration-200 ${
                      isOpen ? 'rotate-90 text-professional-blue' : ''
                    }`}
                  />
                </button>

                <AnimatePresence initial={false}>
                  {isOpen && (
                    <motion.div
                      initial={{ height: 0, opacity: 0 }}
                      animate={{ height: 'auto', opacity: 1 }}
                      exit={{ height: 0, opacity: 0 }}
                      transition={{ duration: 0.2 }}
                      className="overflow-hidden"
                    >
                      <ul className="px-4 pb-4 pt-1 ml-14 space-y-2 border-t border-obsidian-outline/20">
                        {layer.controls.map((item) => (
                          <li
                            key={item}
                            className="text-xs text-slate-300 flex items-start gap-2 leading-relaxed"
                          >
                            <span className="w-1.5 h-1.5 rounded-full bg-professional-blue mt-1.5 shrink-0" />
                            <span>{item}</span>
                          </li>
                        ))}
                      </ul>
                    </motion.div>
                  )}
                </AnimatePresence>
              </div>
            );
          })}
        </div>
      </section>
    </motion.div>
  );
};
