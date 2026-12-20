# RUI-Tweak — Tweak Runtime Lifecycle (Canonical)

## 1. States
- `UNAVAILABLE` — not supported/unknown on current build/device.
- `AVAILABLE` — compatibility gate passed for read/apply.
- `REQUESTED` — user selected value.
- `STAGED` — pending apply/reboot (not active).
- `APPLYING` — transaction running.
- `VERIFYING` — readback/effect verification running.
- `ACTIVE_VERIFIED` — observed state matches expected and verification passed.
- `PENDING_ACTIVATION` — written but requires reboot/SystemUI restart/re-login to take effect.
- `DRIFTED` — observed value differs from RUI-expected value.
- `NEEDS_RECOVERY` — partial/uncertain transaction or failed rollback.
- `BLOCKED` — dependency/conflict/compatibility/safety block.

UI must show: requested, staged, observed, effective-verified, last error.

## 2. Common lifecycle

1. **Select**: user picks feature/value. No write.
2. **Compatibility gate**: device/build/SELinux/root/resource presence/known-bad combos.
3. **Conflict/dependency resolve**: ResourceOwnershipManager + DependencyResolver + ConflictDetectionManager produce plan.
4. **Preview**: show exact resources, old/new values, reboot/activation/disruption, rollback.
5. **Confirm**: explicit user confirmation. Disruptive actions get second confirmation.
6. **Baseline snapshot**: capture original state before first mutation (absent/null/empty/value).
7. **Apply**: allowlisted executor writes serially.
8. **Readback**: verify stored value.
9. **Effect verification**: feature-specific check; distinguish readback from real effect.
10. **Commit state**: active-verified / pending-activation / failed.
11. **Rollback on failure**: reverse order; restore baseline.
12. **Reconcile**: on app start, reboot, OTA, root loss, external change.

## 3. Runtime vs boot-dependent

| Type | Examples | Apply | Activation |
|---|---|---|---|
| Runtime read-only | diagnostics | immediate read | immediate |
| Runtime setting/prop | TC settings, debug props, supported display setting | immediate write + readback | immediate or SystemUI restart (process restart) |
| Boot capability profile | Blurnie prop candidates | stage profile | device reboot required |
| OEM extension delta | wallpaper/launcher flags | stage merge + apply mechanism | device reboot or explicit process restart required (feature-specific); OTA invalidates |
| Action | SystemUI restart | execute on confirm | immediate/disruptive process restart |

## 4. Reboot/activation rules
- Never auto reboot.
- Distinguish **device reboot** from **process restart** (e.g. SystemUI restart). UI must label which one is required.
- If reboot required: mark `PENDING_ACTIVATION` or `STAGED` with reason.
- After reboot: re-read baseline target resources and verify.
- SystemUI restart is manual and explicit.

## 5. External modification / drift
- Before apply, compare current observed value to journaled baseline/expected.
- If mismatch: mark `DRIFTED`; require user choice (adopt new baseline / restore RUI baseline / cancel).
- Detect active Blurnie module/bind mount before Layer 2/3 operations.

## 6. OTA / firmware drift
- On build fingerprint change: mark boot/runtime profiles unverified.
- Re-capture OEM extension baseline before any Layer 3 action.
- Disable auto-apply of old deltas.

## 7. Failure recovery
- Journal every step (planned/applied/readback/verified/rolled_back/failed).
- Power loss/root loss mid-apply => `NEEDS_RECOVERY`, no blind retry.
- Recovery UI offers: inspect diff, retry verification, rollback to baseline, keep drift.

## 8. No-success-without-verification
Success = requested write executed + readback matches + (effect verified OR explicitly marked pending activation). Otherwise not success.
