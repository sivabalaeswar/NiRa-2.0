# Legacy project inventory

Captured from the repositories' `main` refs on 2026-12-04.

| Project | Repository | Pinned commit | Notes |
|---|---|---|---|
| NiRa-Android | https://github.com/sivabalaeswar/NiRa-Android | `533160889a8adf33694adba030125f0207e3d935` | Android WebView client; includes the large Freya.glb avatar asset |
| AaNira | https://github.com/sivabalaeswar/AaNira | `ab4f15c5494bcc8f8d6b225010c56c748ccad881` | Private repository; access remains private |
| Aadhini-AI | https://github.com/sivabalaeswar/Aadhini-AI | `b5929794c7c06621c68aa930d81859b07ed9f3ac` | Aadhini platform / architecture |

## Preservation method

The separate Backup repository contains Git submodule pointers pinned to these exact commits. This preserves the original repositories and their histories without rewriting them.

**Important limitation:** Git submodules are references, not a self-contained copy of Git object databases. The original repositories must remain available. The private AaNira submodule requires authenticated access. A full independent mirror/archive still needs to be produced before treating Backup as a standalone disaster-recovery copy.

## Migration guardrails

- Do not delete or rewrite the original repositories.
- Inspect licenses and third-party notices before porting code.
- Do not copy secrets, API keys, tokens, personal records or private chat archives.
- Preserve Freya.glb and existing UI/animation assets unless a deliberate replacement is approved.
- Compare the installed Your Friend app revision with its source before integrating it.
- Do not modify the existing Termux services, ports or databases during the initial migration.
