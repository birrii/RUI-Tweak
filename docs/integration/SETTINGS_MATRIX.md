# RUI-Tweak - Android Settings Matrix (TrueColorOS x Blurnie)

**Scope:** static source inspection + read-only ADB `settings get` observations on RMX3943 (2026-12-20). No settings were written.

## Combined settings matrix

**Config A live context (2026-12-20):** Blurnie v2.1 enabled (no service.sh in installed module) + TrueColorOS v1.2.1 installed/owner-confirmed active. Modified baseline, not factory. Ownership not proven from values alone.

| Namespace | Exact key | Project(s) | Read op | Write op | Values used by code | Associated feature | Source file:line | User scope (as used) | Existing restoration behavior | Dependencies on props/other settings | Device observed (RMX3943, Config A) | Ownership/evidence note |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Secure | `Setting_AodState` | TrueColorOS | `settings get secure Setting_AodState` (`readAodValues`) | `settings put secure Setting_AodState <value>` | `1` partial, `2` full, `0` disable | AOD master mode | `AodSettings.kt:4-6,19,28,36`; `AodViewModel.kt:275,295,306,1091,1130` | Secure namespace (device/secure setting; code uses plain `settings` command without `--user`) | OFF writes `0` for all AOD keys (not original baseline). No snapshot restore. | Coupled with other AOD keys in enable/disable batches. | `0` (observed) | TC can write/read; mixed AOD state. Not attributed. |
| Secure | `Setting_AodState_Local` | TrueColorOS | read in batch | put in batch | `1` enable, `0` disable | Local AOD state copy | `AodSettings.kt:7,20`; `AodViewModel.kt:1091,1130` | Secure | OFF writes `0`; no baseline restore. | Written with master enable/disable. | `1` (observed) | Mixed AOD state. Not attributed. |
| Secure | `Setting_AodUserEnergySavingSet` | TrueColorOS | read in batch | put in batch | `0` when enabling AOD ("clears battery-saving block"), `0` also when disabling bundle | AOD energy-saving override | `AodSettings.kt:21`; `AodViewModel.kt:1091,1130` | Secure | OFF writes `0` (same as enable value in this implementation) - cannot restore prior nonzero/user/OEM value. | Part of AOD bundle. | `2` (observed) | Explicit nonzero differs from TC's current write values (`0`). Not attributed to TC/Blurnie/OEM. |
| Secure | `panoramic_aod_enable` | TrueColorOS | read in batch; also read before/after single-key write | put in batch / conditional put `1` | `1` enable, `0` disable | Panoramic AOD enable | `AodSettings.kt:8,22`; `AodViewModel.kt:294-307,1091,1130` | Secure | OFF writes `0`; no baseline restore. Single-mode write may restore `1` if OEM cleared it during master write. | Depends on AOD master flow. | `0` (observed) | TC can write; not attributed. |
| Secure | `oplus_keyguard_panoramic_aod_support` | TrueColorOS | read in batch | put in batch | `1` enable, `0` disable | Panoramic AOD support | `AodSettings.kt:23`; `AodViewModel.kt:1091,1130` | Secure | OFF writes `0`; no baseline restore. | Part of AOD bundle. | `0` (observed) | TC can write; not attributed. |
| Secure | `oplus_keyguard_panoramic_aod_all_day_support` | TrueColorOS | read in batch | put in batch / single-key write | `1` all-day on, `0` off | All-day panoramic AOD | `AodSettings.kt:9,24,37`; `AodViewModel.kt:323-327,1091,1130` | Secure | OFF writes `0`; no baseline restore. | Can be written alone when AOD is on. | `0` (observed) | TC can write; not attributed. |
| System | `system_material_blur_enable` | TrueColorOS | `settings get system system_material_blur_enable` (backup/verify) | `settings put system ... 1` / restore previous / delete | enable `1`; restore previous string; delete when backup null/"null"; empty backup writes `''` | Live Control Center blur | `AodViewModel.kt:1290-1351,1618-1626` (key constant at 1619) | System namespace (global-ish system table; code uses no `--user`) | Attempts restore: if backup null/"null" => `settings delete system <key>`; if empty => put empty; else put backup. Backup removed after restore attempt. | Co-written with `animationBlurrySwitch` and sometimes `debug.systemui.gaussblur_level`. | `1` (observed) | TC can set `1`; OEM/default/prior state also possible. Not attributed. |
| System | `animationBlurrySwitch` | TrueColorOS | get for backup/verify | put `1` / restore / delete | enable `1`; restore previous or delete | Live Control Center blur | `AodViewModel.kt:1290-1351,1618-1626` (1619) | System | Same restore pattern as above. | Co-written with `system_material_blur_enable`. | `1` (observed) | TC can set `1`; not attributed. |
| System | `system_material_stroke_enable` | TrueColorOS | get for backup/verify | put `1` / restore / delete | enable `1`; restore previous or delete | Contour glow | `AodViewModel.kt:1353-1409,1620-1626` (1620) | System | Attempts restore to previous value or delete when absent/null backup. Backup removed after off attempt. | None explicit except SystemUI restart recommendation. | `1` (observed) | TC can set `1`; not attributed. |
| Global | `settings_app_locale_opt_in_enabled` | Blurnie | none | `settings put global settings_app_locale_opt_in_enabled false` | `false` | Unrelated service-side side effect | `service.sh:1` | Global | **No restoration behavior** in code; uninstall does not restore. | None. | `null` (observed, absent) | Installed Blurnie v2.1 has no `service.sh`; null is consistent with no write. Not proof of never modified historically. |
| Global | `settings_app_bt_le_audio_contact_sharing_enabled` | Blurnie | none | `settings put global settings_app_bt_le_audio_contact_sharing_enabled true` | `true` | Unrelated service-side side effect | `service.sh:2` | Global | **No restoration behavior**; uninstall does not restore. | None. | `null` (observed, absent) | Installed Blurnie v2.1 has no `service.sh`; null is consistent with no write. Not proof of never modified historically. |

## Config B observed (2026-12-20, Blurnie disabled, TrueColorOS active)

| Setting | Config A | Config B | Delta |
|---|---|---|---|
| Secure `Setting_AodState` | `0` | `2` | changed |
| Secure `Setting_AodState_Local` | `1` | `1` | unchanged |
| Secure `Setting_AodUserEnergySavingSet` | `2` | `0` | changed |
| Secure `panoramic_aod_enable` | `0` | `0` | unchanged |
| Secure `oplus_keyguard_panoramic_aod_support` | `0` | `0` | unchanged |
| Secure `oplus_keyguard_panoramic_aod_all_day_support` | `0` | `0` | unchanged |
| System `system_material_blur_enable` | `1` | `1` | unchanged |
| System `animationBlurrySwitch` | `1` | `1` | unchanged |
| System `system_material_stroke_enable` | `1` | `1` | unchanged |
| Global `settings_app_locale_opt_in_enabled` | `null` | `null` | unchanged (absent) |
| Global `settings_app_bt_le_audio_contact_sharing_enabled` | `null` | `null` | unchanged (absent) |

Attribution: no agent writes. AOD secure changes coincided with A/B observation window while TrueColorOS remained active; not attributed to Blurnie disable. System blur/stroke and globals unchanged.

## Absence vs explicit value

- TrueColorOS reads settings as strings and maps empty/`"null"` to `null` in memory (`readAodValues`, line 1140). For backups it stores `"null"` when a setting was absent/blank in some flows (`1298,1378`).
- Restore behavior distinguishes:
  - backup `null` or `"null"` => `settings delete ...` (attempt to restore absence)
  - backup empty string => `settings put ... ''`
  - otherwise => `settings put ... <backup>`
- On device, AOD energy-saving key was `2` (explicit value), not absent and not `0`. TrueColorOS would overwrite it with `0` on enable and also leave `0` on disable bundle.
- Blurnie global keys were `null` (absent) on device, not `false`/`true`; no evidence Blurnie service ran on this device.

## Scope/privilege notes

- TrueColorOS executes settings commands via selected shell backend (Shizuku/ADB/root resolver for AOD; same resolver for debug toggles in code path). It does not specify `--user`.
- Blurnie uses plain `settings put global ...` in boot `service.sh` (root shell context during module service stage).

## Evidence gaps

- No proof which user/profile scope these values are effectively read by OEM services on RMX3943.
- No runtime proof that writing these keys changes visible AOD/blur behavior on RMX3943.
- No evidence of Blurnie service having modified the two Global keys on this device (both absent now).
