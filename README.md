# AegisGate — Enterprise Token Governance & Zero-Trust AI Security Gateway

[![Web Stack](https://img.shields.io/badge/Web-React%2018%20%7C%20TypeScript%20%7C%20Tailwind%20PWA-38BDF8?logo=react&logoColor=white)](#quick-start-web-software)
[![Android Companion](https://img.shields.io/badge/Android-Jetpack%20Compose%20%7C%20Room-34D399?logo=android&logoColor=white)](#android-companion-app)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](.github/workflows/ci.yml)

**AegisGate** is a cross-platform **Progressive Web Application (PWA)** control plane and real-time proxy simulator for an **Enterprise Token Governance & Zero-Trust AI Security Gateway**. Built for desktop and mobile browsers across **Windows, macOS, Linux, iOS, and Android**, it actively intercepts outbound prompts to enforce inline DLP token masking, optimize LLM token spend, manage GDPR/PIPL geographic ring-fencing, and preserve HSM-signed audit logs.

---

## Recommended GitHub Repository Metadata

| Field | Recommended Value |
| :--- | :--- |
| **Repository Name** | `aegisgate-web-gateway` |
| **About Description** | `Zero-Trust Enterprise AI Security Gateway & Token Governance Web Control Plane (React + TypeScript + PWA): real-time DLP masking, smart model routing & HSM audit vault.` |
| **Topics / Tags** | `enterprise-ai`, `ai-gateway`, `zero-trust`, `dlp`, `token-governance`, `llm-security`, `gdpr-compliance`, `react`, `typescript`, `tailwindcss`, `vite`, `pwa` |
| **License** | Apache License 2.0 |

---

## 5-Layer Zero-Trust Architecture

```text
┌────────────────────────────────────────────────────────────────────────────┐
│ 1. GLOBAL INGRESS LAYER (Zero-Trust Identity)                              │
│    • Okta / Entra ID / Ping SSO  • SCIM Provisioning  • RBAC  • Geo-Route │
└─────────────────────────────────────┬──────────────────────────────────────┘
                                      ▼
┌────────────────────────────────────────────────────────────────────────────┐
│ 2. INLINE SECURITY & COMPLIANCE ENGINE                                     │
│    • Real-Time DLP Inspection    • Synthetic Token Masking (<SYNTH_*>)     │
│    • GDPR/PIPL Ring-Fencing      • ZDR Headers  • HSM-Signed Audit Vault   │
└─────────────────────────────────────┬──────────────────────────────────────┘
                                      ▼
┌────────────────────────────────────────────────────────────────────────────┐
│ 3. TOKEN ANALYTICS & BUDGET CONTROLLER                                     │
│    • Pre-Call Cost Estimation    • Dual-Metric Quotas (TPM + Monthly USD)  │
│    • Post-Call Reconciliation    • 80% Warning / 90% Auto-Downgrade Caps   │
└─────────────────────────────────────┬──────────────────────────────────────┘
                                      ▼
┌────────────────────────────────────────────────────────────────────────────┐
│ 4. PROPRIETARY OPTIMIZATION ENGINES                                        │
│    • Runaway Agent Circuit Breaker   • Dynamic Prompt Pruner (-32% fluff)  │
│    • Cross-Model Smart Router        • Team Semantic Cache (0-token hits)  │
└─────────────────────────────────────┬──────────────────────────────────────┘
                                      ▼
┌────────────────────────────────────────────────────────────────────────────┐
│ 5. HIGH-AVAILABILITY PROVIDER EGRESS                                       │
│    • Corporate API Key Pool Rotation • Multi-Cloud DR (Azure ↔ Bedrock)    │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## Core Capabilities

- **Command Center**: Live gateway KPIs, ZDR/HSM node status, quick-launch spotlights, and an interactive expandable 5-layer architecture map.
- **Real-Time DLP Token Masking Studio**: Responsive split-view inspector where Pane A accepts raw prompts and Pane B live-renders sanitized payloads with highlighted `<SYNTH_*>` placeholders, replacement tables, Dynamic Prompt Pruner toggles, preset attack scenarios, and custom regex rule creation.
- **Smart Routing & RBAC Matrix**: Maps employee roles to AI model tiers (`Premium Frontier`, `Balanced Enterprise`, `Efficient Low-Cost`, `Sovereign EU Ring-Fenced`), with interactive `45%` / `84%` / `97%` budget simulators, policy limit editors, new role provisioning, and runaway-agent circuit breakers.
- **Encrypted Audit Vault & Multi-Cloud Egress HA**: Persisted HSM-signed Access Logs, reconciled Token Usage History ledger, live search, JSON audit log export, enterprise key pool rotation, and cross-cloud disaster recovery failover controls.
- **Built-In GitHub Blueprint Modal**: One-tap copy buttons inside the app header for repository metadata and web deployment commands.

---

## Quick Start (Web Software)

### Prerequisites
- Node.js **20+** and `npm`

### Run Locally (Windows / macOS / Linux)
```bash
git clone https://github.com/<your-org>/aegisgate-web-gateway.git
cd aegisgate-web-gateway
npm install
npm run dev
```
Open `http://localhost:3000` in Chrome, Edge, Safari, or Firefox. Because AegisGate ships with a PWA `manifest.json`, you can install it directly as a standalone desktop or mobile app.

### Production Build & Hosting
```bash
npm run build
npm run preview
```
Deploy the generated `dist/` output directly to **Vercel**, **Netlify**, **Cloudflare Pages**, **GitHub Pages**, or any Nginx container. No external API keys or backend secrets are required for the interactive control plane.

---

## Android Companion App

The `/app` directory contains a synchronized native **Android (Kotlin + Jetpack Compose + Material 3 + Room)** companion build implementing the same 4-tab control plane and local Room Encrypted Audit Vault.

```bash
gradle :app:assembleDebug
```

---

## Security & Secrets Hygiene

- Never commit `.env`, `local.properties`, or signing keystores (`.jks`, `debug.keystore`).
- See [SECURITY.md](SECURITY.md) for responsible vulnerability disclosure.
- See [CONTRIBUTING.md](CONTRIBUTING.md) for development standards and PR guidelines.

## License

Licensed under the **Apache License, Version 2.0**. See [LICENSE](LICENSE) for full details.
