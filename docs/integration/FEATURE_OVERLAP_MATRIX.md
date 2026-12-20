# RUI-Tweak - Feature overlap matrix (TrueColorOS x Blurnie)

**Classification:** EXACT RESOURCE OVERLAP / SEMANTIC OVERLAP / DEPENDENCY / CONFLICT / UNIQUE / UNKNOWN.  
**Evidence:** static source refs + RMX3943 read-only observations.

| ID | Relationship | Class | Sources (file:line) | Explanation |
|---|---|---|---|---|
| OV-001 | `persist.sys.oplus.anim_level` runtime setprop vs module property declaration | EXACT RESOURCE OVERLAP | TC `AodSettings.kt:47`, `AodViewModel.kt:1223-1246`; BL `system.prop:5,12` | Same property key targeted by both projects. TC writes `1/2/3` at runtime via root; Blurnie declares values at boot via module `system.prop`. |
| OV-002 | `persist.sys.oplus.anim_level` value `1` (BL line 5) vs `2` (BL line 12) | CONFLICT | BL `system.prop:5,12` | Same file assigns same key twice with different values. Effective value depends on property loader behavior; not assumed. |
| OV-003 | TC animation level user choice vs Blurnie animation level boot value | CONFLICT | TC `AodViewModel.kt:1191-1246`; BL `system.prop:5,12`, module boot model | Different timing/owner: TC runtime user choice; BL boot declaration. Can overwrite each other across reboot/runtime. |
| OV-004 | `debug.systemui.gaussblur_level` used by CC glass blur and Live CC blur | EXACT RESOURCE OVERLAP | TC `AodViewModel.kt:1250-1267,1315-1331,1452-1459,1630` | Same debug prop shared by two UI features. Code has special-case handling but no robust ownership/refcount. |
| OV-005 | CC glass blur disable vs Live CC blur enable/disable ordering | CONFLICT | TC `AodViewModel.kt:1315-1331,1452-1459` | Turning glass off while Live CC active intentionally leaves gaussblur at `1` and drops glass backup; restore order can lose original baseline. |
| OV-006 | AOD master toggle vs full/partial/all-day sub-toggles | DEPENDENCY / EXACT RESOURCE OVERLAP | TC `AodSettings.kt:3-44`; `AodViewModel.kt:270-329,1074-1126` | Master writes all 6 keys. Sub-toggles depend on AOD being ON and write individual keys (`Setting_AodState` or all-day key). |
| OV-007 | AOD disable writes fixed zeros | CONFLICT (with baseline preservation) | TC `AodSettings.kt:43`; `AodViewModel.kt:1088,1110-1125` | Disable is not a restore of original values; conflicts with "preserve OEM/user config" requirement. |
| OV-008 | `Settings.System system_material_blur_enable` and `animationBlurrySwitch` Live CC pair | DEPENDENCY | TC `AodViewModel.kt:1290-1338,1618-1619` | Live CC treats both as required pair; verifies both read back `1`. |
| OV-009 | Live CC blur System settings vs gaussblur prop | DEPENDENCY (conditional) | TC `AodViewModel.kt:1315-1331` | Live CC may also set gaussblur prop when CC glass is not active. |
| OV-010 | CC glass/Live CC/Contour/Live alert vs SystemUI restart | DEPENDENCY | TC `AodViewModel.kt:1340-1351,1401-1408,1470-1509,1515-1567`; UI notices | Visual changes are applied as writes but effect often depends on SystemUI restart. |
| OV-011 | Blurnie `ro.oplus.animationlevel=3` vs TC/Blurnie `persist.sys.oplus.anim_level` | SEMANTIC OVERLAP / UNKNOWN | BL `system.prop:5,7,12`; TC `AodSettings.kt:47` | Similar names suggest animation tiering, but keys differ and consumer mapping unproven. |
| OV-012 | Blurnie `ro.oplus.gaussianlevel=3` vs TC `debug.systemui.gaussblur_level` | SEMANTIC OVERLAP / UNKNOWN | BL `system.prop:6`; TC `AodViewModel.kt:1630` | Both mention gaussian/blur but different layer and key namespace; no proof same effect. |
| OV-013 | Blurnie `ro.surface_flinger.supports_background_blur=1` / `media_panel_bg_blur=1` vs TC blur toggles | SEMANTIC OVERLAP | BL `system.prop:3-4`; TC CC/Live CC/Contour/Live alert | Blurnie sets renderer/vendor capability-like props; TC toggles runtime SystemUI/System settings/debug props. Different mechanisms, possible related blur domain. |
| OV-014 | Blurnie `disable_window_blurs=1` vs blur-enablement intent | CONFLICT / UNKNOWN | BL `system.prop:11` | Name suggests disabling window blurs, conflicting with module's blur intent; actual consumer unknown. |
| OV-015 | Blurnie `ro.oplus.display.disable.volume_blur=0` vs blur behavior | SEMANTIC OVERLAP / UNKNOWN | BL `system.prop:10` | Suggests volume blur not disabled; relation to TC CC blur not proven. |
| OV-016 | Blurnie OEM extension flags vs TC runtime blur/animation toggles | SEMANTIC OVERLAP | BL `my_product/etc/extension/*`; TC animation/blur features | Both target visual/animation experience. Blurnie uses OEM feature-flag files; TC uses settings/props. No direct key overlap. |
| OV-017 | Blurnie extension bind-mount vs OEM extension directories | EXACT RESOURCE OVERLAP (VERIFIED ACTIVE on Config A) | BL `post-fs-data.sh:5-6`; `/proc/self/mountinfo` roots `/adb/modules/Blurnie/...` | Installed Blurnie v2.1 actively bind-mounts both extension dirs over OEM dirs. Whole-dir masking confirmed. |
| OV-018 | Blurnie duplicate feature flags inside payload | CONFLICT / redundancy | BL product+stock+aggregate XMLs listed in `BLURNIE_EXTENSION_ANALYSIS.md` | Duplicate flags (`support_fluid_entry`, `fluid_replace_ntf`, launcher flags) and malformed aggregate file create uncertain parse precedence. |
| OV-019 | Blurnie malformed `com.oplus.app-features.xml` vs valid device file | UNIQUE (Blurnie defect) / CONFLICT with safe deployment | BL `com.oplus.app-features.xml:1-9`; RMX3943 observed file valid | Device currently has valid equivalent file without stray `<`; Blurnie payload is malformed. |
| OV-020 | Blurnie global settings writes vs TC/visual features | UNIQUE (Blurnie side effect) | BL `service.sh:1-2` | Locale opt-in and BT LE audio contact sharing settings are unrelated to blur/animation and absent on RMX3943. |
| OV-021 | TC device-info property reads vs Blurnie prop writes | NO DIRECT OVERLAP | TC `DeviceInfo.kt:62-121`; BL `system.prop` | TC reads ROM/soc props for diagnostics; Blurnie writes different visual props. |
| OV-022 | RMX3943 observed prop values vs Blurnie declarations | UNKNOWN provenance / SEMANTIC OVERLAP | device `getprop` observations; BL `system.prop` | Many values match Blurnie declarations (`anim_level=1`, `surface_flinger supports=1`, `gaussianlevel=3`, etc.), but origin is not proven (stock ROM vs previous mod). |
| OV-023 | RMX3943 observed extension files vs installed Blurnie module | EXACT FILE-SET OVERLAP + VERIFIED ACTIVE OVERLAY | OEM comparison + mountinfo + hashes | Same filenames and SHA256 match installed Blurnie v2.1 module. mountinfo proves active bind mount. Underlying OEM files masked. |
| OV-024 | TC root backend vs Blurnie root/module boot mechanism | SEMANTIC OVERLAP (privilege model) | TC `ShellAccess.kt`/resolver; BL module scripts | Both need root-level privilege contexts, but delivery differs: app runtime commands vs module boot scripts/mount/property injection. |
| OV-025 | TC uninstall/app removal vs state restoration | CONFLICT (user expectation) | TC has no boot service; Blurnie uninstall lacks settings/prop restore | Neither project guarantees full restoration of modified system state. |

## Live Config A evidence (2026-12-20)

- Blurnie v2.1 is **active** (verified): mountinfo shows bind mounts from `/data/adb/modules/Blurnie/.../extension` to both `/my_product/etc/extension` and `/my_stock/etc/extension`.
- Visible extension files match installed module hashes. The local `references/Blurnie` git tree differs on `com.oplus.app-features.xml` (malformed in reference; valid in installed module).
- Installed Blurnie v2.1 has no `service.sh`; Global side-effect keys remain `null`.
- System blur/stroke settings are `1`, debug blur props empty, AOD secure keys mixed (`EnergySavingSet=2`, `Local=1`, others 0), `persist.sys.oplus.anim_level=1`.
- These are observed states only; not proof of which app/tool set them.

## High-priority overlaps for RUI-Tweak design

1. **OV-001/003** - one owner for `persist.sys.oplus.anim_level`.
2. **OV-004/005** - one owner/refcount for `debug.systemui.gaussblur_level`.
3. **OV-006/007** - AOD must move from zero-fill to baseline restore.
4. **OV-013/016** - do not treat Blurnie prop/XML bundle as equivalent to TC runtime toggles without proof.
5. **OV-017/019/023** - avoid whole-directory OEM extension replacement; RMX3943 already contains equivalent valid files.
