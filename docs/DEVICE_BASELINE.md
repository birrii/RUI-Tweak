# RUI-Tweak - Verified target device baseline

**Status:** sanitized pre-Phase 2 baseline. This document records verified observations provided from ADB/device inspection and clearly labeled user-reported values. It is not a compatibility certification, not a factory-default snapshot, and not approval to implement or apply tweaks.

**Policy:** this is the **primary testing target**, not the only supported device. Do not hardcode these values into app logic. Future devices/builds require their own evidence.

## Evidence labels

- **Verified (ADB/device observation):** value reported as observed from device/ADB inspection.
- **User-reported:** provided by user; not independently re-verified in this workspace.
- **Inferred (limited):** derived only from verified fields; must not be treated as a product/feature guarantee.

Raw diagnostic dumps, logs, and captures must stay local under `diagnostics/` and must not be committed.

## Verified target device (ADB/user-confirmed baseline)

| Field | Value | Evidence |
|---|---|---|
| Marketing name | realme 14x 5G | User-reported |
| Manufacturer | realme | User-reported |
| Model | RMX3943 | User-reported / verified device identity |
| Device codename | RE6092 | User-reported / verified device identity |
| Product | RMX3943EEA | User-reported / verified device identity |
| Android version | 16 | Verified (ADB/device observation) |
| Android API level | 36 | Verified (ADB/device observation) |
| Oplus ROM version | V16.0.0 | Verified (ADB/device observation) |
| Firmware | RMX3943_16.0.5.1310(EX01) | Verified (ADB/device observation) |
| Security patch | 2026-11-01 | Verified (ADB/device observation) |
| Kernel | `5.15.197-android13-8-o-g8297879b45c5` | Verified (ADB/device observation) |
| Kernel config tag observed | SMP PREEMPT | Verified (ADB/device observation) |
| SELinux | Enforcing | Verified (ADB/device observation) |
| Root environment | KernelSU-based, pending application-level verification | User-reported; **not** verified by RUI-Tweak app/runtime checks |

## Hardware / platform observations

| Field | Value | Evidence | Notes |
|---|---|---|---|
| SoC model (reported) | MT6835 | Verified (ADB/device observation) | OEM/platform identifier as reported. |
| OEM CPU identifier | MT6835T | Verified (ADB/device observation) | Do **not** map to a commercial Dimensity name from this identifier alone. |
| CPU topology | 2 Cortex-A76 + 6 Cortex-A55 cores | Verified (ADB/device observation) | Topology observation only; no performance claim. |
| Primary ABI | `arm64-v8a` | Verified (ADB/device observation) | |
| Supported ABIs | `arm64-v8a`, `armeabi-v7a`, `armeabi` | Verified (ADB/device observation) | |
| RAM | approximately 8 GB | User-reported (approximate) | Not a precise sales/SKU guarantee. |
| Kernel-visible memory | 7825152 kB | Verified (ADB/device observation) | Kernel-visible memory is not the same as marketed RAM. |
| Swap capacity | 7864316 kB | Verified (ADB/device observation) | Presence/capacity does not imply a tuning target. |

## Display observations

| Field | Value | Evidence | Notes |
|---|---|---|---|
| Physical resolution | 720x1604 | Verified (ADB/device observation) | |
| Display density | 320 dpi | Verified (ADB/device observation) | |
| Supported physical refresh rates | 50, 60, 90, 120.00001 Hz | Verified (ADB/device observation) | Supported mode list observation; not a promise of app/game FPS. |
| ARR support | false | Verified (ADB/device observation) | |
| VRR support | false | Verified (ADB/device observation) | |
| Default display configuration peak refresh rate | 90 Hz | Verified (ADB/device observation) | Configuration observation; do not treat as factory default or immutable policy. |

## Observed Android settings (sanitized)

These values are point-in-time observations. They may be user-selected, OEM-default for this build, or policy-dependent. **Do not assume they represent untouched factory defaults.**

| Setting | Observed value | Evidence | Interpretation |
|---|---|---|---|
| `peak_refresh_rate` | `120.00001` | Verified (ADB/device observation) | Observed setting value only; does not itself prove active mode or 120 FPS. |
| `min_refresh_rate` | `null` | Verified (ADB/device observation) | **Absent value** (not zero). |
| `user_refresh_rate` | `null` | Verified (ADB/device observation) | **Absent value** (not zero). |
| `window_animation_scale` | `1.0` | Verified (ADB/device observation) | |
| `transition_animation_scale` | `1.0` | Verified (ADB/device observation) | |
| `animator_duration_scale` | `null` | Verified (ADB/device observation) | **Absent value** (not zero). |

## Interpretation constraints

- **Model/SKU:** RMX3943 / RE6092 / RMX3943EEA is the primary observed target identity. Do not assume RMX3940 behavior, firmware interchangeability, or regional equivalence.
- **Android/kernel mismatch is real:** Android 16 (API 36) is observed on an Android 13-derived kernel branch (`5.15.197-android13-8-...`). Feature/runtime assumptions must account for this.
- **SELinux:** Enforcing is observed and must be preserved. No design may weaken SELinux or other platform protections.
- **Root:** KernelSU-based environment is user-reported and pending application-level verification (manager presence, authorized `su`, effective UID check, and revocation behavior).
- **Refresh:** 120 Hz support exists in the observed mode list, but default config peak is 90 Hz and ARR/VRR are false. Do not force refresh settings, do not write assumed `min_refresh_rate`/`peak_refresh_rate` values, and do not bypass Battery Saver/thermal/OEM policy.
- **No factory-default claim:** observed settings can change by user action, OTA, OEM policy, or app state.

## Implications for Phase 2 (design gate only)

- Treat RMX3943 / RMX3943EEA / Android 16 / API 36 / firmware `RMX3943_16.0.5.1310(EX01)` as the first verification target.
- Device diagnostics should prefer public Android APIs; privileged/read-only checks require explicit user-authorized root and must be scoped.
- Any future write candidate must be validated on this exact build (or explicitly revalidated after OTA) with baseline capture, read-back, observed effect, and rollback proof.
- No application code, system modification, or Phase 2 implementation is approved by this baseline.
