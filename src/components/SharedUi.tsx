import React, { useState } from 'react';
import { Check, Copy, X } from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';

export type BadgeTone = 'blue' | 'emerald' | 'amber' | 'crimson' | 'violet';

export const Badge: React.FC<{ children: React.ReactNode; tone?: BadgeTone }> = ({
  children,
  tone = 'blue',
}) => {
  const styles: Record<BadgeTone, string> = {
    blue: 'bg-professional-blue-container/40 text-professional-blue border-professional-blue/30',
    emerald:
      'bg-professional-emerald-container/40 text-professional-emerald border-professional-emerald/30',
    amber: 'bg-professional-amber-container/40 text-professional-amber border-professional-amber/30',
    crimson:
      'bg-professional-crimson-container/40 text-professional-crimson border-professional-crimson/30',
    violet:
      'bg-professional-violet-container/40 text-professional-violet border-professional-violet/30',
  };

  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-md text-[10px] font-bold border uppercase tracking-wider whitespace-nowrap ${styles[tone]}`}
    >
      {children}
    </span>
  );
};

export const Card: React.FC<{
  children: React.ReactNode;
  className?: string;
  onClick?: () => void;
}> = ({ children, className = '', onClick }) => (
  <div
    onClick={onClick}
    className={`bg-obsidian-surface/65 backdrop-blur-sm border border-obsidian-outline/30 rounded-2xl transition-all duration-200 ${
      onClick
        ? 'cursor-pointer hover:border-professional-blue/50 hover:bg-obsidian-surface/90'
        : ''
    } ${className}`}
  >
    {children}
  </div>
);

export const Modal: React.FC<{
  open: boolean;
  onClose: () => void;
  title: string;
  subtitle?: string;
  children: React.ReactNode;
}> = ({ open, onClose, title, subtitle, children }) => (
  <AnimatePresence>
    {open && (
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm"
        onClick={onClose}
      >
        <motion.div
          initial={{ opacity: 0, scale: 0.96, y: 12 }}
          animate={{ opacity: 1, scale: 1, y: 0 }}
          exit={{ opacity: 0, scale: 0.96, y: 12 }}
          transition={{ duration: 0.18 }}
          onClick={(e) => e.stopPropagation()}
          className="w-full max-w-xl max-h-[88vh] overflow-y-auto bg-obsidian-surface border border-obsidian-outline/50 rounded-2xl shadow-2xl"
        >
          <div className="sticky top-0 z-10 flex items-start justify-between gap-4 px-6 py-4 bg-obsidian-surface/95 backdrop-blur border-b border-obsidian-outline/30">
            <div>
              <h3 className="text-lg font-display font-bold text-slate-100">{title}</h3>
              {subtitle && <p className="text-xs text-slate-400 mt-0.5">{subtitle}</p>}
            </div>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close modal"
              className="p-2 rounded-lg text-slate-400 hover:text-white hover:bg-obsidian-elevated transition-colors"
            >
              <X size={18} />
            </button>
          </div>
          <div className="p-6">{children}</div>
        </motion.div>
      </motion.div>
    )}
  </AnimatePresence>
);

export const CopyField: React.FC<{
  label: string;
  value: string;
  mono?: boolean;
}> = ({ label, value, mono = true }) => {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(value);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard API unavailable in restricted contexts
    }
  };

  return (
    <div className="space-y-1.5">
      <div className="flex items-center justify-between">
        <span className="text-[11px] font-bold uppercase tracking-wider text-slate-400">
          {label}
        </span>
        <button
          type="button"
          onClick={handleCopy}
          className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-semibold bg-obsidian-elevated hover:bg-professional-blue/20 text-professional-blue transition-colors"
        >
          {copied ? <Check size={12} /> : <Copy size={12} />}
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <div
        className={`p-3 rounded-xl bg-obsidian-bg/90 border border-obsidian-outline/30 text-xs text-slate-200 break-words select-all ${
          mono ? 'font-mono' : 'font-sans'
        }`}
      >
        {value}
      </div>
    </div>
  );
};
