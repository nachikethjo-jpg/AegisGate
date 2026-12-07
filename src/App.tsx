import React from 'react';
import { Activity, Fingerprint, GitBranch, Lock, Settings, Shield } from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';
import { useAegisStore } from './store';
import type { NavTab } from './types';
import { CommandCenter } from './components/CommandCenter';
import { DlpMaskingStudio } from './components/DlpMaskingStudio';
import { SmartRoutingMatrix } from './components/SmartRoutingMatrix';
import { AuditVaultAndEgress } from './components/AuditVaultAndEgress';
import { RepoBlueprintModal } from './components/RepoBlueprintModal';

const NAV_ITEMS: Array<{ id: NavTab; label: string; icon: React.ComponentType<{ size?: number }> }> =
  [
    { id: 'COMMAND', label: 'Command', icon: Activity },
    { id: 'DLP_MASKING', label: 'DLP Masking', icon: Shield },
    { id: 'SMART_ROUTING', label: 'Smart Routing', icon: Settings },
    { id: 'AUDIT_VAULT', label: 'Audit Vault', icon: Lock },
  ];

const App: React.FC = () => {
  const { selectedTab, setSelectedTab, repoModalOpen, setRepoModalOpen } = useAegisStore();

  return (
    <div className="min-h-screen bg-obsidian-bg text-slate-100 selection:bg-professional-blue selection:text-obsidian-bg pb-24 lg:pb-0 lg:pl-64">
      <nav
        aria-label="Primary navigation"
        className="fixed bottom-0 left-0 right-0 lg:top-0 lg:bottom-auto lg:left-0 lg:w-64 lg:h-screen bg-obsidian-surface/90 backdrop-blur-xl border-t lg:border-t-0 lg:border-r border-obsidian-outline/30 z-40"
      >
        <div className="flex lg:flex-col items-center justify-around lg:justify-start lg:gap-1.5 p-2.5 lg:p-5 h-full">
          <div className="hidden lg:flex items-center gap-3 mb-8 w-full px-2">
            <div className="w-10 h-10 rounded-xl bg-professional-blue/15 border border-professional-blue/40 flex items-center justify-center">
              <Shield className="text-professional-blue" size={22} />
            </div>
            <div>
              <h1 className="text-lg font-display tracking-tight leading-none text-slate-100">
                AegisGate
              </h1>
              <p className="text-[10px] text-slate-400 mt-1 uppercase font-bold tracking-widest">
                Web Security Proxy
              </p>
            </div>
          </div>

          {NAV_ITEMS.map((tab) => {
            const Icon = tab.icon;
            const active = selectedTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setSelectedTab(tab.id)}
                className={`relative flex flex-col lg:flex-row items-center lg:gap-3.5 px-3 py-2 lg:px-4 lg:py-3 rounded-xl transition-all lg:w-full ${
                  active
                    ? 'text-professional-blue lg:bg-professional-blue/10'
                    : 'text-slate-400 hover:text-slate-100 hover:bg-white/5'
                }`}
              >
                <Icon size={20} />
                <span className="text-[10px] lg:text-sm font-semibold mt-1 lg:mt-0">
                  {tab.label}
                </span>
                {active && (
                  <motion.span
                    layoutId="active-nav-indicator"
                    className="hidden lg:block ml-auto w-1.5 h-5 bg-professional-blue rounded-full"
                  />
                )}
              </button>
            );
          })}

          <div className="hidden lg:block mt-auto w-full space-y-3 pt-4 border-t border-obsidian-outline/25">
            <button
              type="button"
              onClick={() => setRepoModalOpen(true)}
              className="w-full flex items-center justify-center gap-2 px-3 py-2.5 rounded-xl text-xs font-bold bg-obsidian-elevated hover:bg-professional-blue/20 text-slate-200 hover:text-professional-blue border border-obsidian-outline/40 transition-colors"
            >
              <GitBranch size={14} /> GitHub Repo Details
            </button>
            <div className="flex items-center gap-3 px-2">
              <div className="w-8 h-8 rounded-full bg-professional-emerald/15 flex items-center justify-center">
                <Fingerprint className="text-professional-emerald" size={16} />
              </div>
              <div className="text-[11px]">
                <p className="text-slate-200 font-bold leading-tight">HSM-FIPS-140-3</p>
                <p className="text-slate-500">Node: EU-FRA-02</p>
              </div>
            </div>
          </div>
        </div>
      </nav>

      <div className="sticky top-0 z-30 flex items-center justify-between px-5 lg:px-10 py-3.5 bg-obsidian-bg/85 backdrop-blur-md border-b border-obsidian-outline/25">
        <div className="flex items-center gap-2.5">
          <div className="lg:hidden w-8 h-8 rounded-lg bg-professional-blue/15 border border-professional-blue/40 flex items-center justify-center">
            <Shield className="text-professional-blue" size={17} />
          </div>
          <span className="font-display font-bold text-sm lg:text-base text-slate-100 lg:hidden">
            AegisGate
          </span>
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider bg-professional-emerald/15 text-professional-emerald border border-professional-emerald/35">
            <span className="w-1.5 h-1.5 rounded-full bg-professional-emerald animate-pulse" />
            ZDR Enforced
          </span>
        </div>

        <button
          type="button"
          onClick={() => setRepoModalOpen(true)}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-bold bg-obsidian-surface hover:bg-professional-blue/15 text-slate-200 hover:text-professional-blue border border-obsidian-outline/40 transition-colors"
        >
          <GitBranch size={14} />
          <span>Repo Details</span>
        </button>
      </div>

      <main className="max-w-6xl mx-auto p-5 lg:p-10">
        <AnimatePresence mode="wait">
          {selectedTab === 'COMMAND' && <CommandCenter key="cmd" />}
          {selectedTab === 'DLP_MASKING' && <DlpMaskingStudio key="dlp" />}
          {selectedTab === 'SMART_ROUTING' && <SmartRoutingMatrix key="routing" />}
          {selectedTab === 'AUDIT_VAULT' && <AuditVaultAndEgress key="audit" />}
        </AnimatePresence>
      </main>

      <RepoBlueprintModal open={repoModalOpen} onClose={() => setRepoModalOpen(false)} />
    </div>
  );
};

export default App;
