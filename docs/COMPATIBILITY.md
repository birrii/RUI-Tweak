# RUI-Tweak - compatibility matrix

**Status:** live evidence updated (Config A/B, 2026-12-20). Values are observed, not factory defaults. No device was modified by agent.

## Targets

| Target | Status | Evidence |
|---|---|---|
| RMX3943 / RMX3943EEA / RE6092 (`RMX3943_16.0.5.1310(EX01)`, Oplus V16.0.0, API 36) | Primary target, partially verified | Live ADB diagnostics (Config A/B), AOD/prop/mount checks |
| Any other Realme/Oplus device | Not claimed | No evidence |

## RMX3943 verified facts

- Android 16 (API 36), SELinux Enforcing.
- `su -c id` works in authorized KernelSU session (`u:r:ksu:s0`) for read-only checks.
- ADB shell read access works for relevant getprop/settings/mountinfo/extension files.
- Display modes observed: 50/60/90/120.00001 Hz; default peak config 90; `user_refresh_rate` null, `peak_refresh_rate` null (observed).
- TrueColorOS installed (`com.true.coloros` 1.2.1) in tested state.
- Blurnie v2.1 module observed active in Config A; disabled in Config B.

## Config A/B compatibility evidence (visual stack)

| Area | Config A (Blurnie active) | Config B (Blurnie disabled) | Compatibility note |
|---|---|---|---|
| Extension dirs | bind-mounted from Blurnie module | stock OEM 41/18 files visible | whole-dir mount masks OEM; redesign required |
| `persist.sys.oplus.anim_level` | 1 | 1 | runtime key exists; ownership ambiguous |
| `ro.surface_flinger.supports_background_blur` | 1 | empty | Blurnie-correlated |
| `ro.surface_flinger.media_panel_bg_blur` | 1 | empty | Blurnie-correlated |
| `ro.oplus.gaussianlevel` | 3 | 1 | Blurnie-correlated; semantics unknown |
| `ro.oplus.animationlevel` | 3 | empty | Blurnie-correlated; not equal to anim_level |
| `ro.launcher.blur.appLaunch` | 0 | empty | Blurnie-correlated; semantics unknown |
| `ro.oplus.display.disable.volume_blur` | 0 | 1 | Blurnie-correlated; conflicts with OEM XML name |
| `disable_window_blurs` | 1 | empty | Blurnie-correlated; meaning suspicious |
| `vendor.display.enable_rounded_corner` | empty | empty | declared by Blurnie but not observed |
| AOD secure keys | mixed (0,1,2,0,0,0) | changed (2,1,0,0,0,0) | not agent-caused; not attributed |
| System blur/stroke settings | 1,1,1 | 1,1,1 | unchanged |
| Blurnie global side effects | null,null | null,null | installed v2.1 had no service.sh |

## Feature compatibility status

| Feature group | Status | Gate |
|---|---|---|
| RUI-VIS-001 diagnostics | Compatible for read-only | keep read-only |
| RUI-VIS-002..004 AOD controls | Unknown effect/safety | baseline+readback+visual+rollback test |
| RUI-VIS-005 anim tier | Key writable/readable; effect unproven | one-change test + reboot check |
| RUI-VIS-006..009 blur toggles | Resource paths exist; effect unproven | per-feature test + restart/rollback |
| RUI-VIS-010 SystemUI restart | Technically possible (TC path) | explicit confirmation only |
| RUI-VIS-011..018 boot props | A/B correlated; causal/effect unknown | isolate per-key tests |
| RUI-VIS-019..021 OEM-existing flags | Present in stock B | no-op/verify only |
| RUI-VIS-022..029 OEM delta flags | Missing in stock B / mixed risk | per-file delta + consumer proof |
| RUI-DSP-001..005 display | Mode list known (50/60/90/120.00001); write path unknown | API/mode policy proof |
| RUI-PRF-001..004 perf | No node/mechanism proof | node discovery + safety tests |
| RUI-PWR-001 GMS bg mgmt | No safe mechanism proof | notification/sync validation |

## Blockers
- No proof which A/B delta caused observed visual loss.
- No per-feature runtime/boot effect tests yet.
- No safe Layer 3 apply mechanism selected/proven.
- No Stellar node/mechanism proof on RMX3943.
