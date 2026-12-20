# RUI-Tweak — Visual Resource Ownership

**Status:** research/architecture only. No implementation.

## 1. Ownership model

Every mutable visual resource has exactly one RUI owner. A user-facing feature may claim one or more resources. No feature writes outside its owner.

Resource state record (local): `resource_id`, `type`, `path/key`, `scope`, `baseline_state` (`present|absent|null|empty|value`), `baseline_value`, `owner`, `claimants`, `last_applied`, `last_readback`, `build_fingerprint`, `source` (`rui|oem|unknown_external`), `confidence`.

## 2. Resource registry

| Resource ID | Resource | Type | Class | Owner | Claimants/features | Apply time | Restore rule |
|---|---|---|---|---|---|---|---|
| VR-001 | `persist.sys.oplus.anim_level` | property | runtime/persistent | `AnimationTierOwner` | UVF-005 | runtime (reboot may be needed for effect) | restore baseline value; if unknown baseline, do not guess |
| VR-002 | `debug.systemui.gaussblur_level` | debug property | runtime ephemeral-ish | `GaussBlurOwner` | UVF-006, UVF-007 | runtime | refcount claims; restore only when last claim released |
| VR-003 | `debug.systemui.anim_level` | debug property | runtime | `LiveAlertBlurOwner` | UVF-009 | runtime | restore baseline/absent |
| VR-004 | `system_material_blur_enable` | Settings.System | runtime | `LiveCcBlurOwner` | UVF-007 | runtime | transactional with VR-005; restore/delete per baseline |
| VR-005 | `animationBlurrySwitch` | Settings.System | runtime | `LiveCcBlurOwner` | UVF-007 | runtime | transactional with VR-004 |
| VR-006 | `system_material_stroke_enable` | Settings.System | runtime | `ContourGlowOwner` | UVF-008 | runtime | restore/delete per baseline |
| VR-007 | `Setting_AodState` | Settings.Secure | runtime | `AodOwner` | UVF-002/003 | runtime | restore baseline, never zero-fill |
| VR-008 | `Setting_AodState_Local` | Settings.Secure | runtime | `AodOwner` | UVF-002 | runtime | restore baseline |
| VR-009 | `Setting_AodUserEnergySavingSet` | Settings.Secure | runtime | `AodOwner` | UVF-002 | runtime | restore baseline (critical: A/B showed 2) |
| VR-010 | `panoramic_aod_enable` | Settings.Secure | runtime | `AodOwner` | UVF-002 | runtime | restore baseline |
| VR-011 | `oplus_keyguard_panoramic_aod_support` | Settings.Secure | runtime | `AodOwner` | UVF-002 | runtime | restore baseline |
| VR-012 | `oplus_keyguard_panoramic_aod_all_day_support` | Settings.Secure | runtime | `AodOwner`/UVF-004 | runtime | restore baseline |
| VR-013 | `ro.surface_flinger.supports_background_blur` | property | boot capability | `BootBlurCapabilityOwner` | UVF-011 | boot profile | remove managed declaration + reboot; do not claim runtime revert |
| VR-014 | `ro.surface_flinger.media_panel_bg_blur` | property | boot capability | `BootBlurCapabilityOwner` | UVF-012 | boot profile | same |
| VR-015 | `ro.oplus.gaussianlevel` | property | boot capability | `BootBlurCapabilityOwner` | UVF-013 | boot profile | same |
| VR-016 | `ro.oplus.animationlevel` | property | boot capability | `BootBlurCapabilityOwner` | UVF-014 | boot profile | same |
| VR-017 | `ro.launcher.blur.appLaunch` | property | boot capability | `BootBlurCapabilityOwner` | UVF-015 | boot profile | same; research-gated |
| VR-018 | `ro.oplus.display.disable.volume_blur` | property | boot capability | `BootBlurCapabilityOwner` | UVF-016 | boot profile | same; coordinate with VR-024 |
| VR-019 | `disable_window_blurs` | property | boot capability | `BootBlurCapabilityOwner` | UVF-017 | boot profile | research-gated; default not applied |
| VR-020 | `vendor.display.enable_rounded_corner` | property | boot capability | `BootBlurCapabilityOwner` | UVF-018 | boot profile | deferred (no observed effect) |
| VR-021 | `/my_product/etc/extension/com.oplus.oplus-feature.xml` | XML file | boot/config | `OemExtensionMergeOwner` | UVF-019-023 | boot/apply+reboot | restore original OEM file from cached baseline |
| VR-022 | `/my_product/etc/extension/com.oplus.app-features.xml` | XML file | boot/config | `OemExtensionMergeOwner` | UVF-024-028 | boot/apply+reboot | restore original OEM file |
| VR-023 | `/my_stock/etc/extension/com.oplus.oplus-feature.xml` | XML file | boot/config | `OemExtensionMergeOwner` | UVF-020/021 related | boot/apply+reboot | restore original OEM file |
| VR-024 | OEM systemui/launcher feature XMLs (stock) | XML files | boot/config | `OemExtensionMergeOwner` | UVF-016 coordination / OEM preserve | read-only unless explicitly targeted | never mask/replace whole dir |
| VR-025 | Extension directories (`/my_product/.../extension`, `/my_stock/.../extension`) | directories | boot/config | **No write owner** (read-only audit only) | UVF-031 | never | n/a |

## 3. Shared-dependency rules

### 3.1 Gaussblur (VR-002)
- Claims: `cc_glass`, `live_cc`.
- Enable flow: ensure baseline captured once -> add claim -> set `1`.
- Disable flow: remove claim -> if no claims remain restore baseline; if claims remain keep `1`.
- If readback differs unexpectedly: mark drift, do not overwrite silently.

### 3.2 Live CC blur transaction (VR-004, VR-005, optionally VR-002)
- Apply as transaction: snapshot VR-004/005 (and VR-002 only if claiming) -> write -> readback -> commit/rollback.
- Never delete backup until restore/readback confirmed.

### 3.3 AOD bundle (VR-007..VR-012)
- Snapshot all 6 keys before first write.
- Disable = restore snapshot, not fixed zeros.
- Sub-modes require owner state = enabled/supported; no ad hoc partial writes outside owner.

### 3.4 Boot capability profile (VR-013..VR-020)
- Managed as a named profile with per-key enable flags.
- Applied only via explicit user action + reboot acknowledgment.
- No auto-reapply on ROM update without revalidation.

### 3.5 OEM XML merge (VR-021..VR-024)
- Input baseline = stock file from current firmware (Config B style), never Blurnie masked view.
- Output = per-file merged copy with only requested flag deltas.
- Whole-dir replacement forbidden.
- Cache original hash/content metadata locally for rollback.

## 4. External modification handling

- Detect active Blurnie module / bind mounts (read-only) before applying boot/XML changes.
- If external owner detected for same resource: block auto-apply, show conflict, require owner decision.
- If value drifted from RUI journal: require re-snapshot or explicit override.
- RUI never silently reclaims resources.

## 5. Independence / grouping for UI

Can be independent (separate toggles, separate owners):
- UVF-005 Animation tier (VR-001)
- UVF-008 Contour glow (VR-006)
- UVF-009 Live alert blur (VR-003)
- UVF-002/003/004 AOD group (single owner, grouped UI)

Must be grouped:
- UVF-006 + UVF-007 (shared VR-002)
- UVF-011..017 boot capability props (one profile owner; per-key advanced switches)
- UVF-022..028 XML flag deltas (one merge owner; per-flag selection)

## 6. Restore semantics

| State | Restore action |
|---|---|
| baseline had explicit value | write that value back |
| baseline absent/null | delete setting where supported; for props record limitation |
| baseline empty string | write empty only when meaningful; prefer recorded distinction |
| unknown baseline | no automatic restore; user review |

No "disable by writing 0" unless 0 is proven baseline.
