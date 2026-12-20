# RUI-Tweak — Agent Rules

This file defines mandatory rules for all work in this repository.

## Project Status

- Phase 1 (research and design) is complete.
- Do not implement Phase 2 application code, run upstream/root scripts, apply tweaks, or perform device-modifying actions unless the user gives explicit approval in the conversation.
- Receiving or reading handoff/research documents is not approval to implement.

## Reference Repository Protection

- The `references/` directory contains third-party repositories used exclusively for local research and implementation reference.
- NEVER stage, commit, push, publish, or upload any files from `references/` to the remote repository.
- NEVER remove or bypass the `/references/` entry in `.gitignore`.
- NEVER use force-add to include ignored reference files.
- NEVER register reference repositories as Git submodules.
- NEVER modify the original upstream source files inside `references/`.
- Before every commit or push, verify that no files from `references/` are included.
- Any upstream code integrated into RUI-Tweak must comply with its original license and attribution requirements.

## Source Control Safety

- Preserve existing research documents and workspace files unless the user explicitly asks to change them.
- Do not force-push or overwrite existing remote history.
- Before every commit/push, review the staged file list and confirm `references/` remains local-only and untracked.
- Do not commit signing keys, credentials, `local.properties`, IDE-local files, build outputs, or temporary caches.

## Implementation Guardrails (for future approved phases)

- Do not copy upstream scripts/XML/binaries into the app without license review and required attribution.
- Do not run shell commands directly from UI code; root operations must go through a typed allowlisted executor with preview, conflict checks, baseline capture, journaling, and rollback.
- Do not guess device/ROM/KernelSU support; require device evidence before behavior-changing changes.
