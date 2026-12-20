# RUI-Tweak - TrueColorOS execution trace

**Scope:** static code trace from UI to system interaction in `references/TrueColorOS` (`16dc1f3`). No runtime execution. Relevant code excerpts are consolidated in local-only `diagnostics/VISUAL_INTEGRATION_EVIDENCE.md` (not for GitHub publication).

## 1. Entry points and state model

- `MainActivity.kt:18-63` creates `AodViewModel`, wires notification permission callback, schedules update check (`UpdateScheduler.schedule`), handles update intents, and calls `viewModel.onAppResume()`.
- `ui/AodRoot.kt` renders pages (AOD/Animations/Blurs/Settings) and binds UI actions to `AodViewModel`.
- `AodViewModel.kt:58-95` owns mutable `uiState`, prefs, shell mutex (`shellMutex.withLock`), pending actions, and backend instances (`rootAccess`, `shizukuAccess`, `adbAccess`).

## 2. Privileged execution abstraction

| Layer | File:line | Behavior |
|---|---|---|
| `ShellResult` | `access/ShellAccess.kt:16-22` | Holds `exitCode`, `output`, `timedOut`; success = exitCode 0 and not timed out. |
| `ShellAccess` | `access/ShellAccess.kt:31-34` | Common interface: `label`, `execute(command)`. |
| `runProcess` | `access/ShellAccess.kt:63-90` | Drains stdout/stderr, waits with timeout, destroys on timeout, returns combined output. |
| Root probe | `access/ShellAccess.kt:92-106` | `su -c id`, timeout 30s, grants only when output contains `uid=0`. |
| Root execute | `access/ShellAccess.kt:108-123` | `ProcessBuilder("su","-c",command)`, 60s timeout. |
| Shizuku execute | `access/ShellAccess.kt:153-182` | Reflective `Shizuku.newProcess(["sh","-c",command]...)`, 20s timeout. |
| ADB execute | `access/AdbAccess.kt` (class used by VM) | Kadb-backed local wireless ADB shell; connect/reconnect handled separately. |
| Prop read | `access/ShellAccess.kt:184-196` | `getprop <key>` local process, 2s wait. |
| Backend resolver | `AodViewModel.kt:981-1044` | AUTO order: authorized Shizuku -> granted root -> ADB connected/reconnect -> root probe -> optional Shizuku permission prompt. SHIZUKU/ADB/ROOT modes force specific backend. |

## 3. Feature traces

### 3.1 AOD status/read

- UI: Home/Device/AOD refresh actions call `refreshAodSettings()` / `refreshAll()`.
- `refreshAodSettings()` (`AodViewModel.kt:1045-1057`): locks mutex, resolves shell without prompt, reads values, caches to `MemoryStore`, computes `evaluatePower()`, updates state.
- `readAodValues()` (`1128-1144`): builds single command joining `printf '<key>='; settings get secure <key>` for all `AodSettings.entries`; parses `key=value`; empty/`null` -> `null`.
- State evaluation (`1146-1164`): exact match of expected ON values => ON; master 1/2 with local 1 => ON else PARTIAL; any nonzero => PARTIAL; else OFF.
- Persistence: `MemoryStore.save/load` (`DeviceInfo.kt:180-208`) stores cache in `aod_memory` prefs; not rollback baseline.

### 3.2 AOD enable/disable

- UI toggle -> `toggleAod()` (`1064-1067`) -> `applyAod(!uiState.isOn)`.
- `performApplyAod()` (`1074-1126`): mutex + busy state; resolves shell (prompts allowed); selects pairs from `AodSettings.enablePairs(fullScreen,allDay)` or `disablePairs` (all zeros).
- Write: joins `settings put secure <key> <value>` commands (`1091-1092`), executes once.
- Read-back: reads all keys; saves memory cache; evaluates power.
- Mismatch handling: counts mismatches against expected written pairs; reports success/partial mismatch. No rollback on mismatch.

### 3.3 Full-screen / all-day sub-toggles

- `setFullScreenAod()` (`270-319`): stores pref. If AOD currently ON, writes only `Setting_AodState` via `performWriteSetting()`.
- `performWriteSetting()` reads panoramic value before write (`294`), writes one key (`295`), then if `keepPanoramic` and panoramic was `1` but became not `1`, re-writes `panoramic_aod_enable=1` (`303-307`). Prevents OEM side effect of master change.
- `setAllDayPanoramic()` (`321-328`): stores pref; if AOD ON writes only `oplus_keyguard_panoramic_aod_all_day_support`.
- No baseline restore for either key.

### 3.4 Animation level

- Read: `readAnimLevel()` (`1166-1180`) uses local `PropReader.getprop` for `persist.sys.oplus.anim_level`, parses to `AnimSettings.Level`, also refreshes CC/live-alert prop state.
- Select/apply: `selectAnimLevel()` stores selection and optionally auto-applies when `instantAnimApply` pref is true (`1182-1189`). Manual apply via `applySelectedAnimLevel()`.
- Write: `applyAnimLevel()` (`1191-1246`) requires root only. It refuses when access mode is SHIZUKU (`1198`), probes root if needed. Executes `setprop persist.sys.oplus.anim_level <1|2|3>` as root (`1223-1224`), verifies with `getprop` (`1225`), updates state.
- No backup of previous value. Reboot not performed; UI/notice indicates reboot for full effect.

### 3.5 Control Center glass blur

- UI: `setControlCenterGlassBlur()` (`1250-1267`).
- Gate: blocks enable when `ccGlassSupported` is false (Oplus major <17 or unknown) with version notice.
- Uses generic debug-prop toggle (`setDebugPropToggle`) for prop `debug.systemui.gaussblur_level`, enabled pref `PREF_CC_GLASS`, backup `PREF_CC_BACKUP`.
- Shared-resource behavior on OFF: if Live CC is active and prop is CC blur prop, it skips restore, clears glass backup, keeps prop at `1` (`1452-1459`).
- Enable path snapshots previous prop value if no backup (`1483-1491`), sets prop to `1` (`1492`), verifies readback equals `1` (`1498-1500`), sets restart pending.
- Off path restores backup or writes `0` when no backup (`1461-1480`), clears backup, sets restart pending.
- Pending action queued when access missing.

### 3.6 Live Control Center blur

- UI: `setLiveCcBlur()` (`1269-1352`).
- Mutex + busy; resolves shell.
- For each System key (`system_material_blur_enable`, `animationBlurrySwitch`): on enable saves current value in backup pref if absent then `settings put system <key> 1`; on disable restores backup via delete/empty/put (`1290-1313`).
- Shared prop handling: only touches `debug.systemui.gaussblur_level` when `ccGlassBlur` is not active (`1315-1331`). Enable stores backup then sets prop 1. Disable restores backup or clears with empty string.
- Verification: on enable checks both System keys read back as `1` (`1333-1338`); does not verify gaussblur prop.
- Sets restart pending and success/failure notice.

### 3.7 Contour glow

- UI: `setContourGlow()` (`1353-1409`).
- Single System key `system_material_stroke_enable`.
- Enable: backup current value if absent, put `1`, verify by reading back `1`.
- Disable: delete when backup null/"null", else put previous value; removes backup pref.
- Sets restart pending. No guaranteed boot reset.

### 3.8 Live alert blur

- UI: `setLiveAlertBlur()` (`1411-1420`) -> generic debug-prop toggle for `debug.systemui.anim_level`.
- Same backup/restore pattern as glass blur but no shared-key special case.

### 3.9 Restart SystemUI

- UI: `restartSystemUi()` (`1515-1567`).
- Resolves any working shell (not root-only). Captures before PID.
- Tries `pkill -f com.android.systemui`; fallback `am crash com.android.systemui` then `cmd activity crash com.android.systemui` (`1533-1539`).
- Polls up to 16x500ms for PID change; changed (including empty) qualifies as restarted (`1541-1550`).
- On success clears `restartPending` pref/flag.

### 3.10 Reboot

- `rebootSystem()` (`1569-1593`) root-only. Runs `(svc power reboot || reboot) >/dev/null 2>&1 &`. No rollback.

## 4. Shared underlying resources (UI-separate but resource-coupled)

| Shared resource | Features sharing it | Coupling |
|---|---|---|
| `debug.systemui.gaussblur_level` | CC glass blur, Live CC blur | Live CC writes prop only when glass not active; glass off avoids restoring when Live CC active. Ordering can lose true baseline. |
| `Settings.System` backup/restore pattern | Live CC blur, Contour glow | Same shell/backup semantics but different keys; no transaction manager. |
| AOD Secure keys bundle | AOD master, full/partial mode, all-day mode | Master toggle rewrites 6 keys. Sub-toggles write individual keys only when AOD is ON. |
| Shell resolver / mutex | All privileged actions | `shellMutex` serializes operations inside app process only; no cross-process/external writer lock. |
| `restartPending` / SystemUI restart | CC glass, Live CC, Contour, Live alert | All mark restart pending; restart is global and manual. |

## 5. Notable implementation gaps (evidence)

- No pre-write baseline for AOD keys; disable is fixed zeros.
- No pre-write baseline for animation property.
- Backup restore can delete/clear backups even when restore command fails or on some paths.
- Shared gaussblur prop has ownership conflict.
- AOD readback/notice can overclaim verification relative to hero/state logic (`HomeScreen` vs `evaluatePower` behavior documented in prior analysis).
- No boot reapply/reconcile for settings/property changes; app uninstall does not roll back.
