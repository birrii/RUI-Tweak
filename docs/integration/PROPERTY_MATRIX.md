# RUI-Tweak - Property Matrix (TrueColorOS x Blurnie)

**Scope:** static source inspection of `references/TrueColorOS` (`16dc1f3`) and `references/Blurnie` (`9fc35d2`) + non-privileged read-only ADB observations from RMX3943 on 2026-12-20. No writes, no mounts, no privileged operations.

## Combined matrix

**Config A live context (2026-12-20):** Blurnie v2.1 module enabled (bind-mount active per mountinfo) + TrueColorOS v1.2.1 installed/owner-confirmed active. This is a modified baseline, not factory. Values below are observed values; ownership is not proven unless stated.

| Property | Project(s) | Source file:line | Op | Values written/read by code | Default/fallback in code | Associated feature | Timing | Persistence (as implemented/expected) | Dependencies | Existing restoration behavior | Device observed (RMX3943, Config A) | Ownership/evidence note |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `persist.sys.oplus.anim_level` | TrueColorOS; Blurnie | TC: `data/AodSettings.kt:47`, `AodViewModel.kt:1168,1170-1176,1182-1246`, `ui/screens/AnimsScreen.kt:220`, `ui/screens/SettingsScreen.kt:147`; BL: `system.prop:5,12` | TC: read+write; BL: declares write (twice) | TC writes `1`,`2`,`3` (`AnimSettings.Level`); reads raw string and maps known values else null. BL declares `1` then `2` in same file. | TC: unknown/unset => `null` parsed; selected falls back to previous selection/Flagship in UI state (`selectAnimLevel` keeps selection, readback fallback `parsed ?: level`). No baseline restore. BL: no fallback logic. | TC animation tier (Flagship/Midrange/Low end). BL "advanced animation level" / blur-animation bundle. | TC: runtime on user apply (or instant apply). BL: boot-time module property load (`system.prop`). | `persist.sys.*` is persistent property namespace; TC expects reboot for full effect (`AnimsScreen`/notice). BL reapplies on boot while module enabled. | TC requires root (`su`) to write; refuses explicit Shizuku mode for write. OEM must consume key for visible effect. | TC: none (no original value saved; user can choose another tier only). BL: no uninstall restore; property may remain per system/module behavior. | `1` (observed). | Present on device; declared by installed Blurnie `system.prop`. No TC write path. **Consistent with Blurnie/module boot prop, not exclusively proven.** | Matches TC Flagship and installed Blurnie system.prop line 3, but installed module also declares `=2` later. Conflicting writers possible; **not attributed**. |
| `debug.systemui.gaussblur_level` | TrueColorOS | `AodViewModel.kt:1630` (const), `1170,1176,1250-1267,1319-1330,1452-1512,1618-1631`; `model/AppState.kt:42`; `ui/screens/BlursScreen.kt:119,130` | Read+write | Write `1` to enable. Restore: previous snapshot value; if snapshot empty string writes `''` (clear); if no backup in generic off path uses `0`. Reads current value via `getprop`. | No explicit default constant; missing backup off-path becomes `0`; empty snapshot becomes empty string. UI state default false. | Control Center glass blur; also touched by Live CC blur when glass not active. | Runtime on toggle; effect may require SystemUI restart (UI notice sets restart pending). | Debug prop: typically non-persistent across reboot; code treats as temporary/debug and stores backup in app prefs. | Requires shell access through resolver (Shizuku/ADB/root). Shared with Live CC. CC glass UI gated by `ccGlassSupported` (Oplus major >=17). | Partial/best-effort: snapshots previous value in prefs (`PREF_CC_BACKUP` or `PREF_LIVE_CC_BACKUP_GAUSS`), restores on off; but shared ownership can skip/clear restore and backup may be removed after failed restore. | empty/unset (observed). | Installed Blurnie declares `1` but device shows empty. **Conflict/ineffective/masked**; cause unknown. |
| `debug.systemui.anim_level` | TrueColorOS | `AodViewModel.kt:1631` (const), `1171,1177,1411-1420,1442-1512,1630-1631`; `ui/screens/BlursScreen.kt:148` | Read+write | Write `1` to enable. Restore previous snapshot; empty snapshot => `''`; missing backup => `0`. | Missing backup off-path becomes `0`. | Live alert blur. | Runtime on toggle; restart pending. | Debug prop, expected non-persistent; backup in prefs. | Requires shell access. | Best-effort snapshot/restore in prefs (`PREF_LIVE_ALERT_BACKUP`). | empty/unset (observed). | Installed Blurnie declares `1` but device shows empty. **Conflict/ineffective/masked**; cause unknown. |
| `ro.surface_flinger.supports_background_blur` | Blurnie | `system.prop:3` | Declares value (boot prop) | `1` | None in Blurnie code. | Blur capability claim (background blur). | Boot-time module prop application. | Module-provided property while module active; not a runtime toggle. | SurfaceFlinger/OEM support required for real effect. | No uninstall restore logic; removing module stops module-provided prop. | `1` (observed). | Present on device; declared by installed Blurnie `system.prop`. No TC write path. **Consistent with Blurnie/module boot prop, not exclusively proven.** |
| `ro.surface_flinger.media_panel_bg_blur` | Blurnie | `system.prop:4` | Declares value | `1` | None. | Media panel blur capability claim. | Boot-time. | Module-provided. | OEM/SurfaceFlinger consumer unknown on RMX3943. | No restore. | `1` (observed). | Present on device; declared by installed Blurnie `system.prop`. No TC write path. **Consistent with Blurnie/module boot prop, not exclusively proven.** |
| `ro.oplus.gaussianlevel` | Blurnie | `system.prop:6` | Declares value | `3` | None. | OEM gaussian blur level claim. | Boot-time. | Module-provided. | Oplus framework consumer unknown. | No restore. | `3` (observed). | Declared by installed Blurnie `system.prop`; no TC write path. Consistent with Blurnie, not exclusively proven. |
| `ro.oplus.animationlevel` | Blurnie | `system.prop:7` | Declares value | `3` | None. | OEM animation level claim (different key from `persist.sys.oplus.anim_level`). | Boot-time. | Module-provided. | Oplus framework consumer unknown. | No restore. | `3` (observed). | Declared by installed Blurnie `system.prop`; no TC write path. Consistent with Blurnie, not exclusively proven. |
| `ro.launcher.blur.appLaunch` | Blurnie | `system.prop:8` | Declares value | `0` | None. | Launcher blur/app launch behavior. | Boot-time. | Module-provided. | OEM launcher consumer unknown. | No restore. | `0` (observed). | Declared by installed Blurnie `system.prop` (launcher blur=0 / volume blur disable=0). Consistent with Blurnie, not exclusively proven. |
| `vendor.display.enable_rounded_corner` | Blurnie | `system.prop:9` | Declares value | `1` | None. | Rounded corner display/renderer behavior. | Boot-time. | Module-provided/vendor prop. | Vendor display stack consumer unknown. | No restore. | empty/unset (observed). | Installed Blurnie declares `1` but device shows empty. **Conflict/ineffective/masked**; cause unknown. |
| `ro.oplus.display.disable.volume_blur` | Blurnie | `system.prop:10` | Declares value | `0` | None. | Volume panel blur disable flag (0 means not disabled). | Boot-time. | Module-provided. | Oplus UI consumer unknown. | No restore. | `0` (observed). | Declared by installed Blurnie `system.prop` (launcher blur=0 / volume blur disable=0). Consistent with Blurnie, not exclusively proven. |
| `disable_window_blurs` | Blurnie | `system.prop:11` | Declares value | `1` | None. | Ambiguous blur-related toggle (name suggests disable). | Boot-time. | Module-provided. | Unknown consumer; not same as Android `Settings.Global.disable_window_blurs`. | No restore. | `1` (observed). | Present on device; declared by installed Blurnie `system.prop`. No TC write path. **Consistent with Blurnie/module boot prop, not exclusively proven.** |
| `ro.build.version.oxygenos` | TrueColorOS | `data/DeviceInfo.kt:62,69,76` | Read-only | N/A (reads string) | Empty string treated as blank. | OS/brand detection. | Runtime (device info read). | N/A. | ROM may not expose. | N/A. | empty (observed). |
| `ro.build.version.coloros` | TrueColorOS | `data/DeviceInfo.kt:63,69,76` | Read-only | N/A | Empty string. | OS/brand detection. | Runtime. | N/A. | ROM may not expose. | N/A. | empty (observed). |
| `ro.build.version.oplusrom` | TrueColorOS | `data/DeviceInfo.kt:64,70,76` | Read-only | N/A | Empty string. | OS/brand detection / major version parsing. | Runtime. | N/A. | ROM may expose Oplus version. | N/A. | `V16.0.0` (observed). | Read-only ROM identity; not modified by TC/Blurnie. |
| `ro.oplus.version` | TrueColorOS | `data/DeviceInfo.kt:65,71,76` | Read-only | N/A | Empty string. | OS/brand detection fallback. | Runtime. | N/A. | ROM may not expose. | N/A. | empty (observed). |
| `ro.soc.model` | TrueColorOS | `data/DeviceInfo.kt:116` | Read-only | N/A | Fallback to `ro.hardware.chipname` then `ro.board.platform`. | SoC/chipset display. | Runtime. | N/A. | Platform prop availability. | N/A. | not queried in this ADB pass (evidence gap). | Read-only. |
| `ro.hardware.chipname` | TrueColorOS | `data/DeviceInfo.kt:117` | Read-only | N/A | Fallback property. | SoC/chipset display. | Runtime. | N/A. | Platform prop availability. | N/A. | not queried. | Read-only. |
| `ro.board.platform` | TrueColorOS | `data/DeviceInfo.kt:117` | Read-only | N/A | Fallback property. | SoC/chipset display. | Runtime. | N/A. | Platform prop availability. | N/A. | not queried. | Read-only. |
| `ro.soc.manufacturer` | TrueColorOS | `data/DeviceInfo.kt:120` | Read-only | N/A | Blank => null. | SoC vendor display. | Runtime. | N/A. | Platform prop availability. | N/A. | not queried. | Read-only. |
| `sys.boot_completed` | Blurnie (generated helper code) | `common/function.sh:103` (sed-inserted into boot-completed script wrapper) | Read (generated command) | compares to `"1"` | none; loops until 1. | Boot-completed script scheduling helper. | Generated install-time; would run at boot-completed script runtime if used. | N/A. | Android boot property. | N/A. | not queried (not relevant). | Helper-generated only; not observed in installed v2.1 module. |

## Config B observed (2026-12-20, Blurnie disabled, TrueColorOS active)

| Property | Config A (Blurnie active) | Config B (Blurnie disabled) | Delta |
|---|---|---|---|
| `persist.sys.oplus.anim_level` | `1` | `1` | unchanged |
| `debug.systemui.gaussblur_level` | empty | empty | unchanged |
| `debug.systemui.anim_level` | empty | empty | unchanged |
| `ro.surface_flinger.supports_background_blur` | `1` | empty | reverted/absent without module |
| `ro.surface_flinger.media_panel_bg_blur` | `1` | empty | reverted/absent |
| `ro.oplus.gaussianlevel` | `3` | `1` | changed |
| `ro.oplus.animationlevel` | `3` | empty | reverted/absent |
| `ro.launcher.blur.appLaunch` | `0` | empty | reverted/absent |
| `vendor.display.enable_rounded_corner` | empty | empty | unchanged (module declared 1 but never observed) |
| `ro.oplus.display.disable.volume_blur` | `0` | `1` | changed |
| `disable_window_blurs` | `1` | empty | reverted/absent |
| `ro.build.version.oplusrom` | `V16.0.0` | `V16.0.0` | unchanged |

Attribution: property deltas strongly correlate with Blurnie module disabled (values match module system.prop influence), except `persist.sys.oplus.anim_level` stayed `1` and `vendor.display.enable_rounded_corner` stayed empty.

## Explicit findings

### Identical properties modified/declared by both projects
- `persist.sys.oplus.anim_level` - **EXACT RESOURCE OVERLAP**. TC writes runtime value `1|2|3` via `setprop` (root). Blurnie declares `1` then `2` in `system.prop` and would apply via module boot property mechanism.

### Conflicting value assignments
- `persist.sys.oplus.anim_level`: Blurnie self-conflict (`system.prop:5=1`, `system.prop:12=2`). Blurnie also conflicts with TC's user-selected value.

### Shared by multiple features
- `debug.systemui.gaussblur_level`: shared by TC "Control Center glass blur" and "Live blur in Control Center" (Live CC touches prop only when glass not active; glass off leaves prop when Live CC active).

### Different properties possibly controlling equivalent functionality
- `persist.sys.oplus.anim_level` (TC+BL), `ro.oplus.animationlevel` (BL), `ro.oplus.gaussianlevel` (BL) - name-adjacent animation/blur levels; **semantic overlap is unproven**.
- `debug.systemui.gaussblur_level` (TC debug prop), `ro.surface_flinger.supports_background_blur`/`ro.surface_flinger.media_panel_bg_blur`/`disable_window_blurs`/`ro.oplus.display.disable.volume_blur` (BL props) - all blur-related but different layers/consumers; **not equivalent without evidence**.

### Read-only / persistent / debug / vendor classifications
- Read-only in code: `ro.build.version.*`, `ro.oplus.version`, `ro.soc.*`, `ro.hardware.chipname`, `ro.board.platform`.
- Persistent namespace: `persist.sys.oplus.anim_level`.
- Debug namespace: `debug.systemui.gaussblur_level`, `debug.systemui.anim_level`.
- Vendor/ROM/framework props (Blurnie): `ro.surface_flinger.*`, `ro.oplus.*`, `ro.launcher.*`, `vendor.display.enable_rounded_corner`, `disable_window_blurs`.

## Evidence gaps
- No runtime proof on RMX3943 that any of these properties changes visible behavior.
- Device currently shows many Blurnie-like values but origin is unknown (stock ROM, previous module, or user change) - cannot be called factory original.
- `vendor.display.enable_rounded_corner` was empty on device while Blurnie declares `1`; all other Blurnie prop values observed matched current device values.
- No privileged read of property writeability/SELinux contexts beyond normal `getprop`.
