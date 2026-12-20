# RUI-Tweak - Proposed feature scope (Phase 1.2)

**Status:** historical Phase 1.2 proposal record. Owner scope/architecture decisions are now finalized in canonical docs (docs/FINAL_FEATURE_SCOPE.md, docs/UNIFIED_FEATURE_CATALOG.md, AGENTS.md). This file is supporting evidence only and must not override canonical decisions. No Phase 2 implementation was authorized by this proposal.

## Scope principles

- Primary target: RMX3943 / Android 16 / API 36 / `RMX3943_16.0.5.1310(EX01)` / kernel `5.15.197-android13-8-o-g8297879b45c5` / SELinux Enforcing. This is the primary test target, not the only future supported device.
- Diagnostics-first, write-later. No write feature is in scope until device evidence and rollback proof exist.
- No upstream installers/scripts/daemons/binaries. No Blurnie module/XML/prop payloads. No Stellar daemon/WebUI binary import. No TrueColorOS updater/ADB/accessibility pairing flow.
- No SELinux weakening, no thermal/battery safeguard bypass, no boot-time auto-apply, no hidden SystemUI restart/reboot.

## Proposed RUI-Tweak feature set

### Category A - Diagnostics (in scope for first approved implementation milestone)

| RUI Feature | Upstream origin | What it does | UI control | Dependencies / gates | Conflicts | Implementation strategy | Compatibility requirement |
|---|---|---|---|---|---|---|---|
| RUI-DIAG-DEVICE | TC-DEVICE-INFO | Show model/RMX/product, Android/API, Oplus ROM, firmware, patch, SELinux, kernel, ABI, RAM/swap, display modes/resolution/density/refresh | Read-only cards | Public Android APIs first; getprop only as read-only fallback | None | Reimplement cleanly; no marketing-name guessing from MT6835/MT6835T | Must match RMX3943 baseline fields; unknowns shown as unknown |
| RUI-DIAG-DISPLAY | New + TC device/display patterns | Show supported/active refresh modes, default peak config, observed settings (`peak_refresh_rate`, `min_refresh_rate`, `user_refresh_rate`, animation scales) with null=absent | Read-only cards + refresh button | Public display/settings read APIs where possible | None | Read-only snapshot; no writes | Must not coerce null to 0; no claim of active 120 FPS |
| RUI-DIAG-ROOT | TC-ROOT concept | Show KernelSU/root status: Not checked / Available / Denied / Granted / Timeout | Button: "Check root" | Explicit user action; KernelSU `su` only | None | Bounded UID check, no auto-probe on launch | Must handle denied/unavailable/timeout distinctly |
| RUI-DIAG-AOD | TC-AOD-STATUS | Read current AOD-related Secure keys and show raw/normalized status | Read-only table + refresh button | Explicit privileged read only after grant | OEM key absence | Read-only shell/API query with clear "not supported/absent/denied" states | RMX3943 key presence/effect not assumed |

### Category B - Safety core (required before any write feature)

| RUI Feature | Upstream origin | What it does | UI control | Dependencies / gates | Conflicts | Implementation strategy | Compatibility requirement |
|---|---|---|---|---|---|---|---|
| RUI-CORE-REGISTRY | New (informed by TC/BL conflicts) | Typed feature/resource registry (key, scope, type, allowed values, rollback rule) | Internal/no direct control | None | Prevents ad-hoc writes | Kotlin data model + validators | Resource must be RMX3943-verified before enabled |
| RUI-CORE-BACKUP | TC backup idea, rewritten | Capture baseline before first write (value / absent / null) | Internal + "View baseline" in diagnostics | Local storage | Existing external changes | Journaled JSON/DB in app-private storage | Must preserve exact prior state |
| RUI-CORE-APPLY | TC shell execution concept | Single allowlisted executor for read/write actions | Internal | User-approved action + root grant | Parallel writes | No shell concatenation from UI; per-command timeout/result | SELinux Enforcing preserved |
| RUI-CORE-ROLLBACK | New | Restore owned keys to baseline | Button: "Restore" per feature / "Restore all" | Baseline exists | External edits after apply | Reverse-order restore; report partial failure | No reset-all-settings behavior |
| RUI-CORE-CONFLICT | C01-C10 lessons | Block conflicting owners/duplicate keys/unknown external writers | Warning dialog / disabled control | Registry metadata | TC/BL overlaps | Static rules + runtime preflight | Must block on uncertainty |

### Category C - Candidate write features (DEFERRED pending owner approval + device proof)

| RUI Feature | Upstream origin | What it does | UI control | Dependencies / gates | Conflicts | Implementation strategy | Compatibility requirement |
|---|---|---|---|---|---|---|---|
| RUI-WRITE-CONTOUR | TC-CONTOUR | Toggle `Settings.System system_material_stroke_enable` with backup/restore | Toggle + "Apply"/"Restore" + restart note | RUI-CORE-*; RMX3943 proof; explicit root grant | SystemUI restart timing | One-key transaction: snapshot -> put -> read-back -> verify effect | Must confirm visible effect and clean restore on RMX3943 |
| RUI-WRITE-CC-BLUR | TC-GLASS-GAUSS + TC-LIVECC (merged) | Managed CC blur with one owner for `debug.systemui.gaussblur_level` and optional related System keys | Selector/toggle group (disabled until proven) | RUI-CORE-*; proof per key | C02 shared key, SystemUI restart | Refcounted resource claims; no dual-owner writes | Only keys with proven consumer + rollback on RMX3943 |
| RUI-WRITE-ANIM-TIER | TC-ANIM-LEVEL (merged with BL-PROP-ANIM) | Set `persist.sys.oplus.anim_level` to verified value set | Selector: Stock/1/2/3 (or verified subset) | RUI-CORE-*; root; reboot warning if needed | C01 exact collision | Runtime setprop only after baseline capture; no boot prop/module | Must prove actual effect and persistence/restore semantics |
| RUI-WRITE-AOD | TC-AOD-MASTER/MODE | Carefully scoped AOD control | Toggle + mode selector | RUI-CORE-*; key-by-key proof; battery warning | C06, OEM power policy | Per-key ownership and baseline; no zero-fill restore | Must not harm power behavior without explicit user choice |

### Category D - Explicitly out of scope (this project phase and by default)

| Area | Source | Reason |
|---|---|---|
| Blurnie module install/mount/prop/XML/system settings writes | BL-* | Boot mutation, OEM config masking, unrelated settings, GPL payload risk |
| Stellar daemon/profiles/governor/DVFS/charging/spoof/render/clean/install | ST-* except design refs | Opaque binaries, no proof, safety/stability risk |
| Wireless ADB pairing/accessibility automation | TC-ADB-PAIR, TC-ACCESSIBILITY | Sensitive, complex, not KernelSU-first |
| In-app updater | TC-UPDATE | Supply-chain/sideload risk |
| Auto reboot/SystemUI restart loops | TC-REBOOT, TC-SYSUI-RESTART auto use | Disruptive; manual explicit only if ever needed |
| Refresh-rate forcing | ST-REFRESH | No RMX3943 proof; policy/battery/thermal risk; null semantics must be respected |
| Any SELinux weakening / thermal bypass / charging bypass / spoofing | ST-SPOOF, ST-BYPASS-CHARGE, legacy scripts | Violates project safety constraints |

## Proposed UI structure (no implementation yet)

1. **Dashboard** - device summary, root status, quick diagnostics, warnings.
2. **Display** - read-only refresh/mode/settings info.
3. **AOD** - read-only status first; write controls hidden/disabled until approved.
4. **Visual/Animation** - deferred write candidates behind "Experimental/Unverified" gate.
5. **Recovery** - baseline log, restore per feature, restore all, export local diagnostic summary (no raw dumps).

## Selection gate for any write feature

A feature may move from DEFERRED to APPROVED only when all are true:

1. Owner explicitly approves the specific feature ID.
2. Resource/consumer identified on RMX3943 firmware.
3. Baseline captured (including absent/null).
4. Apply + read-back + observed effect recorded.
5. Rollback restores baseline.
6. No SELinux/policy/thermal/battery safeguard bypass.
7. Conflict owner defined in registry.

## Recommended owner decisions to make now

- Approve diagnostics-only scope (Category A + B)? 
- Approve any deferred write candidate for RMX3943 evidence testing? (recommended at most one: `RUI-WRITE-CONTOUR`)
- Keep Stellar/Blurnie imports excluded? (recommended yes)
- Keep updater/ADB/accessibility excluded? (recommended yes)

