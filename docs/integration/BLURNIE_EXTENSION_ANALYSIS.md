# RUI-Tweak - Blurnie OEM extension analysis

**Scope:** static inspection of `references/Blurnie/my_product/etc/extension/` and `references/Blurnie/my_stock/etc/extension/`, plus read-only ADB visibility check on RMX3943. No mounts, no device modification.

## 1. Complete directory trees

### `references/Blurnie/my_product/etc/extension/`
```text
com.oplus.app-features.xml
com.oplus.oplus-feature.xml
feature_com.android.launcher.widget.auto_add_search.xml
feature_com.android.launcher_new_recents_vibration.xml
feature_com.android.launcher_premium.xml
```

### `references/Blurnie/my_stock/etc/extension/`
```text
com.oplus.oplus-feature.xml
```

## 2. Full contents of relevant XML files

### `my_product/etc/extension/com.oplus.oplus-feature.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<oplus-config>
	<oplus-feature name="oplus.software.support_blockable_animation"/>
	<oplus-feature name="oplus.software.support_fluid_entry"/>
	<oplus-feature name="oplus.software.fluid_replace_ntf"/>
	<oplus-feature name="oplus.software.wallpaper_animation"/>
	<oplus-feature name="oplus.software.zoom_wallpaper"/>
</oplus-config>
```

### `my_product/etc/extension/com.oplus.app-features.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<extend_features>
	<app_feature name="com.android.launcher.DEVICE_LEVEL_HIGH"/>
	<app_feature name="com.android.launcher.NEW_RECENTS_VIBRATION"/>
	<app_feature name="com.android.launcher.gc_when_user_present" args="boolean:true"/>
	<app_feature name="com.android.launcher.support_spring_animation_app_start" args="boolean:true"/>
	<app_feature name="com.android.launcher.DISABLE_USE_NEW_LAYOUT"/>
</extend_features>
<
```
Note: file ends with a stray `<` after closing root (malformed).

### `my_product/etc/extension/feature_com.android.launcher_premium.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<extend_features>
    <!-- tianjicun@APP.Launcher, , 2024/07/12, premium feature -->
    <app_feature name="com.android.launcher.DEVICE_LEVEL_HIGH" />
</extend_features>
```

### `my_product/etc/extension/feature_com.android.launcher_new_recents_vibration.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>

<extend_features>
    <!-- apply new vibration when we going to recents -->
    <app_feature name="com.android.launcher.NEW_RECENTS_VIBRATION" />
</extend_features>
```

### `my_product/etc/extension/feature_com.android.launcher.widget.auto_add_search.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<extend_features>
    <!-- YiLi@Apps.Launcher, 2024/07/12: Add feature for auto add search widget. -->
    <app_feature name="com.android.launcher.widget.auto_add_search" />
</extend_features>
```

### `my_stock/etc/extension/com.oplus.oplus-feature.xml`
```xml
<?xml version="1.0" encoding="UTF-8"?>
<oplus-config>
	<oplus-feature name="oplus.software.support_fluid_entry"/>
	<oplus-feature name="oplus.software.fluid_replace_ntf"/>
	<oplus-feature name="oplus.software.support_fluid_entry"/>
</oplus-config>

```

## 3. XML parsing / validation results

| File | Bytes | Parse result |
|---|---:|---|
| `my_product/etc/extension/com.oplus.oplus-feature.xml` | 371 | WELL_FORMED |
| `my_product/etc/extension/com.oplus.app-features.xml` | 456 | **MALFORMED**: `unclosed token: line 9, column 0` (stray `<`) |
| `my_product/etc/extension/feature_com.android.launcher_premium.xml` | 208 | WELL_FORMED |
| `my_product/etc/extension/feature_com.android.launcher_new_recents_vibration.xml` | 205 | WELL_FORMED |
| `my_product/etc/extension/feature_com.android.launcher.widget.auto_add_search.xml` | 231 | WELL_FORMED |
| `my_stock/etc/extension/com.oplus.oplus-feature.xml` | 249 | WELL_FORMED |

Malformed XML preserved as evidence; not corrected.

## 4. Declared OEM feature flags (exhaustive)

| Flag | File | Kind | Intended purpose (name/comment inferred) | Evidence supporting intended behavior | Notes |
|---|---|---|---|---|---|
| `oplus.software.support_blockable_animation` | product `com.oplus.oplus-feature.xml` | `oplus-feature` | Allow/blockable animation support | Name only. No code in Blurnie/TC consumes it. | UNVERIFIED. |
| `oplus.software.support_fluid_entry` | product and stock `com.oplus.oplus-feature.xml` (stock twice) | `oplus-feature` | Fluid entry animation/transition | Name only. | Duplicate in stock; cross-dir duplicate. UNVERIFIED. |
| `oplus.software.fluid_replace_ntf` | product and stock `com.oplus.oplus-feature.xml` | `oplus-feature` | Fluid notification replacement | Name only. | Duplicate across dirs. UNVERIFIED. |
| `oplus.software.wallpaper_animation` | product `com.oplus.oplus-feature.xml` | `oplus-feature` | Wallpaper animation | Name only. | UNVERIFIED. |
| `oplus.software.zoom_wallpaper` | product `com.oplus.oplus-feature.xml` | `oplus-feature` | Zoom wallpaper effect | Name only. | UNVERIFIED. |
| `com.android.launcher.DEVICE_LEVEL_HIGH` | product `com.oplus.app-features.xml`; `feature_com.android.launcher_premium.xml` | `app_feature` | Mark launcher/device as high-end/premium tier | Name + comment "premium feature". | Device-level spoof risk; duplicate declaration. UNVERIFIED. |
| `com.android.launcher.NEW_RECENTS_VIBRATION` | product `com.oplus.app-features.xml`; `feature_com.android.launcher_new_recents_vibration.xml` | `app_feature` | New vibration on recents | Name + comment. | Duplicate declaration. UNVERIFIED. |
| `com.android.launcher.gc_when_user_present` | product `com.oplus.app-features.xml` | `app_feature` | Launcher GC when user present | Name + `args="boolean:true"`. | "Performance" claim not evidenced. UNVERIFIED. |
| `com.android.launcher.support_spring_animation_app_start` | product `com.oplus.app-features.xml` | `app_feature` | Spring animation on app start | Name + boolean arg. | UNVERIFIED. |
| `com.android.launcher.DISABLE_USE_NEW_LAYOUT` | product `com.oplus.app-features.xml` | `app_feature` | Disable new launcher layout | Name only. | Regressive/compat risk. UNVERIFIED. |
| `com.android.launcher.widget.auto_add_search` | `feature_com.android.launcher.widget.auto_add_search.xml` | `app_feature` | Auto add search widget | Name + comment. | Unrelated side effect. UNVERIFIED. |

## 5. Duplicate / conflicting declarations

- `support_fluid_entry`: declared 1x in product + 2x in stock (exact duplicate in same stock file).
- `fluid_replace_ntf`: declared 1x in product + 1x in stock.
- `com.android.launcher.DEVICE_LEVEL_HIGH`: declared in aggregate app-features and premium file.
- `com.android.launcher.NEW_RECENTS_VIBRATION`: declared in aggregate app-features and vibration file.
- Aggregate `com.oplus.app-features.xml` also malformed (stray `<`) - parsing behavior on OEM stack unknown.

## 6. Overlap with TrueColorOS properties

No direct key overlap (TC uses Secure/System settings + system properties; Blurnie extension uses OEM feature XML files). Potential semantic overlap only:

| Blurnie flag/prop | TC feature/property | Relationship |
|---|---|---|
| `support_blockable_animation`, `support_fluid_entry`, spring animation | TC `persist.sys.oplus.anim_level`, TC blur toggles | SEMANTIC OVERLAP (unproven) - animation/blur feel, different mechanism. |
| OEM blur props in `system.prop` (`ro.surface_flinger.*`, `ro.oplus.gaussianlevel`, `disable_window_blurs`) | TC `debug.systemui.gaussblur_level` / `system_material_blur_enable` | SEMANTIC OVERLAP (unproven) - different layers (SurfaceFlinger/vendor prop vs SystemUI debug/System setting). |

## 7. Bind-mount lifecycle (source analysis)

Source: `post-fs-data.sh` lines 4-6.

```sh
MODDIR=${0%/*}
mount --bind $MODDIR/my_product/etc/extension/ /my_product/etc/extension/
mount --bind $MODDIR/my_stock/etc/extension/ /my_stock/etc/extension
```

- **Timing:** post-fs-data (early boot stage in Magisk/KSU module lifecycle). Runs before normal app/runtime user interaction.
- **Coverage:** entire directories `/my_product/etc/extension/` and `/my_stock/etc/extension/` (not per-file merge).
- **Masking risk:** yes. Any OEM file in those dirs not present in module is hidden from consumers after mount.
- **Persistence:** mount itself is boot-time; effect repeats each boot while module active. Not a permanent file edit to partition content.
- **Failure handling:** none. No exit-code checks, no fallback, no cleanup, no logging.
- **Unmount on failure:** none.
- **Uninstall behavior:** `uninstall.sh` removes tracked files only (`$INFO` manifest logic). It does not unmount live mounts and does not restore OEM config. Actual mount removal depends on reboot/module disable.
- **Boot dependency:** Magisk/KSU module execution + mount capability + target paths existing.

## 8. Firmware-specific assumptions

- Assumes Oplus/ColorOS/realme UI extension directories exist at `/my_product/etc/extension` and `/my_stock/etc/extension`.
- Assumes OEM launcher/framework reads these exact feature names.
- Assumes bind-mount over whole directory is safe on target firmware.
- No ROM version/API/device checks in code (`customize.sh` has commented MINAPI/MAXAPI).

## 9. RMX3943 observation (read-only)

- Both target directories exist and are readable via ADB without root.
- Observed file names match Blurnie set exactly (5 in my_product, 1 in my_stock).
- Observed XML contents for the compared files are byte-identical to Blurnie copies (same lengths/parsed content).
- `dumpsys`/`/proc/mounts` shows both extension directories mounted from `/dev/block/dm-76` (same underlying device, f2fs). No evidence of Blurnie bind-mount source path. This is **not** proof of factory-original content and **not** proof Blurnie mount is active.
- Because files are identical to Blurnie payload, origin is UNKNOWN: could be stock for this ROM, could be previously modified, could be Blurnie-applied by other means. No provenance evidence.
