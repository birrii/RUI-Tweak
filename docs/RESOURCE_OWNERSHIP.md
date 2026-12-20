# RUI-Tweak — Resource Ownership (Canonical)

Canonical runtime/ownership spec. Supplements `docs/integration/VISUAL_RESOURCE_OWNERSHIP.md` (evidence detail).

## 1. Owners

| Owner | Resources | Scope |
|---|---|---|
| `AodOwner` | VR-007..VR-012 AOD secure keys | runtime |
| `AnimationTierOwner` | VR-001 `persist.sys.oplus.anim_level` | runtime |
| `GaussBlurOwner` | VR-002 `debug.systemui.gaussblur_level` | runtime shared |
| `LiveCcBlurOwner` | VR-004 `system_material_blur_enable`, VR-005 `animationBlurrySwitch` (+ VR-002 claim) | runtime |
| `ContourGlowOwner` | VR-006 `system_material_stroke_enable` | runtime |
| `LiveAlertBlurOwner` | VR-003 `debug.systemui.anim_level` | runtime |
| `BootCapabilityOwner` | VR-013..VR-020 boot props | boot profile |
| `OemExtensionMergeOwner` | VR-021..VR-024 selected extension files | boot/config merge |
| `OemExtensionAuditOwner` | VR-025 extension dirs/files inventory | read-only |
| `DisplayPolicyOwner` | VR-D01..D05 display policy resources (TBD) | runtime |
| `CpuPolicyOwner` | VR-P01 CPU governor nodes (TBD) | runtime/boot TBD |
| `GpuPolicyOwner` | VR-P02 GPU governor nodes (TBD) | runtime/boot TBD |
| `IoPolicyOwner` | VR-P03 IO scheduler nodes (TBD) | runtime/boot TBD |
| `SurfaceFlingerOwner` | VR-P04 SF latency knob (TBD) | runtime/boot TBD |
| `GmsPolicyOwner` | VR-W01 GMS background state (TBD) | runtime |

## 2. Hard rules
- One owner per mutable resource.
- Baseline snapshot before first mutation: record `absent|null|empty|value`.
- No zero-fill restore for AOD (VR-007..VR-012).
- No blind overwrite on drift.
- Boot resources: no fake "runtime restored" state; reboot required.

## 3. Shared resource handling

### VR-002 `debug.systemui.gaussblur_level` (shared)
- Claimants: `RUI-VIS-006`, `RUI-VIS-007`.
- Enable: capture baseline once; add claim; set `1`.
- Disable: remove claim; if claims remain keep `1`; if last claim restore baseline.
- Conflict: external drift or unexpected value => block auto-restore, ask user.

### VR-001 `persist.sys.oplus.anim_level`
- Single owner only. TC and Blurnie both mapped to RUI-VIS-005.
- Reject Blurnie duplicate 1/2 boot declarations.
- Do not alias with VR-016 (`ro.oplus.animationlevel`).

### AOD VR-007..VR-012
- Snapshot all 6 before first write.
- Disable = restore snapshot.
- Sub-modes write only through owner.

## 4. OEM extension ownership
- VR-025 directories: never whole-dir owner/write. Audit only.
- VR-021..VR-024: per-file merge owner; baseline must come from stock (no-overlay) build.
- If active Blurnie bind mount detected: block Layer 3 apply until conflict resolved by owner decision.
- Shared OEM config resources (same file/flag set touched by multiple features) require dependency-aware rollback: rollback must consider all active feature deltas for that file and restore the stock baseline only when no dependent delta remains active.

## 5. Restore matrix

| Baseline | Restore |
|---|---|
| value | write value back |
| absent/null | delete key where supported; else mark unsupported restore |
| empty string | restore empty string (distinct from absent) |
| unknown | no auto restore; manual review |

## 6. Journaling
Store: feature id, owner, resource id, before/after/readback, build fingerprint, user/scope, tx id, result, timestamp. Local-only, no cloud backup.
