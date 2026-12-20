# RUI-Tweak - Implementation Roadmap (Canonical)

**Approval gate:** no Phase 2 implementation until explicit owner approval.

## Phase 2 — Application Foundation
- Android app skeleton (Kotlin/Compose/Miuix), navigation, theme.
- Explicit root permission handling (KernelSU `su` only; state model).
- Read-only device diagnostics (build/display/modes/SELinux/root/module/mount/props/settings/resources).
- Local JSON config/state store (schema-versioned; portable prefs separate from device-bound baselines/journals; no cloud backup for device-bound journals).
- Exit: root-free usable diagnostics; no write path enabled.

### Phase 2A — Bootstrap (owner-approved)
- Gradle/JDK/Kotlin/AGP/Miuix/libsu toolchain + wrapper.
- Miuix app shell and theme.
- JSON config foundation + tests.
- No root invocation, no tweak actions.

## Phase 3 — Unified Tweak Infrastructure
- Unified Feature Registry (from `docs/UNIFIED_FEATURE_CATALOG.md`).
- Resource Ownership Manager + journal/baseline.
- Dependency Resolver + Conflict Detection Manager.
- Typed allowlisted executor (no shell from UI).
- Preview/readback/rollback/recovery lifecycle.
- Exit: fake-executor tests pass; no real write feature enabled by default.

## Phase 4 — Visual Engine
### 4A Runtime (TC-derived)
- RUI-VIS-001..010 with redesign constraints.
- AOD baseline restore (no zero-fill), gaussblur claim/refcount, transaction for Live CC.

### 4B Blurnie boot capability profile (validated only)
- RUI-VIS-011..018 candidates one-by-one behind gates.
- Minimal managed profile; reboot+verify+rollback.

### 4C OEM extension manager (validated only)
- RUI-VIS-022..029 per-file delta merge from stock baseline.
- RUI-VIS-019..021 no-op verify only.
- RUI-VIS-030 audit mandatory.

## Phase 5 — Stellar-derived Selected Features (10 only)
- Display: RUI-DSP-001..005.
- Performance: RUI-PRF-001..004.
- Power: RUI-PWR-001.
- Each requires mechanism proof, baseline/rollback, and safety validation before enablement.

## Phase 6 — Integration Testing
- Feature-level, combined, reboot, OTA drift, rollback, external conflict (Blurnie active), power/thermal/stability/notification tests.
- See `docs/TESTING_STRATEGY.md`.

## First implementation milestone (after approval)
Phase 2 + Phase 3 skeleton + RUI-VIS-001 read-only diagnostics only. No writes.
