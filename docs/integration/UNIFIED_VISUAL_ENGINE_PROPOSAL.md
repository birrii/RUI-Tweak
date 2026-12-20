# RUI-Tweak - Unified Visual Engine proposal (research only)

**Status:** proposal for owner review. No implementation. No feature finalized.

## 1. Goal

Unify TrueColorOS and Blurnie visual/animation behavior into one safe, evidence-driven Visual Engine for RMX3943 (primary target), without importing upstream scripts, boot mounts, or opaque bundles.

## 2. Proposed architecture

### 2.1 User-facing features (separate from mechanisms)

| User feature | Backing mechanism(s) | Default state in RUI-Tweak |
|---|---|---|
| Device/Visual diagnostics | read-only getprop + settings get + display info | Enabled (read-only) |
| AOD status | read Secure AOD keys | Read-only only |
| Animation tier | `persist.sys.oplus.anim_level` writer | Deferred (needs proof) |
| Control Center blur | owner-managed `debug.systemui.gaussblur_level` + optional System keys | Deferred |
| Contour glow | `system_material_stroke_enable` | Deferred candidate #1 |
| Live alert blur | `debug.systemui.anim_level` | Deferred |
| OEM extension audit | read `/my_product` and `/my_stock` extension files | Read-only diagnostics only |

### 2.2 Centralized resource ownership

A single Visual Engine registry owns every mutable resource:

| Resource | Type | Owner | Allowed writers | Notes |
|---|---|---|---|---|
| `persist.sys.oplus.anim_level` | system property | `AnimationTierOwner` | RUI only, root, runtime | No boot prop file. No Blurnie co-owner. |
| `debug.systemui.gaussblur_level` | debug property | `GaussBlurOwner` | RUI only | Refcount/claims from CC glass + Live CC. Restore only when last claim removed. |
| `debug.systemui.anim_level` | debug property | `LiveAlertBlurOwner` | RUI only | Independent. |
| `system_material_blur_enable` | Settings.System | `LiveCcBlurOwner` | RUI only | Transaction with animationBlurrySwitch. |
| `animationBlurrySwitch` | Settings.System | `LiveCcBlurOwner` | RUI only | Paired with above. |
| `system_material_stroke_enable` | Settings.System | `ContourGlowOwner` | RUI only | Single-key transaction. |
| AOD Secure keys (6) | Settings.Secure | `AodOwner` | RUI only (future) | Baseline snapshot required before first write. |
| OEM extension XML files | files | **No owner / read-only** | none | RUI must not bind-mount/replace/mutate. |

### 2.3 Resource claim model (for shared keys)

For `debug.systemui.gaussblur_level`:
- Claimants: `CC_GLASS`, `LIVE_CC`.
- Enable claimant: snapshot original if no owner baseline exists, then ensure value `1`.
- Disable claimant: remove claim; restore original only when claim set empty.
- If observed external drift before disable: block auto-restore and ask owner decision.

This removes TC's order-dependent backup bug.

## 3. Runtime vs boot-time

| Mechanism | Runtime | Boot-time | Proposal |
|---|---:|---:|---|
| TC-style `setprop` / `settings put` | Yes | No | Prefer runtime, explicit user action. |
| Blurnie `system.prop` injection | No | Yes | Exclude. |
| Blurnie bind-mount extension dirs | No | Yes | Exclude. |
| Blurnie service.sh global settings writes | No (boot service) | Yes | Exclude. |
| SystemUI restart | Yes (manual) | No | Manual only, after explicit confirmation. |

## 4. Compatibility validation flow (before any write)

1. Confirm device identity/build matches known target (or create new baseline).
2. Read current resource value (present / absent / null / denied).
3. Check SELinux mode is Enforcing (report; do not alter).
4. Check no conflicting external module/process is known to own resource.
5. Snapshot baseline to local journal.
6. Apply one change.
7. Read-back value.
8. Request/perform explicit effect verification (and manual SystemUI restart only if selected).
9. On failure: rollback from journal; mark feature failed.

## 5. Preserve original OEM configuration

- Never mount over `/my_product/etc/extension` or `/my_stock/etc/extension`.
- Never copy Blurnie XMLs into OEM paths.
- Never "fix" malformed upstream/OEM files in place.
- Back up original value per resource before first mutation.
- For settings: distinguish absent (`null`) vs empty (`''`) vs value.
- For properties: record observed value; if no safe way to restore true absence, do not claim full reversibility.

## 6. Feature-level restoration and rollback

- Journal schema (local-only): featureId, resource, beforeState(type/value), requestedState, afterReadback, timestamp, buildFingerprint, userScope, result.
- Rollback is per feature/resource, reverse chronological.
- AOD disable must restore previous 6-key snapshot, not fixed zeros.
- CC blur restore uses claim-owner baseline, not per-toggle ad hoc backup.
- If restore fails, keep journal and expose manual recovery state.

## 7. External modifications / existing modules

- Before write: detect known conflicting module dirs (`/data/adb/modules/Blurnie*`, etc.) via read-only checks only when available; otherwise mark UNKNOWN.
- If RMX3943 extension files already equal Blurnie payload (as currently observed), report "content match / provenance unknown" - do not assume active Blurnie module.
- If external value differs from journal expectation, stop and show drift.
- Never auto-reapply on boot.

## 8. Is Blurnie directory replacement necessary?

**No, not necessary for RUI-Tweak (and not recommended).**

Live Config A (2026-12-20, owner-confirmed Blurnie enabled + TrueColorOS active) adds critical evidence:
- Blurnie v2.1 **is actively bind-mounting** both `/my_product/etc/extension` and `/my_stock/etc/extension` (verified via `/proc/self/mountinfo` root = `/adb/modules/Blurnie/...`).
- Visible files are byte/hash-identical to the installed Blurnie v2.1 module. Underlying OEM files are masked (unknown).
- The local reference Blurnie git tree is not the same artifact as installed module (app-features.xml differs: malformed in ref, valid in installed module).
- Installed Blurnie v2.1 has no `service.sh`; only mount + system.prop side effects are evidenced.

Conclusion: extension-dir replacement is *mechanically effective* for Blurnie, but still **unnecessary and unsafe for RUI-Tweak**. It masks whole OEM dirs, has no checks/rollback, creates provenance loss, and conflicts with RUI-Tweak's safety model. RUI-Tweak should prefer read-only audit + narrowly scoped runtime writes with baseline/rollback; if OEM feature flags are ever needed, use a minimal, explicit, reversible strategy only after proving stock baseline and consumer behavior (not whole-dir blind bind mount).

## 9. Less invasive alternatives (conceptual only)

- Read-only OEM extension audit (current state only).
- Single-key runtime toggle with journaled rollback (Contour glow candidate).
- Manual "apply now" action; no boot hooks.
- User-visible diff/preview before change.
- Export sanitized diagnostic report (no raw dumps).

## 10. Recommendation

Phase 2 (if approved later) should start with diagnostics + safety core only. No visual write feature enabled by default. First write candidate, if owner approves evidence test: **one-key Contour glow** on RMX3943 with full baseline/readback/rollback proof. Keep animation tier and gaussblur shared-key features deferred until ownership model is implemented and device effect proven.


## 11. Update after Config A/B + owner decision (2026-12-20)

Owner decision: preserve complete visual feature set of TrueColorOS ∪ Blurnie (semantic dedup), but redesign Blurnie's implementation.

A/B evidence changed the design constraint:
- Blurnie v2.1 is active in A and masks OEM extension dirs (41/18 stock files hidden behind 5/1 overlay files). Confirmed by mountinfo+hashes.
- A/B property deltas: `ro.surface_flinger.supports_background_blur`, `ro.surface_flinger.media_panel_bg_blur`, `ro.oplus.gaussianlevel`, `ro.oplus.animationlevel`, `ro.launcher.blur.appLaunch`, `ro.oplus.display.disable.volume_blur`, `disable_window_blurs` changed; `persist.sys.oplus.anim_level` stayed `1`.
- A/B XML deltas: stock OEM already has `support_blockable_animation`, `support_fluid_entry`, `fluid_replace_ntf`; Blurnie added/overlaid `wallpaper_animation`, `zoom_wallpaper`, launcher premium/vibration/spring/disable-new-layout/gc-when-user-present/auto-add-search flags while hiding many OEM files.
- A/B settings: AOD secure keys changed during observation window (not agent-caused, unattributed). System blur/stroke stayed `1`.

Revised recommendation: **Hybrid staged architecture (D)** — see `RECOMMENDED_VISUAL_ARCHITECTURE.md`.
- Layer 0 diagnostics/audit
- Layer 1 runtime visual engine (TC redesigned)
- Layer 2 minimal managed boot capability profile (selected Blurnie props, no service.sh, no mounts)
- Layer 3 per-file OEM XML delta merge (selected missing flags only)

Blurnie whole-dir bind mount remains excluded as mechanism, even though its feature payload informs what to preserve.
