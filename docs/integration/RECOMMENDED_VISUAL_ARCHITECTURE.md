# RUI-Tweak — Recommended Visual Architecture

**Status:** proposal for owner approval. Research/architecture only. No implementation.

## 1. Recommendation

Adopt **Hybrid staged architecture (D)**:

1. **Layer 0 — Diagnostics/Audit (read-only)**
2. **Layer 1 — Runtime Visual Engine (TC-derived, redesigned)**
3. **Layer 2 — Managed Boot Capability Profile (Blurnie prop capabilities, minimal)**
4. **Layer 3 — Per-File OEM XML Delta Merge (only missing flags, no whole-dir replacement)**

This is the only option that can plausibly preserve the full unique TC∪Blurnie feature set **without** masking OEM extension files.

## 2. Why this is preferred

A/B evidence showed Blurnie's visible effect came from two different classes of changes at once:
- **Boot properties** (7 changed/reverted) — suitable for Layer 2.
- **OEM extension overlay** (53 OEM files masked, 6-file payload exposed; 3 same-name XMLs replaced, 3 Blurnie-only launcher XMLs added) — must be redesigned as Layer 3 per-file merge, not whole-dir mount.

Runtime-only (C) preserves TC but cannot explain/replace boot-time prop/XML effects. Whole-dir mount (E) is effective but unsafe. Hybrid (D) covers both with controlled scope.

## 3. Architecture

### Layer 0 — Diagnostics/Audit
- Read-only: properties, settings, extension file inventories, hashes, mountinfo, module state.
- Show active owner/conflict: Blurnie module present/enabled, bind-mount active, RUI journal drift.
- No writes.

### Layer 1 — Runtime Visual Engine
- Owners: AnimationTierOwner, GaussBlurOwner, LiveCcBlurOwner, ContourGlowOwner, LiveAlertBlurOwner, AodOwner.
- Baseline snapshot before first write; restore baseline (not zeros).
- Claim/refcount for shared gaussblur prop.
- Explicit actions only; manual SystemUI restart; no auto-apply/reboot.

### Layer 2 — Managed Boot Capability Profile
- Minimal RUI-managed module/profile containing only selected property keys.
- Candidate keys (priority): `ro.surface_flinger.supports_background_blur`, `ro.surface_flinger.media_panel_bg_blur`, `ro.oplus.gaussianlevel`, `ro.oplus.animationlevel`.
- Research-gated: `ro.launcher.blur.appLaunch`, `ro.oplus.display.disable.volume_blur`, `disable_window_blurs`.
- Exclude by default: `vendor.display.enable_rounded_corner` (not observed effective), duplicate `persist.sys.oplus.anim_level`.
- No service.sh side effects. No extension mounts.

### Layer 3 — Per-File OEM XML Delta Merge
- Source baseline: stock OEM XML from current firmware (Config B view), cached with hash/build fingerprint.
- Merge only selected missing flags into specific files.
- Never mount/replace whole directory.
- Candidate deltas:
  - `my_product/com.oplus.oplus-feature.xml`: consider adding only `wallpaper_animation`, `zoom_wallpaper` if validated (blockable/fluid already present in stock).
  - `my_product/com.oplus.app-features.xml`: consider adding launcher visual flags (`DEVICE_LEVEL_HIGH`, `NEW_RECENTS_VIBRATION`, `support_spring_animation_app_start`) only after validation; keep risky `DISABLE_USE_NEW_LAYOUT` and `gc_when_user_present` research-gated.
  - Do not copy Blurnie duplicates/malformed XML.

## 4. Feature mapping

| Feature set | Layer | Retention |
|---|---|---|
| TC AOD/blur/animation/SystemUI restart/diagnostics | 0/1 | Retain with redesign |
| Blurnie prop capabilities (blur/animation levels) | 2 | Retain with redesign |
| Blurnie missing XML flags (wallpaper zoom/animation, selected launcher flags) | 3 | Retain with redesign |
| Blurnie flags already in OEM stock (blockable/fluid/fluid_replace_ntf) | none | Already provided by OEM |
| Blurnie whole-dir bind mount, service.sh side effects, duplicate/conflicting values | none | Exclude/replace |

## 5. Validation / rollout gate (before any implementation)

1. Capture stock baseline (Config B) per build: all extension files hashes/content inventory, props, settings.
2. Confirm Blurnie inactive and no overlay active.
3. For each candidate resource: one-change test, readback, visual verification, reboot verification where relevant, rollback verification.
4. Prioritize tests for the 7 prop deltas and 5 XML flag deltas (wallpaper/zoom/launcher flags).
5. Only enable features with observed benefit and clean rollback.

## 6. OTA / firmware safety

- Boot profile and XML merges are firmware-specific; invalidate on build fingerprint change.
- Re-capture OEM baseline after OTA.
- Disable managed layers until revalidated.

## 7. What this does NOT do

- No whole-dir OEM extension replacement.
- No blind copy of Blurnie payload.
- No auto security/SELinux/thermal changes.
- No Stellar features.
- No Phase 2 implementation in this turn.
