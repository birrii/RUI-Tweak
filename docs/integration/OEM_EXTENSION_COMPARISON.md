# RUI-Tweak - OEM extension comparison (RMX3943)

**Date:** 2026-12-20 (updated with live Config A verification)  
**Method:** read-only, non-privileged ADB inspection (`ls/cat/find`, `sha256sum`, `/proc/self/mountinfo`, `/proc/1/mountinfo`). Explicitly authorized `su` used only for read-only module-file hash/list/cat. No writes, no remount, no mount changes, no module disable/enable.

## 0. Live environment (Config A)

- **Owner-confirmed:** Blurnie enabled + TrueColorOS active (modified device baseline, not factory).
- **Device:** RMX3943 / RMX3943EEA / RE6092, Android 16 (API 36), `RMX3943_16.0.5.1310(EX01)`, Oplus `V16.0.0`.
- **SELinux:** Enforcing. ADB shell: `uid=2000(shell)`. Root available (KernelSU, `u:r:ksu:s0`) but used read-only only.

## 1. Access status

| Path | Accessible via non-privileged ADB? | Evidence |
|---|---|---|
| `/my_product/etc/extension/` | Yes (read/list/cat/hash) | `ls -la` returned 5 XML files |
| `/my_stock/etc/extension/` | Yes (read/list/cat/hash) | `ls -la` returned 1 XML file |
| `/data/adb/modules/Blurnie/...` | No as shell; yes read-only via authorized `su` | module prop/files hashes inspected |

No privilege escalation beyond read-only `su -c` for diagnostics. No permission/mount/SELinux changes.

## 2. Mount verification (corrected)

**Previous conclusion was incomplete:** `/proc/mounts` showed `/dev/block/dm-76` as source and looked like a normal block mount. `/proc/self/mountinfo` and `/proc/1/mountinfo` reveal bind-mount roots.

| Target | mountinfo root | Source FS/device | Evidence |
|---|---|---|---|
| `/my_product/etc/extension` | `/adb/modules/Blurnie/my_product/etc/extension` | `f2fs /dev/block/dm-76` | present in `/proc/self/mountinfo` and `/proc/1/mountinfo` |
| `/my_stock/etc/extension` | `/adb/modules/Blurnie/my_stock/etc/extension` | `f2fs /dev/block/dm-76` | present in `/proc/self/mountinfo` and `/proc/1/mountinfo` |

**Conclusion:** both OEM extension directories are actively bind-mounted from the installed Blurnie module. This is verified. Do **not** conclude "no bind mount" from `/proc/mounts` source alone.

## 3. Installed Blurnie module (read-only)

- Path: `/data/adb/modules/Blurnie` (enabled; no `disable`/`remove`/`skip_mount` files).
- `module.prop`: `id=Blurnie`, `version=v2.1`, `versionCode=2001`, `author=KartreXofficial | TG-@KartrexOfficial`.
- Present: `LICENSE`, `module.prop`, `post-fs-data.sh`, `system.prop`, `uninstall.sh`, `update.json`, `my_product/etc/extension/*`, `my_stock/etc/extension/*`.
- **No `service.sh`** in installed module (important: reference repo has `service.sh` side effects; installed v2.1 does not).
- `post-fs-data.sh` performs bind mounts for both extension dirs (no checks/rollback). `system.prop` contains duplicate `persist.sys.oplus.anim_level=1` then `=2`.

## 4. Observed directory inventories (device / mounted view)

### `/my_product/etc/extension/`
- `com.oplus.app-features.xml` (455 bytes)
- `com.oplus.oplus-feature.xml` (371 bytes)
- `feature_com.android.launcher.widget.auto_add_search.xml` (231 bytes)
- `feature_com.android.launcher_new_recents_vibration.xml` (205 bytes)
- `feature_com.android.launcher_premium.xml` (208 bytes)

### `/my_stock/etc/extension/`
- `com.oplus.oplus-feature.xml` (249 bytes)

## 5. Hash/content comparison

| File | Local ref `references/Blurnie` (9fc35d2, v2.0 tree) | Installed Blurnie v2.1 module | Visible mounted path (Config A) | Result |
|---|---:|---:|---:|---|
| `my_product/com.oplus.oplus-feature.xml` | 371 B, sha256 `8a933dc5...` | 371 B, same sha256 | 371 B, same sha256 | IDENTICAL (all three) |
| `my_product/com.oplus.app-features.xml` | 456 B, sha256 `89bf1dbf...` (**malformed trailing `<`**) | 455 B, sha256 `ed59777f...` (valid XML) | 455 B, same sha256 | **Module/device identical; local ref differs (malformed).** |
| `my_product/feature_com.android.launcher_premium.xml` | 208 B, `3dc68cd4...` | 208 B, same | 208 B, same | IDENTICAL |
| `my_product/feature_com.android.launcher_new_recents_vibration.xml` | 205 B, `7f80fb0f...` | 205 B, same | 205 B, same | IDENTICAL |
| `my_product/feature_com.android.launcher.widget.auto_add_search.xml` | 231 B, `2bdc2f87...` | 231 B, same | 231 B, same | IDENTICAL |
| `my_stock/com.oplus.oplus-feature.xml` | 249 B, `4acbddec...` | 249 B, same | 249 B, same | IDENTICAL |

## 6. Provenance

| Item | Classification | Reason |
|---|---|---|
| Visible extension files in Config A | **Currently observed = installed Blurnie v2.1 module content** | mountinfo root + SHA256 match to module files. |
| Local `references/Blurnie` tree | **Different artifact (older/malformed app-features.xml)** | v2.0/33 metadata and malformed app-features.xml; installed is v2.1/2001 with valid app-features.xml. |
| Underlying firmware extension files | **Unknown / masked** | Hidden behind active bind mount; not read. |
| Factory original | **Unknown** | No factory image/checksum/provenance log. |
| "Blurnie active" | **Verified** | module enabled, mountinfo bind roots, hashes match. |

## 7. Config B (owner-confirmed: Blurnie disabled, TrueColorOS active)

Collected read-only with same method. Device reconnected; SELinux still Enforcing.

- Blurnie module: `disable` flag present; module dir not visible in this state.
- No mountinfo entries containing `extension` (self or pid 1). No `/proc/mounts` extension entries.
- TrueColorOS still installed (`com.true.coloros` 1.2.1).

| Path | Config A (Blurnie active) | Config B (Blurnie disabled) |
|---|---|---|
| `/my_product/etc/extension` mount | bind-mounted from Blurnie module | no overlay (stock/OEM visible) |
| `/my_stock/etc/extension` mount | bind-mounted from Blurnie module | no overlay |
| `/my_product/etc/extension` files | 5 files (Blurnie payload view) | 41 files (OEM stock view) |
| `/my_stock/etc/extension` files | 1 file (Blurnie payload view) | 18 files (OEM stock view) |
| `my_product/com.oplus.oplus-feature.xml` | 371 B, sha256 `8a933dc5...` (Blurnie-minimal) | 4106 B, sha256 `7dc8e79b...` (OEM) |
| `my_product/com.oplus.app-features.xml` | 455 B, sha256 `ed59777f...` (Blurnie-like, valid) | 2856 B, sha256 `3b4aca48...` (OEM) |
| `my_stock/com.oplus.oplus-feature.xml` | 249 B, sha256 `4acbddec...` (Blurnie-minimal duplicate) | 1979 B, sha256 `5eede0a0...` (OEM) |
| Blurnie-only files visible in A | premium/vibration/auto_add_search launcher XMLs | absent (masked by A overlay; not present in OEM view) |
| OEM-only files visible in B | hidden by overlay | README, feature_aod.xml, feature_com.android.launcher/systemui/athena/uxdesign/sys_osense_* etc. |

**Attribution:** extension/mount/file differences are directly attributable to Blurnie disabled (verified). Underlying OEM files were masked in Config A, not deleted.

## 8. Evidence gaps

- Config C (both inactive) not collected.
- No proof which process consumed these XMLs after boot in either config.
- AOD secure settings changed between A/B observations; not agent-caused, but not attributable without controlled isolation.

## 9. Operational note

Config C still requires owner manual action. Do not assume disabling module/closing TC restores persistent properties/settings.
