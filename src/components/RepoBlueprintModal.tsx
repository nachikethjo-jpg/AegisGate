import React from 'react';
import { Badge, CopyField, Modal } from './SharedUi';

export const GITHUB_REPO_BLUEPRINT = {
  repoName: 'aegisgate-web-gateway',
  aboutDescription:
    'Zero-Trust Enterprise AI Security Gateway & Token Governance Web Control Plane (React + TypeScript + PWA): real-time DLP masking, smart model routing & HSM audit vault.',
  topics: [
    'enterprise-ai',
    'ai-gateway',
    'zero-trust',
    'dlp',
    'token-governance',
    'llm-security',
    'gdpr-compliance',
    'react',
    'typescript',
    'tailwindcss',
    'vite',
    'pwa',
  ],
  license: 'Apache-2.0',
  quickStartCommand: 'npm install && npm run dev',
  productionBuildCommand: 'npm run build && npm run preview',
};

export const RepoBlueprintModal: React.FC<{ open: boolean; onClose: () => void }> = ({
  open,
  onClose,
}) => (
  <Modal
    open={open}
    onClose={onClose}
    title="GitHub Repository Blueprint"
    subtitle="Copy-ready metadata for publishing AegisGate Web on GitHub."
  >
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <Badge tone="blue">Web Software Primary</Badge>
        <Badge tone="emerald">License: {GITHUB_REPO_BLUEPRINT.license}</Badge>
        <Badge tone="violet">Windows • macOS • iOS • Android</Badge>
      </div>

      <CopyField label="Repository Name" value={GITHUB_REPO_BLUEPRINT.repoName} />
      <CopyField
        label="About Description"
        value={GITHUB_REPO_BLUEPRINT.aboutDescription}
        mono={false}
      />
      <CopyField label="Topics / Tags" value={GITHUB_REPO_BLUEPRINT.topics.join(', ')} />

      <div className="flex flex-wrap gap-1.5">
        {GITHUB_REPO_BLUEPRINT.topics.map((topic) => (
          <span
            key={topic}
            className="px-2 py-0.5 rounded-md text-[11px] font-mono bg-obsidian-bg border border-obsidian-outline/40 text-professional-blue"
          >
            #{topic}
          </span>
        ))}
      </div>

      <CopyField label="Run Locally (Web Dev Server)" value={GITHUB_REPO_BLUEPRINT.quickStartCommand} />
      <CopyField
        label="Build for Vercel / Netlify / Docker"
        value={GITHUB_REPO_BLUEPRINT.productionBuildCommand}
      />
    </div>
  </Modal>
);
