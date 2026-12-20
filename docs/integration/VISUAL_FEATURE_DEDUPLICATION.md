# RUI-Tweak — Visual Feature Deduplication (TrueColorOS ∪ Blurnie)

**Status:** research/architecture only. No implementation. Stellar excluded.
**Inputs:** `UNIFIED_VISUAL_FEATURE_CATALOG.md`, TC source (`16dc1f3`), Blurnie v2.0 ref (`9fc35d2`) + installed v2.1 module (Config A), RMX3943 stock OEM files (Config B), live Config A/B.

## 1. Deduplication rule

Deduplicate at three levels:
1. **User-facing functionality** — what the owner perceives/enables.
2. **Underlying system resource** — property key, Settings key, XML file/flag, process action.
3. **Implementation mechanism** — runtime `setprop/settings put`, boot `system.prop`, bind-mount, file merge, UI flow.

Do not create separate RUI-Tweak controls for the same user-facing function merely because TC and Blurnie use different mechanisms.

## 2. Matrix

| Dedup ID | User-facing function | Source A | Source B | Resource(s) | Mechanism(s) | Classification | Decision |
|---|---|---|---|---|---|---|---|
| D-001 | Animation/blur tier ("smooth/fast animations" feel) | TC `persist.sys.oplus.anim_level` 1/2/3 (runtime root) | Blurnie `persist.sys.oplus.anim_level` 1 then 2 (boot system.prop, self-conflicting) | Same key: `persist.sys.oplus.anim_level` | Runtime setprop vs boot property | **Exact duplicate (resource) + conflicting implementation** | MERGE into one control (UVF-005). Keep runtime owner only; no boot prop duplicate. |
| D-002 | Animation level via `ro.oplus.animationlevel` | Blurnie `ro.oplus.animationlevel=3` | TC anim tier / `persist.sys.oplus.anim_level` | Different keys | Boot prop only | **Semantic overlap / unknown equivalence** | Keep as separate research candidate (UVF-014). Do not merge into UVF-005 until proven same consumer/meaning. |
| D-003 | Blur "level/intensity" capability | Blurnie `ro.oplus.gaussianlevel=3` | TC gaussblur debug prop (`debug.systemui.gaussblur_level`) | Different keys/namespaces | Boot prop vs runtime debug prop | **Semantic overlap, different layer** | Do not merge. UVF-013 (capability hint) vs UVF-006/007 (runtime SystemUI toggles). |
| D-004 | Control Center blur enablement | TC "Control Center glass blur" (gaussblur prop) | TC "Live blur in Control Center" (system material blur settings + conditional gaussblur prop) | Shared: `debug.systemui.gaussblur_level`; Live CC also uses System keys | Two TC UI toggles touching shared prop | **Complementary mechanisms with shared dependency/conflict** | MERGE UX into one "Control Center blur" group with sub-modes/claims (UVF-006/007 under one owner). No separate blind toggles. |
| D-005 | Blur capability (SurfaceFlinger/background/media panel) | Blurnie `ro.surface_flinger.supports_background_blur=1`, `ro.surface_flinger.media_panel_bg_blur=1` | TC runtime blur toggles (SystemUI/settings/debug) | Different resources | Boot capability props vs runtime toggles | **Complementary layers (possible prerequisite vs switch)** | Keep separate. Treat SF props as boot-capability candidates (UVF-011/012), not as duplicate of TC toggles. |
| D-006 | "Disable blur" vs "enable blur" | Blurnie `disable_window_blurs=1` | Blurnie blur-intent props + TC blur enables | Different key, ambiguous semantics | Boot prop | **Potential conflict / unknown** | Do not merge with blur-enable features. Research gate (UVF-017). |
| D-007 | Volume blur behavior | Blurnie `ro.oplus.display.disable.volume_blur=0` | OEM stock `feature_com.android.systemui.xml` has `com.android.systemui.disable_volume_blur` (Config B) | Different mechanism types (prop vs OEM app-feature file) | Boot prop vs OEM extension feature | **Semantic overlap / different mechanism** | Do not merge blindly. Coordinate only after proving which mechanism RMX3943/SystemUI reads (UVF-016). |
| D-008 | Fluid entry / fluid animation capability | Blurnie oplus-feature `support_fluid_entry`, `fluid_replace_ntf` | OEM stock product oplus-feature already contains both (Config B) | Same flag names in OEM file | Whole-dir overlay duplicate vs OEM native | **Exact/semantic duplicate of OEM-provided capability** | MERGE as "already provided by OEM" (UVF-019/020/021). RUI must not re-add. |
| D-009 | Blockable animation capability | Blurnie `support_blockable_animation` | OEM stock product oplus-feature already contains it (Config B) | Same flag | Overlay duplicate vs OEM native | **Exact duplicate of OEM-provided capability** | No-op merge (UVF-019). |
| D-010 | Wallpaper animation / zoom wallpaper | Blurnie adds `wallpaper_animation`, `zoom_wallpaper` | OEM stock product oplus-feature does not contain them (Config B) | OEM oplus-feature file (product) | Whole-dir overlay vs absent-in-stock | **Unique Blurnie-added capability candidate** | RETAIN WITH REDESIGN (UVF-022/023) via per-file delta merge. |
| D-011 | Launcher premium/high-end feel | Blurnie `DEVICE_LEVEL_HIGH` (two files) + `gc_when_user_present` + `spring_animation_app_start` + `DISABLE_USE_NEW_LAYOUT` + `NEW_RECENTS_VIBRATION` | OEM stock product app-features does not contain these (Config B); OEM has other launcher feature files | OEM app-feature files | Whole-dir overlay/static payload | **Unique Blurnie bundle, mixed visual/non-visual impact** | Split into individual candidates (UVF-024..028). Keep visual ones redesign; research-gate risky ones. |
| D-012 | Auto-add search widget | Blurnie `widget.auto_add_search` | No TC equivalent; not in OEM B | OEM launcher feature file | Static overlay file | **Unique but non-visual/unrelated side effect** | DEFER (UVF-029), not in core visual set. |
| D-013 | Global settings side effects | Blurnie ref `service.sh` (locale opt-in off, BT LE audio contact sharing on) | No TC equivalent; installed v2.1 has no service.sh; A/B both null | Global settings | Boot script | **Unique but unrelated and absent in installed module** | EXCLUDE (UVF-030). |
| D-014 | AOD control | TC AOD settings bundle | Blurnie no AOD control | Secure settings | Runtime settings put | **Unique to TC** | RETAIN WITH REDESIGN (UVF-002..004). |
| D-015 | SystemUI restart | TC explicit action | Blurnie none | process kill/crash | Runtime command | **Unique to TC** | RETAIN WITH REDESIGN (UVF-010). |
| D-016 | OEM extension directory content | Blurnie replaces whole dirs (5/1 files) | OEM stock contains 41/18 files | Entire extension dirs | Bind mount | **Destructive overlap (superset masked)** | EXCLUDE mechanism; preserve OEM superset (UVF-031). |
| D-017 | Diagnostics/status | TC device info + AOD status | Blurnie none (except static module) | read-only props/settings | Runtime reads | **Unique to TC / RUI** | RETAIN. |

## 3. Duplicates not to expose as separate RUI controls

- Do **not** expose "Blurnie animation level" and "TrueColorOS animation level" as two controls. One control: `Animation tier` (UVF-005).
- Do **not** expose "Blurnie fluid/blockable animation flags" as toggles where OEM already provides them (UVF-019..021).
- Do **not** expose duplicate XML declarations (Blurnie premium + aggregate app-features duplicates).
- Do **not** expose "bind-mount extension dirs" as a feature; it is an implementation mechanism.

## 4. Complementary mechanisms to keep (with one owner)

- TC runtime blur/settings toggles + possible boot-time capability props (SF/Oplus levels): complementary layers, different owners, separately validated.
- Live CC blur and CC glass blur: same user domain, shared prop dependency, must be one managed group.
- AOD master and sub-modes: one resource owner.

## 5. Conflicting requirements

- Blurnie boot `persist.sys.oplus.anim_level=1` then `2` (self-conflict).
- TC runtime anim level vs Blurnie boot anim level (writer conflict).
- TC AOD disable zeros vs baseline-preservation requirement.
- TC gaussblur backup ordering conflict between glass/live CC.
- Blurnie `disable_window_blurs=1` name/intent conflicts with blur goal (unknown).
- Whole-dir overlay conflicts with OEM-file preservation.

## 6. Evidence gaps affecting dedup decisions

- Which Blurnie prop/flag actually caused owner-observed "noticeable visual loss" in B is **unknown** (multiple changed at once).
- No proof that `ro.oplus.animationlevel` and `persist.sys.oplus.anim_level` are equivalent.
- No proof that `ro.oplus.gaussianlevel` maps to TC's SystemUI gaussblur debug prop behavior.
- No proof OEM/system reads `disable_window_blurs` prop on RMX3943.
- No proof wallpaper animation/zoom flags are consumed on RMX3943.
