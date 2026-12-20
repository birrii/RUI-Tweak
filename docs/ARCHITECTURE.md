# RUI-Tweak - Architecture (Canonical)

**Status:** canonical design. No implementation approved beyond the explicitly approved Phase 2A bootstrap.

## 1. Product shape
One native Kotlin / Jetpack Compose app (single Gradle app module) using **Miuix** as the primary UI component system. Root-free diagnostics work without root. Any write requires explicit user action + authorized KernelSU `su` + compatibility gate + baseline snapshot + readback/verification.

## 2. Bootstrap identity / toolchain (Phase 2A)
- App name: `RUI-Tweak` (`dev.birrii.rui`)
- Version: `0.1.0-alpha01` (`versionCode 1`)
- Gradle wrapper: `9.7.0` (exact)
- JDK: `21` (build environment)
- Kotlin: `2.4.21`
- Android Gradle Plugin: `9.3.1`
- SDK levels: `minSdk 36`, `targetSdk 36`, `compileSdk 37` (local SDK has only `android-37.0` installed; Miuix 0.9.4 AAR metadata requires compileSdk >= 37; target/min remain 36)
- UI: Miuix (`top.yukonga.miuix.kmp:miuix-ui-android:0.9.4`)
- Root library: `com.github.topjohnwu.libsu:core:6.0.0` (dependency only in bootstrap; no runtime `su` invocation)
- Config: kotlinx.serialization JSON, app-private storage, atomic writes, schema-versioned

## 3. Logical components

| Component | Responsibility |
|---|---|
| Device Information Provider | Read-only device/build/display/mode/SELinux/root availability facts. Public APIs first. |
| Root Permission Manager | Detect/request/track KernelSU `su` state (`NotRequested/Unavailable/Denied/Granted/Timeout`). No escalation. |
| Read-only Diagnostics Manager | Collect sanitized diagnostics and evidence; no writes. |
| Unified Feature Registry | Canonical feature definitions (IDs, resources, deps/conflicts, gates, lifecycle, rollback). |
| Resource Ownership Manager | One owner per resource; baseline/claim/refcount/journal. |
| Dependency Resolver | Computes ordered apply/rollback plans. |
| Conflict Detection Manager | Blocks conflicting values/owners/external drift/module overlays. |
| Runtime Visual Engine | Layer 1 runtime settings/props/actions (TC-derived + proven runtime). |
| Boot Capability Manager | Layer 2 minimal managed boot capability profile (validated props only). |
| OEM Extension Manager | Layer 3 per-file OEM XML delta merge from stock baseline; no whole-dir replacement. |
| Display Engine | Display mode/policy features (RUI-DSP-001..005) with supported mechanisms only. |
| Performance Engine | RUI-PRF-001..004 only via proven safe node/mechanism; no daemon. |
| Power Management Engine | RUI-PWR-001 constrained GMS background management with notification safeguards. |
| Configuration Store | User intent, staged config, observed state, schema/build fingerprint. JSON portable prefs separate from device-bound baselines/journals. |
| Backup and Rollback Manager | Baseline snapshots, journals, reverse rollback, recovery. |
| Compatibility and OTA Validation Manager | Build/fingerprint gates, OTA invalidation, feature eligibility. |

## 4. Layered integration model

### Layer 0 - Diagnostics/Audit (read-only)
Properties/settings/files/mountinfo/module state/build fingerprint. No mutations.

### Layer 1 - Runtime Visual Engine
Resources: Android Settings, runtime/debug props, manual SystemUI restart action.
Features: RUI-VIS-001..010 and any future runtime-proven feature.
Rules: baseline before first write; readback; effect verification; explicit confirm; no auto reboot.

### Layer 2 - Managed Boot Capability Profile
Resources: explicit boot properties (minimal set).
Features: RUI-VIS-011..018 candidates (validated individually).
Rules: no upstream `system.prop` copy; no duplicate `persist.sys.oplus.anim_level`; no service.sh; reboot required; OTA invalidates.

### Layer 3 - OEM Extension Manager
Resources: selected OEM XML files (per-file deltas from stock baseline).
Features: RUI-VIS-022..029 candidates; RUI-VIS-019..021 are no-op/verify.
Rules: no whole-dir replacement; preserve unrelated OEM files; validate XML/schema/duplicates; detect drift/active Blurnie mount; rollback to stock baseline. Shared OEM config resources require dependency-aware rollback.

## 5. Execution boundaries
- UI -> ViewModel -> UseCase -> Engine -> ResourceOwnership/Conflict/Dependency -> Typed Executor.
- Only Unified Shell/Executor touches privileged commands. No shell from UI.
- All mutations allowlisted/typed; no raw command strings from UI; no upstream scripts.

## 6. State model
`UNAVAILABLE/AVAILABLE/REQUESTED/STAGED/APPLYING/VERIFYING/ACTIVE_VERIFIED/PENDING_ACTIVATION/DRIFTED/NEEDS_RECOVERY/BLOCKED`.
UI shows requested/staged/observed/effective-verified separately.

## 7. Security and safety
- Preserve SELinux Enforcing and platform security/thermal protections.
- No spoofing, no game restriction bypass, no thermal/security bypass.
- No background privileged daemon/service unless a verified feature requires it.
- Raw diagnostics local-only (`diagnostics/`); `references/` local-only.

## 8. Canonical references
Scope/catalog/decisions/lifecycle/ownership/testing/roadmap in `docs/` files listed by AGENTS.md.
