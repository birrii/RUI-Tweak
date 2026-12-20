# RUI-Tweak — Testing Strategy (Canonical)

**Status:** design only. No device modifications performed by this document.

## 1. Principles
- Evidence before enablement. No feature marked ready without readback + effect verification + rollback proof on target build.
- One change at a time for causal attribution.
- Test fake executor first, then real authorized device.
- Never bypass SELinux/thermal/security safeguards.

## 2. Test environments
| Env | Purpose |
|---|---|
| JVM/unit tests + fake executor/store | planning, conflict resolution, journaling, rollback logic |
| Emulator | UI/navigation/root-free diagnostics |
| RMX3943 primary target (authorized) | real compatibility/behavior |
| Other Realme/Oplus devices (future) | regression/compatibility matrix |

## 3. Mandatory gates per feature
1. Compatibility gate (device/build/SELinux/root/resource presence).
2. Baseline snapshot (absent/null/empty/value).
3. Apply + readback.
4. Effect verification (separate from readback).
5. Rollback verification.
6. Reboot/restart persistence check where relevant.
7. External drift/conflict check.

## 4. Phase tests

### Phase 2 - Foundation
- Root-free diagnostics screens load.
- Root states: NotRequested/Unavailable/Denied/Granted/Timeout.
- No privileged command runs before explicit action.

### Phase 3 - Infrastructure
- Registry resolves all canonical IDs.
- Owner conflict detection (VR-001/VR-002 shared claims).
- Journal survives process death simulation.
- Rollback reverses partial plan.
- Drift detection blocks blind overwrite.

### Phase 4A - Runtime visual (RUI-VIS-001..010)
- AOD: snapshot 6 keys; apply; readback; disable restores baseline (not zeros); verify `Setting_AodUserEnergySavingSet` restored.
- Anim tier: set 1/2/3 individually; readback; reboot check; restore baseline.
- Gaussblur: glass on/off, live CC on/off, both-on then one-off ordering; baseline restored only on last claim.
- Live CC: transactional apply/readback/rollback for VR-004/005/002.
- Contour/live alert: single-key baseline restore including absent case.
- SystemUI restart: explicit confirmation; no auto trigger.

### Phase 4B - Boot capability profile (RUI-VIS-011..018)
- Isolate one prop at a time (A/B-style causal test).
- For each: baseline capture -> stage profile -> reboot -> readback -> visual effect check -> rollback profile -> reboot -> confirm revert.
- Priority: VR-013..016 then VR-017/015/018.
- Confirm no `persist.sys.oplus.anim_level` duplicate written.

### Phase 4C - OEM extension manager (RUI-VIS-019..029,030)
- Capture stock baseline (no overlay active).
- Verify RUI-VIS-019..021 already present (no-op).
- For each delta: merge only target file; validate XML; hash diff shows intended change only; reboot/consumer check; rollback restores original hash.
- Ensure 41/18 stock files remain present/unchanged except intended target.
- Blurnie-active conflict test: detect mount and block.

### Phase 5 - Stellar selected (RUI-DSP/PRF/PWR)
- DSP-001..004: read supported modes/current policy; apply supported value; verify actual mode/fps behavior; restore.
- DSP-005: only after non-spoof supported mechanism proven; else remains blocked.
- PRF-001..003: enumerate nodes/governors/schedulers; baseline; one node change; readback; stress/thermal; restore.
- PRF-004: identify exact SF knob; prove effect; restore.
- PWR-001: notification/sync/login/Play health before/after; restore.

## 5. Combined / regression
- Boot profile + runtime blur + AOD combined.
- External writer/drift (TrueColorOS/Blurnie/manual).
- OTA/build fingerprint change invalidates staged boot/XML profiles.
- Root loss/revoke mid-flow.
- Process death during apply/rollback.

## 6. Safety / acceptance
- SELinux remains Enforcing.
- No thermal safeguard bypass; monitor temperature during perf tests.
- No notification loss for PWR-001.
- No unrelated OEM extension file masked/changed.
- Rollback restores baseline or leaves actionable NEEDS_RECOVERY (never silent).

## 7. Evidence artifacts (local-only)
- Raw logs/dumps/screenshots: `diagnostics/` (never publish).
- Sanitized summaries: `docs/` only when safe.
