# RUI-Tweak - Agent Rules

This file defines mandatory rules for all work in this repository.

## Project Status

- Phase 1 (research and design) is complete. Final scope/architecture is documented but **not owner-approved for implementation** until the owner explicitly approves.
- **Phase 2A bootstrap is owner-approved** (project/tooling/UI/config foundation only).
- **Phase 2C root detection & read-only device diagnostics are owner-approved** (explicit root authorization check via libsu, read-only device diagnostics, no tweak behavior). This approval does **not** authorize tweak implementation, system property/settings modifications, mount operations, upstream script execution, security-protection bypasses, background privileged services, or Phase 2D/Phase 3.
- Do not implement Phase 2/3 application code beyond the approved Phase 2A+2C scope, run upstream/root scripts, apply tweaks, or perform device-modifying actions unless the user gives explicit approval in the conversation.
- Receiving or reading handoff/research documents is not approval to implement.

## Finalized Scope & Architecture (owner decisions — canonical)

- Canonical scope/design docs: `docs/FINAL_FEATURE_SCOPE.md`, `docs/UNIFIED_FEATURE_CATALOG.md`, `docs/INTEGRATION_DECISIONS.md`, `docs/BLURNIE_TECHNICAL_DESIGN.md`, `docs/STELLAR_SELECTED_FEATURES.md`, `docs/TWEAK_RUNTIME_LIFECYCLE.md`, `docs/RESOURCE_OWNERSHIP.md`, `docs/COMPATIBILITY.md`, `docs/ARCHITECTURE.md`, `docs/IMPLEMENTATION_ROADMAP.md`, `docs/TESTING_STRATEGY.md`, `PHASE_2_HANDOFF.md`. Historical `docs/integration/*` and earlier Phase 1 docs are supporting evidence, not scope overrides.
- **TrueColorOS:** preserve complete relevant feature set (RUI-VIS-001..RUI-VIS-010 user-facing functionality). Redesign required: replace destructive AOD zero-fill restore with original-state restore; centralize shared resource ownership; explicit confirmation for disruptive operations; compatibility handling for unsupported features.
- **Blurnie:** preserve all relevant capabilities RUI-VIS-011..RUI-VIS-029 as in-scope candidates (including former RESEARCH REQUIRED/DEFER). Retain RUI-VIS-030 (OEM extension integrity) as mandatory infrastructure. Exclude RUI-VIS-031 only (unrelated locale/BT global side effects absent from installed v2.1). Do not import Blurnie implementation unchanged.
- **Blurnie architecture:** Hybrid staged only — Layer 1 Runtime Visual Engine; Layer 2 Managed Boot Capability Profile (minimal, explicit); Layer 3 OEM Extension Manager (per-file delta from current firmware baseline). **Whole-directory OEM extension replacement is forbidden.** No blind upstream property/XML copy, no upstream scripts.
- **Stellar:** include only the 10 owner-selected features (Display 1-5, Performance 6-9, Power 10) defined in `docs/STELLAR_SELECTED_FEATURES.md` (RUI-DSP-001..005, RUI-PRF-001..004, RUI-PWR-001). No full Stellar module, no opaque daemon, no optimization presets, no extra features without owner approval. No device spoofing, no thermal/security bypass, no game-restriction bypass, no essential-system interference.
- **Dedup/ownership:** merge TC+Blurnie animation-tier ownership of `persist.sys.oplus.anim_level` into one controller; do not preserve Blurnie's conflicting duplicate values; do not assume `ro.oplus.animationlevel` == `persist.sys.oplus.anim_level`. Preserve Glass Blur and Live CC Blur as distinct user-facing features when behavior differs; consolidate shared-resource ownership/conflict resolution.
- **Status model:** owner approval != implementation readiness. Every approved feature keeps explicit research/implementation/validation/compatibility status; blocked features remain in scope with reason.
- No feature may be silently removed or added without explicit owner approval.

## Reference Repository Protection

- The `references/` directory contains third-party repositories used exclusively for local research and implementation reference.
- NEVER stage, commit, push, publish, or upload any files from `references/` to the remote repository.
- NEVER remove or bypass the `/references/` entry in `.gitignore`.
- NEVER use force-add to include ignored reference files.
- NEVER register reference repositories as Git submodules.
- NEVER modify the original upstream source files inside `references/`.
- Before every commit or push, verify that no files from `references/` are included.
- Any upstream code integrated into RUI-Tweak must comply with its original license and attribution requirements.

## Local Diagnostics Protection

- The `diagnostics/` directory is reserved for local-only raw device dumps, logs, captures, and investigation artifacts.
- NEVER stage, commit, push, publish, or upload any files from `diagnostics/` to the remote repository.
- NEVER remove or bypass the `/diagnostics/` entry in `.gitignore`.
- NEVER use force-add to include ignored diagnostics files.
- Raw diagnostic dumps must remain strictly local-only. Only sanitized, non-sensitive summaries may be documented in tracked files.
- Before every commit or push, verify that no files from `diagnostics/` are included.

## Source Control Safety

- Preserve existing research documents and workspace files unless the user explicitly asks to change them.
- Do not force-push or overwrite existing remote history.
- Before every commit/push, review the staged file list and confirm `references/` and `diagnostics/` remain local-only and untracked.
- Do not commit signing keys, credentials, `local.properties`, IDE-local files, build outputs, or temporary caches.

## Atomic Commit Policy

- Commit changes immediately after completing each small, coherent, and independently verifiable unit of work.
- NEVER accumulate an entire development phase into one large commit.
- Review `git status`, `git diff`, and `git diff --staged` before committing.
- Stage files or individual diff hunks selectively according to the purpose of each commit.
- Separate unrelated changes, even when they occur within the same file.
- Group multiple files only when they belong to the same logical change.
- Keep features, bug fixes, refactoring, dependency changes, documentation, and tests appropriately separated.
- Every implementation commit should leave the affected code in a consistent and preferably buildable state.
- Do not create artificial one-file commits when multiple files form an inseparable change.
- Use Conventional Commits with concise, descriptive commit messages.
- Never include unrelated pre-existing workspace changes.
- Never stage or commit `references/`, `diagnostics/`, credentials, build artifacts, or local archives.
- Do not squash completed atomic commits into large batches.
- Commit continuously during development rather than postponing commits until the end of a milestone.
- Local commits are authorized for completed units of work. Remote pushes remain subject to owner approval.

## Source Code Documentation Style

- In application/source code, keep comments and code docs short, direct, and non-rambling. Explain only non-obvious intent, constraints, or safety reasoning.
- Do not add verbose narrative comments, redundant restatements of code, or sprawling documentation blocks in source files.
- Peripheral/build/config files (for example Gradle, manifests, CI, scripts, and project metadata) may include fuller explanatory comments when they help maintainability.

## Implementation Guardrails (for future approved phases)

- Do not copy upstream scripts/XML/binaries into the app without license review and required attribution.
- Do not run shell commands directly from UI code; root operations must go through a typed allowlisted executor with preview, conflict checks, baseline capture, journaling, and rollback.
- Do not guess device/ROM/KernelSU support; require device evidence before behavior-changing changes.
- Prefer public Android APIs for device diagnostics whenever possible.
- Never hardcode target device specifications into application logic.
- Preserve SELinux Enforcing and all platform security protections.

