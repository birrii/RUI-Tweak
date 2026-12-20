# RUI-Tweak — Blurnie Integration Alternatives (redesign, no whole-dir replacement)

**Status:** research/architecture only. No implementation. No mount operations. No upstream script execution.

## 1. Constraints (from AGENTS + owner decision)

- Preserve complete visual feature set where safe/feasible; redesign mechanism, not necessarily keep upstream implementation.
- Do not replace entire OEM extension directories with static upstream payloads.
- Preserve unrelated OEM files (Config B: 41 product + 18 stock files). Config A overlay masked them.
- Preserve SELinux Enforcing and platform security/thermal protections.
- No device modification in this phase; no scripts provided for execution.

## 2. Observed Blurnie mechanisms (installed v2.1, Config A)

| Mechanism | Observed | A/B effect | Risk |
|---|---|---|---|
| Bind-mount `/my_product/etc/extension` and `/my_stock/etc/extension` | Active (mountinfo) | Masks 53 OEM files; exposes 5/1-file payload | High: OEM feature loss, precedence ambiguity, OTA fragility, no rollback |
| `system.prop` (9 unique keys, 1 duplicate) | Active as module props | 7 observed prop values changed vs B | Medium: persistent boot influence; duplicate/conflicting key |
| `post-fs-data.sh` | Present | mount execution at boot | Medium: no error handling |
| `service.sh` | **Not present in installed v2.1** | globals null in A/B | v2.0 ref had side effects; installed v2.1 avoided them |
| `uninstall.sh` | Present | removes tracked files only | High: no settings/prop/mount restoration |

## 3. Candidate architectures

### A. Minimal Boot Capability Module (managed, no OEM-dir replacement) — RECOMMENDED

**What it is:** a tiny, RUI-managed module/package containing only explicit `system.prop`-style property declarations (or equivalent supported mechanism) for validated blur/animation capability props. No extension directory bind-mount. No service.sh global side effects.

**Covers:** UVF-011..017 (property-based capabilities), partially UVF-005 only if boot prop needed (prefer runtime).  
**Does not cover:** OEM XML feature flags (UVF-022..028) unless separate safe mechanism added.

| Criterion | Assessment |
|---|---|
| Feature coverage | Medium-high for prop-driven visual capabilities; none for XML-only flags |
| RMX3943/Android 16 compatibility | High (same mechanism class as Blurnie props; A/B confirms prop effect) |
| System config touched | Very small (only selected properties) |
| Boot-time requirement | Yes for prop module; runtime for TC settings/props remains |
| Runtime configurability | Low for boot props; app can manage profile + prompt reboot |
| Risk to unrelated OEM features | Low (no OEM file masking) |
| OTA resilience | Medium (module may survive/need revalidation after OTA) |
| Rollback | Good (disable/remove module + reboot; properties revert as seen in B) |
| Complexity | Low-medium |
| Evidence | Strong for A/B prop deltas; weak for which prop caused visual loss |

### B. Per-File OEM XML Delta Merge (overlayfs dir merge, not whole-dir replacement)

**What it is:** build a merged view per target XML file: start from stock OEM file (captured per firmware/build), apply minimal add/replace operations for selected flags only, then expose merged files via the narrowest supported mechanism. Prefer file-level overlay/merge over directory replacement.

**Covers:** UVF-022..028 (XML feature flags) while preserving OEM flags/files.

| Criterion | Assessment |
|---|---|
| Feature coverage | High for XML-flag features |
| RMX3943/Android 16 compatibility | Medium (depends on overlayfs/magic mount behavior under KernelSU/Magisk) |
| System config touched | Low-medium (only selected XML files; no unrelated files masked) |
| Boot-time requirement | Yes |
| Runtime configurability | Low (needs regenerate+reboot) |
| Risk to unrelated OEM features | Low if merge is correct; medium if schema/precedence misunderstood |
| OTA resilience | Low-medium (stock files change; merge must be regenerated) |
| Rollback | Good if originals cached and module removed |
| Complexity | Medium-high |
| Evidence | B shows OEM files rich; A shows Blurnie replaced them. Merge correctness unproven. |

### C. Runtime-Only Visual Engine (no boot module)

**What it is:** only runtime-supported controls (TC-style settings/props/debug props + diagnostics). No boot props, no XML merges.

**Covers:** UVF-001..010 fully; UVF-005 partially (runtime setprop) if accepted.

| Criterion | Assessment |
|---|---|
| Feature coverage | Medium (TC features) but misses boot-capability props/XML flags that may explain B visual loss |
| RMX3943/Android 16 compatibility | High for known TC paths |
| System config touched | Small, reversible runtime |
| Boot-time requirement | No |
| Runtime configurability | High |
| Risk to unrelated OEM features | Low |
| OTA resilience | High (no boot artifact except app state) |
| Rollback | High (restore baseline) |
| Complexity | Low |
| Evidence | Good for TC; insufficient for full Blurnie parity |

### D. Hybrid: Runtime Visual Engine + Minimal Boot Capability Profile + Optional Per-File XML Merge (SELECTED)

**What it is:** combine C (default) + A (for validated boot props) + B (only for validated missing XML flags, per-file). Feature flags/properties exposed as explicit "profiles", not opaque upstream payload.

**Covers:** maximum plausible union.

| Criterion | Assessment |
|---|---|
| Feature coverage | Highest |
| RMX3943/Android 16 compatibility | Medium-high (staged by evidence) |
| System config touched | Controlled/minimal per enabled capability |
| Boot-time requirement | Only for boot-capability/XML layers |
| Runtime configurability | High for runtime layer; boot layers require apply+reboot |
| Risk to unrelated OEM features | Low when per-file merge used; avoid whole-dir mount |
| OTA resilience | Medium (boot layers need revalidation/regeneration) |
| Rollback | Good (per-layer disable + baseline restore + reboot) |
| Complexity | Highest, but separable |
| Evidence | Best fit to A/B: props and XML overlays both changed |

### E. Whole-Dir Bind Mount (Blurnie current) — REJECTED

| Criterion | Assessment |
|---|---|
| Feature coverage | Partial/accidental (adds some flags but masks 53 OEM files) |
| Risk to unrelated OEM features | High |
| Rollback | Weak |
| Evidence | Proven active; proven masking |

Rejected: conflicts with safety, provenance, and OEM-preservation constraints.

## 4. Property vs XML flag distinction

| Type | Examples | When to use | Not interchangeable with |
|---|---|---|---|
| Runtime system property / debug prop | `persist.sys.oplus.anim_level`, `debug.systemui.gaussblur_level` | Runtime toggle/readback; can be owned by app | OEM XML feature declarations |
| Boot capability property | `ro.surface_flinger.supports_background_blur`, `ro.oplus.gaussianlevel` | Boot-time capability hints | Runtime System settings |
| Android Settings | `system_material_blur_enable`, AOD secure keys | Runtime user state; baseline-restorable | Props/XML |
| OEM extension XML flags | `oplus.software.wallpaper_animation`, launcher app_feature | OEM feature-gate/config model | Props/settings |

RUI must treat each as a distinct resource class with its own owner, snapshot, apply time, and rollback.

## 5. Recommended architecture (decision)

**Choose D (Hybrid, staged), with hard rule: never whole-dir OEM replacement.**

Staging:
1. **Layer 0 (safe now):** read-only diagnostics/audit (all resources, A/B aware).
2. **Layer 1 (runtime):** TC-derived runtime controls with baseline/claim ownership (UVF-001..010).
3. **Layer 2 (boot props):** minimal managed property profile for validated Blurnie prop capabilities (UVF-011..014 first; UVF-015..017 research-gated).
4. **Layer 3 (XML delta):** per-file OEM XML merge only for flags missing in stock and validated as needed (UVF-022..028). No directory replacement.

This preserves max unique features while minimizing blind system intervention.
