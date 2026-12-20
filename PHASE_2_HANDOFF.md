# RUI-Tweak — Phase 2 Handoff (Canonical)

**Status:** Final scope/architecture documented. **Owner approval required before any Phase 2 implementation.**
**Date:** 2026-12-20

## 1. Read first (canonical)
- `AGENTS.md` (rules + finalized scope/architecture constraints)
- `docs/FINAL_FEATURE_SCOPE.md`
- `docs/UNIFIED_FEATURE_CATALOG.md`
- `docs/INTEGRATION_DECISIONS.md`
- `docs/BLURNIE_TECHNICAL_DESIGN.md`
- `docs/STELLAR_SELECTED_FEATURES.md`
- `docs/TWEAK_RUNTIME_LIFECYCLE.md`
- `docs/RESOURCE_OWNERSHIP.md`
- `docs/COMPATIBILITY.md`
- `docs/ARCHITECTURE.md`
- `docs/IMPLEMENTATION_ROADMAP.md`
- `docs/TESTING_STRATEGY.md`

Historical evidence (not scope overrides): `docs/integration/*`, `docs/REPOSITORY_ANALYSIS.md`, `docs/FEATURE_INVENTORY.md`, `docs/CONFLICT_MATRIX.md`, `docs/STELLAR_ANALYSIS.md`, `docs/DEVICE_BASELINE.md`.

## 2. What is approved (scope)
- **TrueColorOS:** preserve RUI-VIS-001..RUI-VIS-010 functionality (AOD status/control/modes, animation tier, glass blur, live CC blur, contour, live alert, manual SystemUI restart). Redesign required.
- **Blurnie:** preserve RUI-VIS-011..RUI-VIS-029 relevant capabilities (blur/rendering, animation/wallpaper, launcher). RUI-VIS-030 OEM extension integrity mandatory. RUI-VIS-031 excluded (unrelated locale/BT side effects).
- **Stellar (only 10):** RUI-DSP-001..005, RUI-PRF-001..004, RUI-PWR-001. No other Stellar features/daemon/presets.
- **Approval != implementation readiness.** Blocked/unverified features remain in scope with status.

## 3. Non-negotiable architecture decisions
- Hybrid staged: **Layer 1 Runtime Visual Engine + Layer 2 Managed Boot Capability Profile + Layer 3 OEM Extension Manager**.
- **Whole-directory OEM extension replacement is forbidden.**
- One owner per mutable resource; baseline snapshot before first mutation; restore original state (AOD no zero-fill).
- `persist.sys.oplus.anim_level` has one controller (merge TC+Blurnie). No Blurnie duplicate 1/2. Do not assume `ro.oplus.animationlevel == persist.sys.oplus.anim_level`.
- Glass Blur and Live CC Blur remain distinct user features; shared `debug.systemui.gaussblur_level` uses claim/refcount ownership.
- OEM-declared != verified functional support. No unnecessary duplicate OEM declarations.
- No spoofing, no thermal/security/SELinux bypass, no game-restriction bypass, no essential-system interference.
- No upstream scripts/binaries/XML blind copy. No shell from UI.

## 4. RMX3943 evidence snapshot (Config A/B)
- A (Blurnie active, TC active): Blurnie bind mounts active; 5/1 extension files visible (module hashes). 7 blur/animation props set.
- B (Blurnie disabled, TC active): no overlay; OEM stock 41/18 extension files visible. Props reverted/changed.
- Causal mapping for visual loss is **not proven** (multiple deltas). AOD secure settings changed during A/B window (unattributed).
- Stock B already contains blockable/fluid/fluid_replace_ntf; missing wallpaper/zoom and selected launcher flags.

## 5. Implementation order (after approval)
- **Phase 2:** app foundation + root permission handling + read-only diagnostics + local state.
- **Phase 3:** registry, ownership/journal, dependency/conflict, typed executor, preview/readback/rollback.
- **Phase 4:** Visual Engine (4A TC runtime; 4B validated boot prop profile; 4C validated per-file OEM XML delta).
- **Phase 5:** 10 Stellar-selected features only.
- **Phase 6:** integration testing (feature/combined/reboot/OTA/rollback/conflict/power/thermal/notifications).

First milestone: Phase 2 + Phase 3 skeleton + RUI-VIS-001 read-only diagnostics only. No writes.

## 6. Blockers / evidence gaps before writes
- Per-change causal isolation for A/B visual loss (one delta at a time).
- Per-feature effect proof on RMX3943 (runtime props/settings, boot props, XML deltas).
- Safe Layer 3 per-file apply mechanism (no whole-dir mount) under KernelSU.
- Semantics of `ro.oplus.gaussianlevel`, `ro.oplus.animationlevel`, `disable_window_blurs`, `ro.launcher.blur.appLaunch`, `ro.oplus.display.disable.volume_blur`.
- Volume blur mechanism precedence (prop vs OEM systemui feature).
- Stellar mechanism proof (display write path, CPU/GPU/IO nodes, SF latency knob, safe GMS background method).
- OTA/build drift handling and rollback verification.

## 7. Safety / repo rules
- Never stage/commit/publish `references/` or `diagnostics/`.
- No commit/push before owner review.
- No device modification/scripts/mounts during design phase.

