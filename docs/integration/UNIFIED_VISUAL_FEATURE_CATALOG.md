# RUI-Tweak — Unified Visual Feature Catalog (TrueColorOS ∪ Blurnie)

**Status:** research/architecture only. No implementation. Stellar-Tweaks excluded by owner instruction.
**Evidence:** TrueColorOS source (`16dc1f3`), Blurnie v2.0 repo (`9fc35d2`) + installed v2.1 module (Config A), OEM stock files (Config B), live Config A/B read-only diagnostics on RMX3943.

## Legend
- **Retention (proposed):** RETAIN / MERGE / RETAIN WITH REDESIGN / ALREADY PROVIDED BY OEM / RESEARCH REQUIRED / DEFER / EXCLUDE WITH JUSTIFICATION.
- **Evidence:** `code`=source, `module`=installed v2.1 observed, `A/B`=live diff, `oem`=stock file observed, `claim`=name/comment only.

## A. User-facing features (union)

| Unified ID | Feature (user-facing) | Source(s) | Existing upstream mechanism | Observed/OEM overlap | Dependencies/capabilities | Proposed integration approach | Compatibility evidence (RMX3943) | Evidence gaps | Retention |
|---|---|---|---|---|---|---|---|---|---|
| UVF-001 | AOD status / diagnostics | TC | Read 6 Secure AOD keys via shell; local cache | Independent | Shell read access; Secure settings readable | Read-only diagnostics card; no writes | A/B shows readable keys; mixed values observed | Key semantics/ownership not proven | RETAIN |
| UVF-002 | AOD enable/disable (master) | TC | Writes 6 Secure keys; disable writes zeros | Independent (TC only) | `settings` access (root/ADB/Shizuku in TC); OEM AOD consumer | Runtime write via allowlisted executor; baseline snapshot per key; restore baseline (not zeros) | Keys exist/readable on RMX3943; A changed 0→2 during A/B window (unattributed) | Actual visual effect, safe value set, OEM expectations | RETAIN WITH REDESIGN |
| UVF-003 | AOD mode (full/partial) | TC | Writes `Setting_AodState` 1/2; may re-set panoramic key | Depends on UVF-002 | Same as AOD | Sub-control under AOD owner; only when AOD supported | Key readable | Effect not verified | RETAIN WITH REDESIGN |
| UVF-004 | AOD all-day panoramic | TC | Writes `oplus_keyguard_panoramic_aod_all_day_support` 1/0 | Depends on UVF-002 | Same | Sub-control with power warning; baseline restore | Key readable | Battery/policy impact unknown | RETAIN WITH REDESIGN |
| UVF-005 | Animation/blur tier (Flagship/Midrange/Low) | TC + Blurnie | TC: runtime `setprop persist.sys.oplus.anim_level` 1/2/3 (root). Blurnie: boot `system.prop` declares 1 then 2 (conflict) | **Exact resource overlap** | Root for setprop; OEM consumer for property; reboot may be needed for full effect | Single runtime owner for `persist.sys.oplus.anim_level`; no boot prop; explicit value selector + reboot advisory; capture prior value | A/B: value stayed `1` while Blurnie props otherwise reverted; OEM/TC/Blurnie all touch same key | Which value gives intended RMX3943 effect; whether `2`/`3` beneficial | MERGE |
| UVF-006 | Control Center glass blur | TC | `debug.systemui.gaussblur_level=1` + backup/restore; restart SystemUI | Shares prop with UVF-007 | Shell/root/ADB; SystemUI debug prop consumer; restart | Shared gaussblur owner (claim/refcount) + manual SystemUI restart action | Prop exists (empty in A/B); TC code path proven | Visual effect on RMX3943 not verified live | RETAIN WITH REDESIGN |
| UVF-007 | Live Control Center blur | TC | Sets System `system_material_blur_enable=1`, `animationBlurrySwitch=1`; conditionally sets gaussblur prop; restart | Depends on shared gaussblur prop | System settings write + optional debug prop; SystemUI restart | Transactional apply: snapshot 2 settings + gaussblur claim; verify readback; manual restart | Both System settings observed `1` in A/B | Which component produced `1` values; real visual delta unknown | RETAIN WITH REDESIGN |
| UVF-008 | Contour glow | TC | Sets System `system_material_stroke_enable=1`; restore/delete | Independent | System settings write; restart may be needed | Single-key runtime toggle with baseline restore | Observed `1` in A/B | Visual effect/consumer not verified | RETAIN WITH REDESIGN |
| UVF-009 | Live alert blur | TC | `debug.systemui.anim_level=1`; restore | Independent | Debug prop + restart | Runtime debug-prop toggle with baseline restore | Empty in A/B | Effect not verified | RETAIN WITH REDESIGN |
| UVF-010 | SystemUI restart (recovery/apply action) | TC | `pkill`/`am crash`/`cmd activity crash` + pid poll | Used by UVF-006..009 | Shell access | Manual, explicit, confirm-before-run; no auto restart | Code path exists | Disruption acceptable? | RETAIN WITH REDESIGN |
| UVF-011 | Background blur capability (SurfaceFlinger) | Blurnie | `ro.surface_flinger.supports_background_blur=1` (boot prop) | No direct TC equivalent | Boot/module property injection; SF/OEM support | Move to managed property profile (boot-capability layer) applied by minimal module/config, not whole-dir bind mount; or expose as read-only if OEM already enables | A=`1`, B=empty => correlated with Blurnie | Actual consumer/effect on RMX3943 unknown; may be needed for blur stack | RETAIN WITH REDESIGN |
| UVF-012 | Media panel background blur capability | Blurnie | `ro.surface_flinger.media_panel_bg_blur=1` | No TC equivalent | Same | Same as UVF-011 | A=`1`, B=empty | Effect unknown | RETAIN WITH REDESIGN |
| UVF-013 | OEM gaussian blur level hint | Blurnie | `ro.oplus.gaussianlevel=3` (boot prop) | Semantic overlap with UVF-005/006 | OEM property consumer | Managed boot-capability property; value set validated (`3` vs stock `1`) | A=`3`, B=`1` | Meaning of levels unknown | RETAIN WITH REDESIGN |
| UVF-014 | OEM animation level hint (ro.oplus.animationlevel) | Blurnie | `ro.oplus.animationlevel=3` (boot prop) | Semantic overlap with UVF-005 | OEM property consumer | Managed boot-capability property; keep separate from `persist.sys.oplus.anim_level` until proven equivalent | A=`3`, B=empty | Semantics unknown | RETAIN WITH REDESIGN |
| UVF-015 | Launcher blur/app-launch behavior | Blurnie | `ro.launcher.blur.appLaunch=0` | No TC equivalent | OEM launcher consumer | Managed boot-capability property; expose as advanced toggle with explicit unknown-effect warning | A=`0`, B=empty | Meaning unclear (enable or disable?) | RESEARCH REQUIRED |
| UVF-016 | Volume blur disable flag | Blurnie | `ro.oplus.display.disable.volume_blur=0` | Related to OEM systemui `disable_volume_blur` feature | OEM consumer | Managed boot-capability property; coordinate with OEM systemui feature file | A=`0`, B=`1` | Desired state unknown | RESEARCH REQUIRED |
| UVF-017 | Window blur disable flag | Blurnie | `disable_window_blurs=1` (boot prop) | Counter-name vs blur goal | Unknown consumer | **Do not carry forward by default**; keep only behind explicit research gate with A/B visual test | A=`1`, B=empty | Name suggests disabling blur; may be harmful or required by ROM quirk | RESEARCH REQUIRED |
| UVF-018 | Rounded corner vendor flag | Blurnie | `vendor.display.enable_rounded_corner=1` | No TC equivalent | Vendor display stack | Omit until proven; was not observed active in A despite declaration | A empty, B empty | No observed effect | DEFER |
| UVF-019 | Blockable animation capability | Blurnie + OEM | oplus-feature `oplus.software.support_blockable_animation` | **Already present in OEM product oplus-feature (B line 17)** | OEM feature loader | No-op merge: keep OEM declaration; do not duplicate | OEM has it | None | ALREADY PROVIDED BY OEM |
| UVF-020 | Fluid entry capability | Blurnie + OEM | oplus-feature `oplus.software.support_fluid_entry` | **Already present in OEM product oplus-feature (B line 28) and other OEM files** | OEM feature loader | No-op merge | OEM has it | None | ALREADY PROVIDED BY OEM |
| UVF-021 | Fluid notification replacement | Blurnie + OEM | oplus-feature `oplus.software.fluid_replace_ntf` | **Already present in OEM product oplus-feature (B line 29)** | OEM feature loader | No-op merge | OEM has it | None | ALREADY PROVIDED BY OEM |
| UVF-022 | Wallpaper animation capability | Blurnie | oplus-feature `oplus.software.wallpaper_animation` | **Absent in OEM product/stock oplus-feature (B grep no match)** | OEM feature loader; file-based | Add via per-file merged XML delta (not whole-dir replacement) only for targeted file; reversible | Not present in B; present in A overlay | Effect unknown | RETAIN WITH REDESIGN |
| UVF-023 | Zoom wallpaper capability | Blurnie | oplus-feature `oplus.software.zoom_wallpaper` | Absent in OEM B | OEM feature loader | Per-file merged XML delta | Not present in B | Effect unknown | RETAIN WITH REDESIGN |
| UVF-024 | Launcher "high device level" / premium capability | Blurnie | app-feature `com.android.launcher.DEVICE_LEVEL_HIGH` (+ duplicate premium file) | Absent in OEM product app-features B | Launcher consumer | Per-file merged delta or dedicated feature file (single declaration); avoid whole-dir mask | Not present in B; present in A | May unlock unrelated launcher behavior; risk of spoofing device tier | RETAIN WITH REDESIGN |
| UVF-025 | New recents vibration | Blurnie | app-feature `com.android.launcher.NEW_RECENTS_VIBRATION` | Absent in OEM B | Launcher/haptics | Per-file merged delta / dedicated file; single declaration | Not present in B | Minor; UX preference | RETAIN WITH REDESIGN |
| UVF-026 | Launcher GC when user present | Blurnie | `com.android.launcher.gc_when_user_present boolean:true` | Absent in OEM B | Launcher memory behavior | Research-gated; include only if proven harmless/beneficial; not a "visual" feature | Not present in B | Perf/jank impact unknown | RESEARCH REQUIRED |
| UVF-027 | Spring animation app start | Blurnie | `com.android.launcher.support_spring_animation_app_start boolean:true` | Absent in OEM B | Launcher animation | Per-file merged delta | Not present in B | Visual effect unknown | RETAIN WITH REDESIGN |
| UVF-028 | Disable new launcher layout | Blurnie | `com.android.launcher.DISABLE_USE_NEW_LAYOUT` | Absent in OEM B | Launcher layout | Research-gated; may regress layout; keep optional | Not present in B | Regressive UX risk | RESEARCH REQUIRED |
| UVF-029 | Auto add search widget | Blurnie | `com.android.launcher.widget.auto_add_search` | Absent in OEM B; separate file in A | Launcher widget | Exclude from "visual blur/animation" core; optional unrelated convenience, default off | Not present in B | Unrelated to visual effect; changes home screen | DEFER |
| UVF-030 | Blurnie global side effects (locale opt-in / BT LE audio contact sharing) | Blurnie v2.0 ref only | `service.sh` settings put global | **Not present in installed v2.1 module; B globals null** | settings global | Do not port | A/B null | Unrelated/privacy-adjacent | EXCLUDE WITH JUSTIFICATION |
| UVF-031 | OEM extension visibility/integrity (non-user-facing safety feature) | RUI-Tweak requirement | Blurnie masked 53 OEM files | B reveals 41+18 stock files | File system/config loading | Never whole-dir replace; audit/read-only compare | A/B proves masking | Stock baseline per firmware needed | RETAIN (new safety requirement) |

## B. Non-feature implementation mechanisms (not user features)

| Mechanism ID | Source | Mechanism | Decision |
|---|---|---|---|
| UIM-001 | Blurnie | Whole-dir bind mount of extension dirs | EXCLUDE WITH JUSTIFICATION (masks OEM files) |
| UIM-002 | Blurnie | `system.prop` boot injection via module | REPLACE with managed boot-capability layer (minimal, explicit) |
| UIM-003 | Blurnie | MMT-Extended installer/update | EXCLUDE WITH JUSTIFICATION (not app scope; GPL/packaging issues) |
| UIM-004 | TC | Shizuku/Wireless ADB/accessibility pairing | DEFER/EXCLUDE for RUI-Tweak v1 (KernelSU-first) |
| UIM-005 | TC | In-app GitHub updater | EXCLUDE WITH JUSTIFICATION (supply chain) |
| UIM-006 | TC | Auto instant-apply on selection / auto reboot flows | EXCLUDE/REDESIGN to explicit confirm |

## C. Coverage summary

- TC unique user features retained (redesigned): UVF-001..010.
- Blurnie unique capabilities retained as candidates (redesigned): UVF-011..017,022..028.
- Already provided by OEM: UVF-019..021.
- Excluded with justification: UVF-030 and all invasive mechanisms.
- Deferred/research: UVF-018,026,028,029,015-017 need proof.
