# RUI-Tweak — Final Feature Scope

**Status:** canonical scope (owner decisions recorded). **Not approved for implementation start.**
**Date:** 2026-12-20
**Basis:** AGENTS.md, Phase 1 docs, `docs/integration/*`, TrueColorOS/Blurnie/Stellar source inspection, RMX3943 live Config A/B evidence, owner decisions in this conversation.

## 1. Scope rules

- Owner approval of scope != implementation readiness. Every feature keeps `research / implementation / validation / compatibility` status.
- No feature may be silently removed or added without explicit owner approval.
- Stellar is limited to the 10 owner-selected features only.
- Blurnie implementation is not imported unchanged; functionality is preserved through redesign.

## 2. Approved TrueColorOS scope (retain, redesign)

| Feature ID | User-facing functionality | Scope decision | Notes |
|---|---|---|---|
| RUI-VIS-001 | AOD status / diagnostics | IN SCOPE (RETAIN) | Read-only diagnostics. |
| RUI-VIS-002 | AOD master control | IN SCOPE (RETAIN WITH REDESIGN) | Replace zero-fill disable with original-state restore. |
| RUI-VIS-003 | Full/partial AOD mode | IN SCOPE (RETAIN WITH REDESIGN) | Sub-mode under AOD owner. |
| RUI-VIS-004 | All-day panoramic AOD | IN SCOPE (RETAIN WITH REDESIGN) | Sub-mode; power warning; baseline restore. |
| RUI-VIS-005 | Animation / blur tier selection | IN SCOPE (MERGE/REDESIGN) | One unified controller for `persist.sys.oplus.anim_level`; no Blurnie duplicate conflicting values. |
| RUI-VIS-006 | Control Center glass blur | IN SCOPE (RETAIN WITH REDESIGN) | Distinct user feature; shared-resource ownership with RUI-VIS-007. |
| RUI-VIS-007 | Live Control Center blur | IN SCOPE (RETAIN WITH REDESIGN) | Distinct user feature; transactional/claim-based shared resource handling. |
| RUI-VIS-008 | Contour glow | IN SCOPE (RETAIN WITH REDESIGN) | Single-key baseline restore. |
| RUI-VIS-009 | Live alert blur | IN SCOPE (RETAIN WITH REDESIGN) | Baseline restore. |
| RUI-VIS-010 | Manual SystemUI restart / appropriate refresh mechanism | IN SCOPE (RETAIN WITH REDESIGN) | Explicit confirmation; no auto restart; only when needed. |

Required redesign constraints (all apply): original-state restore (no AOD zero-fill), centralized resource ownership, explicit confirmation for disruptive operations, compatibility handling for unsupported features, no success claim without readback/effective-state verification.

## 3. Approved Blurnie scope (retain capability, redesign implementation)

All relevant RUI-VIS-011..RUI-VIS-029 capabilities are **IN SCOPE candidates** (owner-approved). Former RESEARCH REQUIRED/DEFER entries remain in scope with status tracked separately.

### Blur / rendering capabilities
| Feature ID | Capability | Scope |
|---|---|---|
| RUI-VIS-011 | SurfaceFlinger background blur | IN SCOPE (REDESIGN) |
| RUI-VIS-012 | Media panel background blur | IN SCOPE (REDESIGN) |
| RUI-VIS-013 | OEM gaussian blur level | IN SCOPE (REDESIGN) |
| RUI-VIS-014 | OEM animation level | IN SCOPE (REDESIGN; not assumed equal to RUI-VIS-005 key) |
| RUI-VIS-015 | Launcher blur / app-launch behavior | IN SCOPE (RESEARCH REQUIRED) |
| RUI-VIS-016 | Volume blur | IN SCOPE (RESEARCH REQUIRED) |
| RUI-VIS-017 | Window blur policy | IN SCOPE (RESEARCH REQUIRED; ambiguous semantics) |
| RUI-VIS-018 | Rounded corner capability | IN SCOPE (DEFERRED/RESEARCH REQUIRED; no A/B effect observed) |

### Animation / wallpaper capabilities
| Feature ID | Capability | Scope |
|---|---|---|
| RUI-VIS-019 | Blockable animation | IN SCOPE (ALREADY PROVIDED BY OEM on RMX3943 stock B; retain as no-op/verify) |
| RUI-VIS-020 | Fluid entry animation | IN SCOPE (ALREADY PROVIDED BY OEM on stock B) |
| RUI-VIS-021 | Fluid notification replacement | IN SCOPE (ALREADY PROVIDED BY OEM on stock B) |
| RUI-VIS-022 | Wallpaper animation | IN SCOPE (REDESIGN; missing in stock B, present in A overlay) |
| RUI-VIS-023 | Zoom wallpaper | IN SCOPE (REDESIGN; missing in stock B) |
| RUI-VIS-027 | Spring app-start animation | IN SCOPE (REDESIGN; missing in stock B) |

### Launcher capabilities
| Feature ID | Capability | Scope |
|---|---|---|
| RUI-VIS-024 | Premium launcher capabilities (`DEVICE_LEVEL_HIGH`) | IN SCOPE (REDESIGN) |
| RUI-VIS-025 | Recent apps vibration | IN SCOPE (REDESIGN) |
| RUI-VIS-026 | Launcher garbage-collection policy | IN SCOPE (RESEARCH REQUIRED; perf impact unknown) |
| RUI-VIS-028 | Launcher layout selection (`DISABLE_USE_NEW_LAYOUT`) | IN SCOPE (RESEARCH REQUIRED; regressive risk) |
| RUI-VIS-029 | Automatic search widget addition | IN SCOPE (DEFERRED; unrelated to visual effect, home-screen side effect) |

### Mandatory infrastructure / exclusions
| Feature ID | Item | Scope |
|---|---|---|
| RUI-VIS-030 | OEM extension integrity | IN SCOPE (MANDATORY INFRASTRUCTURE) |
| RUI-VIS-031 | Locale/BT global side effects | EXCLUDED WITH JUSTIFICATION (unrelated; absent in installed Blurnie v2.1; null in A/B) |

## 4. Approved Stellar-Tweaks scope (only 10 features)

Only these 10 owner-selected features are in scope. No full module, no opaque daemon, no presets, no extra features.

| Feature ID | Feature | Category |
|---|---|---|
| RUI-DSP-001 | Maximum refresh rate | Display |
| RUI-DSP-002 | Minimum refresh rate | Display |
| RUI-DSP-003 | Force refresh rate | Display |
| RUI-DSP-004 | Battery saver refresh-rate policy | Display |
| RUI-DSP-005 | Removal of default OS-level FPS limitations, where supported | Display |
| RUI-PRF-001 | CPU governor management | Performance |
| RUI-PRF-002 | GPU governor management | Performance |
| RUI-PRF-003 | I/O scheduler management | Performance |
| RUI-PRF-004 | Adaptive SurfaceFlinger latency | Performance |
| RUI-PWR-001 | Google Play Services background activity management | Power management |

Constraints: no device spoofing, no thermal/security bypass, no game-restriction bypass, no essential-system interference. Unsupported/unverifiable features remain in scope as implementation-blocked with reason.

## 5. Architecture decisions (final)

- Hybrid staged architecture: **Layer 1 Runtime Visual Engine** + **Layer 2 Managed Boot Capability Profile** + **Layer 3 OEM Extension Manager**.
- Whole-directory OEM extension replacement is **forbidden**.
- OEM extension changes must be narrowly scoped deltas derived from current firmware baseline (Config B stock view), validated, reversible, OTA-aware.
- Runtime and boot-dependent features share one UI/lifecycle model: requested / pending / verified active / drifted / needs recovery.
- No background privileged daemon/service unless a verified feature genuinely requires it.

## 6. Out of scope / excluded

- Any Stellar feature outside RUI-DSP-001..005, RUI-PRF-001..004, RUI-PWR-001.
- Blurnie RUI-VIS-031 side effects.
- Whole-dir OEM extension mount/replace, blind upstream prop/XML copy, upstream installer scripts.
- Device spoofing, thermal safeguard bypass, security/SELinux weakening, game restriction bypass, essential system interference.
- Phase 2 implementation until explicit owner approval.

## 7. Canonical references

- Catalog/status: `docs/UNIFIED_FEATURE_CATALOG.md`
- Integration decisions: `docs/INTEGRATION_DECISIONS.md`
- Blurnie redesign: `docs/BLURNIE_TECHNICAL_DESIGN.md`
- Stellar selected features: `docs/STELLAR_SELECTED_FEATURES.md`
- Runtime lifecycle: `docs/TWEAK_RUNTIME_LIFECYCLE.md`
- Resource ownership: `docs/RESOURCE_OWNERSHIP.md`
- Architecture: `docs/ARCHITECTURE.md`
- Roadmap: `docs/IMPLEMENTATION_ROADMAP.md`
- Testing: `docs/TESTING_STRATEGY.md`
- Handoff: `PHASE_2_HANDOFF.md`
