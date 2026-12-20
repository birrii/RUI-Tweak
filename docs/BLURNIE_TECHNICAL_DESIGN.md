# RUI-Tweak — Blurnie Technical Design (Canonical)

**Status:** design only. No implementation. No upstream scripts copied/executed.

## 1. Objective
Preserve Blurnie-relevant visual capabilities (UVF-011..029) while replacing its unsafe implementation (whole-dir bind mount, blind system.prop, side-effect scripts) with a reversible, evidence-gated architecture.

## 2. A/B evidence driving design
- Config A (Blurnie active): bind mounts over `/my_product/etc/extension` and `/my_stock/etc/extension` (mountinfo proven), 5/1 visible files, prop values set.
- Config B (Blurnie disabled): no mounts, OEM stock 41/18 files visible; 7 prop values reverted/changed.
- Causal attribution: file/mount/prop layer differences are strongly Blurnie-correlated. Owner-observed visual loss is real but not mapped to a single resource.
- Installed v2.1 differs from repo v2.0 (no service.sh; valid app-features.xml). Repo payload must not be blindly copied.

## 3. Forbidden mechanisms
- Whole-directory OEM extension replacement/bind mount.
- Blind copy of Blurnie `system.prop`/XML payload.
- Running upstream install/uninstall/customize/post-fs-data/service scripts.
- Global settings side effects (UVF-030 excluded).
- Auto-apply on boot without validation.

## 4. Layer 1 — Runtime Visual Engine

**Responsibility:** runtime-only resources that can be applied/read back/rolled back without boot artifact.
- Owns: TC-derived controls (RUI-VIS-001..010) and any Blurnie capability proven runtime-safe.
- Inputs: user intent, compatibility gate, baseline snapshot, live readback.
- Outputs: requested/pending/verified-active/drifted state.
- Handles: Android Settings, debug/system properties with proven runtime semantics, manual SystemUI restart action.

Blurnie mapping:
- No Blurnie XML/boot prop is applied here unless proven runtime-equivalent and safe.
- `persist.sys.oplus.anim_level` stays here as runtime owner (merged RUI-VIS-005), not boot prop.

## 5. Layer 2 — Managed Boot Capability Profile

**Responsibility:** verified visual capabilities that genuinely require boot-time configuration.
- Mechanism: minimal RUI-managed module/profile containing only explicit, named keys/values selected by user and validated for build.
- No upstream `system.prop` copy; no duplicate `persist.sys.oplus.anim_level`; no service.sh.

Candidate keys (A/B correlated):
| Key | RUI | A | B | Default in profile | Gate |
|---|---|---:|---:|---|---|
| `ro.surface_flinger.supports_background_blur` | RUI-VIS-011 | 1 | empty | off until validated | effect test |
| `ro.surface_flinger.media_panel_bg_blur` | RUI-VIS-012 | 1 | empty | off | effect test |
| `ro.oplus.gaussianlevel` | RUI-VIS-013 | 3 | 1 | off | semantics/stock baseline test |
| `ro.oplus.animationlevel` | RUI-VIS-014 | 3 | empty | off | not equal to anim_level |
| `ro.launcher.blur.appLaunch` | RUI-VIS-015 | 0 | empty | off | semantics unknown |
| `ro.oplus.display.disable.volume_blur` | RUI-VIS-016 | 0 | 1 | off | coordinate with OEM XML |
| `disable_window_blurs` | RUI-VIS-017 | 1 | empty | off (high caution) | meaning conflict |
| `vendor.display.enable_rounded_corner` | RUI-VIS-018 | empty | empty | off | no observed effect |

Lifecycle: generate profile -> stage -> require reboot -> post-reboot verify readback + visual check -> mark active or rollback. OTA/build change invalidates profile until revalidated.

## 6. Layer 3 — OEM Extension Manager

**Responsibility:** validated OEM configuration changes that cannot be achieved by runtime/boot-prop layers.

### Preferred strategy: per-file delta merge from current firmware baseline
1. Capture stock baseline from Config-B-equivalent (no overlay): file list, hashes, parsed XML, build fingerprint.
2. Select only requested flags (per feature).
3. Generate merged XML per file (original + minimal delta). No whole-dir replacement.
4. Validate: XML well-formed, schema compatible, no duplicate conflicting declarations, no unrelated file removed.
5. Apply via narrowest reversible mechanism supported by root manager (implementation decision after evidence; not bind-mount whole dir).
6. Post-apply audit: only intended files changed.
7. Rollback: restore original baseline files.

### File targets (RMX3943 stock baseline)
| File (stock B) | Size (B) | Relevant flags |
|---|---:|---|
| `/my_product/etc/extension/com.oplus.oplus-feature.xml` | 4106 | stock has blockable/fluid/fluid_replace_ntf; missing wallpaper_animation/zoom_wallpaper |
| `/my_product/etc/extension/com.oplus.app-features.xml` | 2856 | missing launcher premium/vibration/gc/spring/disable-new-layout |
| `/my_stock/etc/extension/com.oplus.oplus-feature.xml` | 1979 | stock baseline preserve |
| `/my_stock/etc/extension/com.oplus.app-features.xml` | 16853 | preserve; do not mask |
| other 37+16 stock files | various | preserve untouched |

### Delta candidates
| RUI | Flag | Stock B | Action |
|---|---|---|---|
| RUI-VIS-019..021 | blockable/fluid/fluid_replace_ntf | present | no-op |
| RUI-VIS-022 | `oplus.software.wallpaper_animation` | absent | add delta if validated |
| RUI-VIS-023 | `oplus.software.zoom_wallpaper` | absent | add delta if validated |
| RUI-VIS-024 | `com.android.launcher.DEVICE_LEVEL_HIGH` | absent | add delta (single declaration) |
| RUI-VIS-025 | `com.android.launcher.NEW_RECENTS_VIBRATION` | absent | add delta |
| RUI-VIS-026 | `com.android.launcher.gc_when_user_present` | absent | research-gated delta |
| RUI-VIS-027 | `com.android.launcher.support_spring_animation_app_start` | absent | add delta |
| RUI-VIS-028 | `com.android.launcher.DISABLE_USE_NEW_LAYOUT` | absent | research-gated delta |
| RUI-VIS-029 | `com.android.launcher.widget.auto_add_search` | absent | deferred; separate file only if enabled |

## 7. Safety requirements
- Preserve unrelated OEM files/declarations.
- Detect active Blurnie overlay before apply; require conflict resolution.
- Detect OTA/config drift by build fingerprint + hash comparison.
- SELinux Enforcing preserved; no remounting system partitions read-write outside narrowly justified, validated, rollback-safe mechanism (none approved now).
- No thermal/security/battery safeguard bypass.

## 8. Open evidence gaps
- Which A/B delta caused owner-observed visual loss.
- Consumer semantics for VR-015..019.
- Correct mechanism for volume blur (prop vs OEM XML vs both).
- Safe per-file apply mechanism under KernelSU on RMX3943 without whole-dir mount.
- OTA behavior of extension paths/modules.
