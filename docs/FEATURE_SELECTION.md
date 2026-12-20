# RUI-Tweak - Feature selection (Phase 1.2)

**Status:** historical Phase 1.2 recommendation record. Owner decisions have since been finalized in canonical docs (docs/FINAL_FEATURE_SCOPE.md, docs/UNIFIED_FEATURE_CATALOG.md, AGENTS.md). This file is supporting evidence only and must not override canonical decisions. No implementation started.

## Decision legend

- **KEEP**: keep concept/behavior as reference or low-risk diagnostic; reimplement cleanly.
- **MERGE**: combine overlapping upstream concepts into one RUI-Tweak feature/resource owner.
- **REWRITE**: only after clean-room reimplementation with strict guardrails.
- **OPTIONAL**: low-priority, post-core, only with proof.
- **DEFER**: not now; needs evidence/design.
- **EXCLUDE**: do not ship.
- **UNVERIFIED**: evidence insufficient; cannot be selected for write-path.

## Per-feature recommendations

| Feature ID | Feature | Source | Category | Recommendation | Technical justification | Owner Decision |
|---|---|---|---|---|---|---|
| TC-AOD-MASTER | AOD master toggle | TrueColorOS | AOD | REWRITE | Real code exists but OFF writes zeros (not baseline restore) and touches 6 OEM keys. Needs baseline snapshot, per-key ownership, read-back vs observed effect. | PENDING |
| TC-AOD-MODE | Full/partial AOD mode | TrueColorOS | AOD | OPTIONAL | Narrower write than master; only acceptable if AOD master resource model is proven on RMX3943. | PENDING |
| TC-AOD-ALLDAY | All-day panoramic AOD | TrueColorOS | AOD | EXCLUDE | Battery/policy impact; no proven RMX3943 benefit; touches OEM key with weak rollback semantics. | PENDING |
| TC-AOD-STATUS | AOD status/readback | TrueColorOS | Diagnostics | KEEP | Read-only diagnostics pattern is useful. Reimplement without stale-cache overclaim. | PENDING |
| TC-ANIM-LEVEL | Animation/blur tier property | TrueColorOS | Animation | MERGE | Same key as Blurnie (`persist.sys.oplus.anim_level`). Must be single owner, root-gated, baseline-captured, no boot write. | PENDING |
| TC-ANIM-INSTANT | Instant apply anim | TrueColorOS | UX | EXCLUDE | Encourages accidental privileged writes. | PENDING |
| TC-REBOOT | Reboot device | TrueColorOS | Device action | EXCLUDE | Disruptive, no rollback; not needed for app flow. | PENDING |
| TC-GLASS-GAUSS | CC glass blur prop | TrueColorOS | Visual | MERGE | Shares `debug.systemui.gaussblur_level` with TC-LIVECC; needs refcounted resource owner and robust restore. | PENDING |
| TC-LIVECC | Live CC blur | TrueColorOS | Visual | REWRITE | Mixed System settings + shared debug prop. Good candidate only after RMX3943 proof and transaction model. | PENDING |
| TC-CONTOUR | Contour glow | TrueColorOS | Visual | REWRITE | Single System setting; easier to reason about than LiveCC but still OEM-unverified. | PENDING |
| TC-LIVEALERT | Live alert blur | TrueColorOS | Visual | OPTIONAL | Debug prop with limited evidence; lower priority. | PENDING |
| TC-SYSUI-RESTART | Restart SystemUI | TrueColorOS | Recovery action | REWRITE | Useful manual recovery action but disruptive. Must be explicit, user-confirmed, no auto-run. | PENDING |
| TC-ACCESS-MODE | Access mode selector | TrueColorOS | Privilege UX | REWRITE | RUI-Tweak is KernelSU-first; no auto backend roulette. | PENDING |
| TC-SHIZUKU | Shizuku backend | TrueColorOS | Privilege | DEFER | Not primary target; adds complexity. | PENDING |
| TC-ROOT | Root backend | TrueColorOS | Privilege | KEEP | Required for any privileged action; must be explicit, verified UID, revocable. | PENDING |
| TC-ADB-PAIR | Wireless ADB pairing/connect | TrueColorOS | Privilege bootstrap | EXCLUDE | Complex, sensitive, not KernelSU-first, large attack surface. | PENDING |
| TC-ACCESSIBILITY | Accessibility pairing helper | TrueColorOS | Privilege bootstrap | EXCLUDE | Reads UI tree / sensitive flow; unnecessary. | PENDING |
| TC-AUTO-REFRESH | Auto refresh on open | TrueColorOS | UX | REWRITE | Avoid hidden probes/root checks on launch. Make explicit/manual. | PENDING |
| TC-UI-THEME | Theme/Monet | TrueColorOS | App UI | OPTIONAL | Cosmetic; not core. | PENDING |
| TC-UI-BLUR | In-app blur/liquid glass | TrueColorOS | App UI | EXCLUDE | Cosmetic/perf cost; distracts from core safety. | PENDING |
| TC-DEVICE-INFO | Device diagnostics | TrueColorOS | Diagnostics | KEEP | Core value for RMX3943 baseline and support. Use public APIs first. | PENDING |
| TC-UPDATE | In-app updater | TrueColorOS | Maintenance | EXCLUDE | Supply-chain/sideload surface; not needed for Phase 2. | PENDING |
| BL-INSTALL-MMT | MMT installer lifecycle | Blurnie | Installer | EXCLUDE | Module installer irrelevant; GPL and broken Git path in pinned checkout. | PENDING |
| BL-POSTFS-MOUNT | Bind-mount OEM extension dirs | Blurnie | Boot/system | EXCLUDE | Masks whole OEM dirs; boot/SELinux risk; no runtime rollback. | PENDING |
| BL-PROP-ANIM | anim_level prop (1 then 2) | Blurnie | Animation | EXCLUDE | Conflicts with itself and TC; boot-time property injection. | PENDING |
| BL-PROP-BLUR-CORE | SF blur props | Blurnie | Visual | EXCLUDE | Boot props, no proof, possible perf regressions. | PENDING |
| BL-PROP-GAUSS | Gaussian/level props | Blurnie | Visual | EXCLUDE | Vendor-specific opaque props. | PENDING |
| BL-PROP-LAUNCHER | Launcher blur prop | Blurnie | Launcher | EXCLUDE | Unknown effect; may disable blur. | PENDING |
| BL-PROP-ROUND-CORNER | Rounded corner/volume blur props | Blurnie | Visual | EXCLUDE | Cosmetic; no evidence. | PENDING |
| BL-PROP-WINDOW-BLUR-DISABLE | `disable_window_blurs=1` | Blurnie | Visual | EXCLUDE | Contradictory/unproven; may disable blur. | PENDING |
| BL-XML-BLOCKABLE-ANIM | blockable animation flag | Blurnie | OEM feature flag | EXCLUDE | OEM XML mount hack; no RMX3943 proof. | PENDING |
| BL-XML-FLUID-ENTRY | fluid entry flag | Blurnie | OEM feature flag | EXCLUDE | Duplicate/masked config; unproven. | PENDING |
| BL-XML-FLUID-NTF | fluid replace ntf flag | Blurnie | OEM feature flag | EXCLUDE | Unrelated/unproven. | PENDING |
| BL-XML-WALLPAPER-ANIM | wallpaper animation flag | Blurnie | OEM feature flag | EXCLUDE | Cosmetic/unproven. | PENDING |
| BL-XML-ZOOM-WALLPAPER | zoom wallpaper flag | Blurnie | OEM feature flag | EXCLUDE | Cosmetic/unproven. | PENDING |
| BL-XML-LAUNCHER-HIGH | launcher DEVICE_LEVEL_HIGH | Blurnie | OEM spoof flag | EXCLUDE | Device-level spoof; risky and opaque. | PENDING |
| BL-XML-RECENTS-VIB | new recents vibration | Blurnie | Haptics | EXCLUDE | Unrelated to blur/target goals. | PENDING |
| BL-XML-GC-USER-PRESENT | launcher GC flag | Blurnie | Performance claim | EXCLUDE | Junk perf claim; malformed aggregate XML. | PENDING |
| BL-XML-SPRING-APP-START | spring animation start | Blurnie | Animation | EXCLUDE | Cosmetic, unproven. | PENDING |
| BL-XML-DISABLE-NEW-LAYOUT | disable new layout | Blurnie | Launcher layout | EXCLUDE | Regressive/unproven. | PENDING |
| BL-XML-AUTO-SEARCH | auto add search widget | Blurnie | Launcher side effect | EXCLUDE | Unrelated and annoying. | PENDING |
| BL-SVC-LOCALE-OPTIN | global locale opt-in write | Blurnie | Side effect | EXCLUDE | Unrelated global setting, no restore. | PENDING |
| BL-SVC-BT-LEAUDIO | BT LE audio contact sharing write | Blurnie | Side effect | EXCLUDE | Unrelated/privacy-adjacent setting, no restore. | PENDING |
| BL-UNINSTALL | partial uninstall | Blurnie | Lifecycle | EXCLUDE | Not real rollback. | PENDING |
| ST-UI-DASH | Dashboard/status UI | Stellar-Tweaks | Diagnostics UI | KEEP | Design reference only (status cards/layout). No daemon/binary import. | PENDING |
| ST-UI-PROFILES | Profile selector | Stellar-Tweaks | Preset UX | EXCLUDE | Preset hides dangerous/opaque actions. | PENDING |
| ST-UI-APPLIST | Per-app profiles | Stellar-Tweaks | App profiling | DEFER | Useful later only as local-only metadata; no system actions. | PENDING |
| ST-DAEMON | Native daemon | Stellar-Tweaks | Core runtime | EXCLUDE | Opaque binary, no source/provenance, persistent privileged behavior. | PENDING |
| ST-FEAS | Frame-aware scaling | Stellar-Tweaks | Performance | EXCLUDE | Claimed only, no source/proof. | PENDING |
| ST-AFFINITY | Thread affinity | Stellar-Tweaks | Performance | EXCLUDE | Scheduler manipulation risk, no proof. | PENDING |
| ST-IDLE-SNAP | Idle snapping | Stellar-Tweaks | Power | EXCLUDE | Claimed only. | PENDING |
| ST-CPU-GOV | CPU governor profiles | Stellar-Tweaks | Performance | EXCLUDE | Kernel-node control; device-specific and risky. | PENDING |
| ST-GPU-GOV | GPU governor profiles | Stellar-Tweaks | Performance | EXCLUDE | GPU node control; unverified. | PENDING |
| ST-IO-SCHED | IO scheduler profiles | Stellar-Tweaks | Performance | EXCLUDE | Low-value/high-variance tweak. | PENDING |
| ST-DVFS | Advanced DVFS | Stellar-Tweaks | Performance/power | EXCLUDE | Can harm stability/battery/thermals; no source. | PENDING |
| ST-BYPASS-CHARGE | Bypass/fast charging | Stellar-Tweaks | Power | EXCLUDE | Battery/thermal safety risk. | PENDING |
| ST-REFRESH | Refresh rate forcing/dynamic | Stellar-Tweaks | Display | DEFER | Concept only for research. No forced write in RUI-Tweak v1. | PENDING |
| ST-SPOOF | Device spoofing | Stellar-Tweaks | Spoofing | EXCLUDE | Identity spoofing, missing payload, high risk. | PENDING |
| ST-TOAST | Optimization toast | Stellar-Tweaks | UX | DEFER | Low value; not core. | PENDING |
| ST-DND | Auto DND | Stellar-Tweaks | Notification policy | EXCLUDE | Permission/state restore risk. | PENDING |
| ST-PRELOAD | Game preloading | Stellar-Tweaks | Memory | EXCLUDE | RAM pressure; no proof. | PENDING |
| ST-RENDER | Render scale/renderer/FPS unlock | Stellar-Tweaks | Rendering | EXCLUDE | Can break visuals/boot; opaque. | PENDING |
| ST-CLEAN | Clean commands | Stellar-Tweaks | Maintenance | EXCLUDE | Destructive/overbroad semantics in real wrapper. | PENDING |
| ST-INSTALL | Module/Axeron install | Stellar-Tweaks | Lifecycle | EXCLUDE | Persistent privileged install flow; not app scope. | PENDING |
| ST-UNINSTALL-RESET | Broad settings reset uninstall | Stellar-Tweaks | Lifecycle | EXCLUDE | Dangerous unrelated settings reset. | PENDING |
| ST-HIST-PROFILES | Legacy profiles | Stellar-Tweaks | Historical | EXCLUDE | Historical only; not evidence for V23. | PENDING |
| ST-HIST-ZETA | Legacy ZetaTweak | Stellar-Tweaks | Historical | EXCLUDE | Destructive. | PENDING |
| ST-HIST-HIYORIX | Legacy Hiyorix | Stellar-Tweaks | Historical | EXCLUDE | Obsolete risky junk. | PENDING |

## Unified TrueColorOS + Blurnie proposal (no concatenation)

| Unified feature | Upstream sources | Decision | Notes |
|---|---|---|---|
| AOD status (read-only) | TC-AOD-STATUS | KEEP | Read keys only; no writes. |
| AOD control (write) | TC-AOD-MASTER/MODE/ALLDAY | DEFER/REWRITE | Only after RMX3943 key map + baseline/rollback proof. |
| Animation tier (single owner) | TC-ANIM-LEVEL + BL-PROP-ANIM | MERGE | One resource owner for `persist.sys.oplus.anim_level`; no Blurnie prop file, no boot apply. |
| CC blur resource owner | TC-GLASS-GAUSS + TC-LIVECC shared prop | MERGE | One owner for `debug.systemui.gaussblur_level` with claim counting. |
| Live CC blur settings | TC-LIVECC | REWRITE | Separate from prop owner; strict backup/restore transaction. |
| Contour glow | TC-CONTOUR | REWRITE | Single System setting candidate. |
| Live alert blur | TC-LIVEALERT | OPTIONAL | Lower priority debug prop. |
| OEM extension/property bundle | All BL-* | EXCLUDE | No module mounts, no prop injection, no OEM XML overlays. |

## Recommended implementation order (after owner approval)

1. Diagnostics/read-only device baseline (no root writes).
2. KernelSU explicit authorization + read-only privileged checks.
3. Registry/conflict/backup/rollback engine.
4. One reversible runtime candidate on RMX3943 (if proven): Contour glow **or** single-key CC blur setting, not both.
5. Animation tier only after consumer/effect/rollback proof.

No feature is approved by this document.

