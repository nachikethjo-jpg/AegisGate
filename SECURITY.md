# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :---: |
| `1.x` (Web PWA & Android Companion) | ✅ |

## Reporting a Vulnerability

Because **AegisGate** focuses on Zero-Trust AI security, DLP token masking, and compliance auditing, please report suspected vulnerabilities privately rather than opening a public GitHub Issue.

1. Use **GitHub Private Vulnerability Reporting** under the repository's **Security → Advisories** tab.
2. Include a clear description of the issue, affected module (`src/` web app or `app/` Android companion), reproduction steps, and potential security impact.
3. Expect an initial acknowledgment within **48 hours** and a remediation timeline after triage.

## Secret & Credential Hygiene

- Never commit `.env`, `local.properties`, API keys, bearer tokens, or signing keystores (`*.jks`, `debug.keystore`).
- Custom DLP regex patterns should avoid catastrophic backtracking (ReDoS).
- All outbound examples and test fixtures must use synthetic, non-production credentials and card numbers.
