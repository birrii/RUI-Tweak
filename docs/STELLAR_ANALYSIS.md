# RUI-Tweak - Stellar-Tweaks detailed analysis

**Status:** research-only, static evidence. No upstream scripts were executed. No Stellar binaries were run. No system modifications were made.

## Evidence boundary

| Evidence source | What it is | What it can support |
|---|---|---|
| Current Git `9a3aaf52af92e3e4378cd0b9f94ceafe8db90f23` (`references/Stellar-Tweaks`) | README, Apache-2.0 text, screenshots, placeholders only (`git ls-files` = 14 entries) | Marketing claims, screenshot-visible UI, license text, lack of tracked implementation source |
| V23.0 release ZIP (separately inspected earlier; SHA-256 matched release metadata as recorded in research) | Module wrapper scripts, `module.prop`, WebUI bundle, 9 language JSON files, ARM64/ARMv7 `stellar-daemon` binaries | Packaging/wrapper behavior, WebUI-visible controls/defaults/strings, daemon CLI surface from wrappers/UI, install/uninstall side effects. **Not** daemon algorithm proof. |
| Historical Git tags `19.0` (`a2eabf0`) and `9.0` (`fb3a713`) | Old module scripts/binaries/C source fragments | Historical behavior only. Not proof of current V23 daemon logic or defaults. |

**Hard rule:** do not speculate about unavailable V23 daemon source. When V23 evidence is only README/WebUI/wrapper, mark as claimed/UI-visible/wrapper-visible, not verified runtime behavior.

## 1. Component decomposition

### 1.1 User-facing features (WebUI/CLI/manager)

| Component | Evidence | Notes |
|---|---|---|
| Dashboard status (daemon state/PID/profile/version/manager/kernel/chipset/SDK) | README screenshots; V23 `webroot/index.html`/language strings | UI concept is useful. Data comes from daemon/CLI; accuracy not independently verified. |
| Profile selection (Gaming/Balanced/Powersaver) | README:42-49,85-92 | User-facing preset selector. Actual kernel/display actions are daemon-dependent. |
| Game/app list with per-app profile toggles | README:114-128 screenshots; V23 WebUI defaults include `enabled=false`, per-app objects | UI is separable. Effect depends on daemon/framework access. |
| Language/banner/settings/about/changelog | README:112-128; V23 `config.json`/WebUI strings | App-local UI behavior; low risk as design reference. |
| CLI `start/stats/clean tweaks/clean config/clean all` | README:144-160; V23 `uninstall.sh` calls `clean all` | Interface is visible; exact reset scope is not fully proven. |

### 1.2 Individual optimization mechanisms (claimed)

| Mechanism | Claim source | Evidence quality | Classification impact |
|---|---|---|---|
| Dynamic frame awareness / FEAS-like scaling | README:45-49 | Claimed only | EXCLUDE (no source/proof on target) |
| Cluster-aware thread affinity / core placement | README:47 | Claimed only | EXCLUDE (root scheduler risk, no source) |
| Cooperative idle snapping | README:48 | Claimed only | EXCLUDE |
| Per-profile CPU/GPU governor selection | README:55-56; V23 WebUI `cpu_governors`/`gpu_governors` empty defaults | UI-visible + claimed | EXCLUDE as Stellar import; concept may be rewritten only with device proof |
| Dynamic I/O scheduler selection | README:56; V23 WebUI `io_schedulers` | UI-visible + claimed | EXCLUDE |
| Advanced DVFS (global/app limits) | README:57; V23 WebUI `advanced_dvfs`, per-app `custom_dvfs` | UI-visible + claimed | EXCLUDE (hardware-specific, safety/thermal risk) |
| Bypass charging / fast charging / charging monitor | README:58-60; V23 WebUI `utility_tool` and per-app `bypass_charging` defaults false | UI-visible + claimed + release-note claim | EXCLUDE (battery/thermal/policy risk) |
| Refresh-rate control (vendor/forced/dynamic/per-app/battery-saver) | README:65-69; V23 WebUI `global_refreshrate` and language strings | UI-visible + claimed; wrapper has no source | OPTIONAL concept only; EXCLUDE Stellar implementation |
| Device spoofing / unlock FPS profiles | README:75; V23 WebUI `device_spoofed.apply_on_boot/model_id`; wrapper conditionally runs missing `spoof.sh` | Claimed/UI-visible; payload not in ZIP | EXCLUDE (identity spoofing/high risk) |
| Native toast notification | README:76; V23 `utility_tool.show_toast=false` | Claimed/UI-visible | OPTIONAL concept only; low value |
| GMS Doze / SurfaceFlinger toggle / kill logger | V23 WebUI keys default false | UI-visible only | EXCLUDE (opaque/system-impacting) |
| DND automation | README:90 context implies gaming profile; V23 per-app `features.dnd=false`; V23 notes claim Binder DND | Claimed/UI-visible | EXCLUDE (permission/state restore risk) |
| Game preloading | V23 per-app `game_preloader.enabled=false` | UI-visible only | EXCLUDE (RAM pressure, no proof) |
| Render scale / frame-rate unlock / renderer selection | V23 WebUI: `downscale`, `disable_frame_rate`, `rendering_app.hwui/engine` | UI-visible only | EXCLUDE (ROM/GPU risk; renderer can break UI/boot) |

### 1.3 Presets and configuration profiles

| Profile/preset | Evidence | Real nature |
|---|---|---|
| Gaming / Balanced / Powersaver | README table 85-92 | Bundled preset labels. No proof of exact nodes/values on RMX3943. |
| Per-app game profiles (`enabled`, level, features, dvfs, lock) | V23 WebUI objects | Preset/config carrier. Requires daemon interpretation. |
| AGS/DVFS config (`ags_enabled`, `dvfs_scaling`, intervals, worker_promotion) | V23 WebUI/config strings | Internal tuning knobs; no safe meaning without source. |

### 1.4 Device-specific behavior

| Behavior | Evidence | Device-specific risk |
|---|---|---|
| Vendor display controller (Xiaomi/Samsung/Transsion/BBK/Oplus/AOSP) | README:66 | Different vendors expose different nodes/services; RMX3943 path unknown. |
| Chipset-specific CPU/GPU/I/O paths (Snapdragon/MediaTek/Exynos/Unisoc) | README:33,136 | MT6835/Android 13-kernel branch behavior unverified. |
| `spoof.sh` hardware/model-specific payload | V23 `post-fs-data.sh` references file not present in ZIP | Missing payload means behavior cannot be audited. |
| Axeron vs root capability split | README:134-141 | Root path uses privileged controls; non-root is not equivalent and still not audited. |

### 1.5 Background services / daemon / lifecycle

| Component | Evidence | Assessment |
|---|---|---|
| `stellar-daemon` native binaries (ARM64/ARMv7) | V23 ZIP `libs/*/stellar-daemon` | Opaque executable. No source, no ABI/build manifest, no reproducibility proof. |
| `service.sh` waits for boot completed then runs `stellar-daemon start` | V23 wrapper | Persistent runtime orchestration; conflicts with RUI-Tweak no-daemon/no-boot-write policy. |
| `post-fs-data.sh` boot-count anti-bootloop and conditional `spoof.sh` | V23 wrapper | Boot-time logic exists but is not a safe rollback model; hardcoded root paths. |
| `action.sh` opens WebUI managers | V23 wrapper | Convenience only. |
| Axeron/KSU/APatch/Magisk install branches | V23 `customize.sh`, `module.prop` | Installer complexity and privilege-surface increase; not RUI-Tweak scope. |

### 1.6 Monitoring and diagnostics

| Feature | Evidence | Decision |
|---|---|---|
| Runtime stats / profile / daemon status | README:152-153, UI screenshots | KEEP as design reference for RUI-Tweak diagnostics UI; do not import Stellar daemon. |
| Bootloop counter/log | V23 `post-fs-data.sh` | REWRITE concept only if ever needed; current implementation is module-specific and insufficient. |
| `clean tweaks/config/all` recovery commands | README:155-159; V23 uninstall calls `clean all` | REWRITE concept (scoped, evidence-backed restore) only; do not import destructive cleanup semantics. |

### 1.7 Installation and maintenance mechanisms

| Mechanism | Evidence | Risk | Decision |
|---|---|---|---|
| Manager ZIP install (Magisk/KSU/APatch/Axeron) | V23 `customize.sh`, `update-binary` | High lifecycle/persistence risk | EXCLUDE |
| Config deletion on install/upgrade | V23 `customize.sh` | destructive state loss | EXCLUDE |
| `/data/adb/.config/stellar` and Axeron config paths | V23 wrapper | external persistent state | EXCLUDE |
| `uninstall.sh` broad global/secure settings reset by package names from dumpsys | V23 `uninstall.sh` | can alter unrelated system/app state | EXCLUDE (dangerous) |
| `bellavita.toast` install/uninstall side effect | V23 install/uninstall scripts | unrelated package mutation | EXCLUDE |
| Release updater metadata / online channels | `module.prop`, README links | supply-chain/update trust surface | EXCLUDE |

## 2. What can be independently reimplemented (only after device proof)

| Candidate | Reimplementable? | Preconditions |
|---|---:|---|
| Read-only diagnostics dashboard/cards | Yes | Use public Android APIs first; root only for explicit read-only checks with consent. |
| Stock refresh-mode observation/reporting | Yes | Read supported/active mode; no writes. |
| Single runtime setting with proven consumer/effect/rollback | Maybe | Must be identified on RMX3943 firmware, baseline-captured, reversible, no boot hook. |
| Per-app profile UI shell (local-only) | Yes | Only as local config; no daemon/system writes until proven mechanism exists. |
| Native toast / simple notifications | Yes | Low priority; not a tweak. |
| Kernel governor/DVFS/scheduler/charging/spoofing/daemon orchestration | No (safe/eligible form) | Missing source/proof and/or unacceptable risk for this project. |

## 3. Explicitly excluded mechanisms

- Daemon binaries and any opaque native payload.
- Boot scripts, bootloop counter as safety proof, auto-start services.
- Root manager installer/updater flow.
- Broad settings resets (`settings list ...` + reset loops), config nukes, package side effects.
- Device spoofing / identity/property spoofing.
- Bypass charging, forced fast charging, thermal-safeguard bypass claims.
- Kernel DVFS/frequency locks, scheduler/thread affinity hacks without source + device proof.
- Global renderer/SurfaceFlinger/logger/GMS-doze "optimization" toggles.
- Historical Hiyorix/Zeta destructive scripts and legacy profiles.

## 4. Target-device compatibility note (RMX3943)

- Primary target is RMX3943/Android 16/API 36 with Android 13-derived kernel and SELinux Enforcing.
- No Stellar claim is validated on this device/build.
- Refresh control must not assume 120 Hz active; observed mode list includes 120.00001 but default config peak is 90 and policy values may be null/absent.
- Any future candidate must pass: exact resource identity, baseline capture, apply, read-back, observed effect, rollback, reboot/power-state recheck.

## 5. Recommendation summary

**Do not import Stellar-Tweaks.** Use it only as a reference for UX ideas (dashboard/status cards/profile naming) and as a cautionary example for risky lifecycle/cleanup behavior. All real functionality must be independently implemented, scoped, and device-proven.
