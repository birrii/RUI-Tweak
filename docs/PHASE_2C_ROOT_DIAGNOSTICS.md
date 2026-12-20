# RUI-Tweak - Phase 2C Root & Diagnostics (record)

## Scope
Read-only root authorization state + device diagnostics. No tweak behavior.

## Delivered
- `RootManager` + `LibsuRootManager` (libsu `Shell.getShell` only when user requests check).
- Root states: Not checked, Checking, Root unavailable, Permission denied, Root granted, Timeout, Error.
- Root verification: checks `shell.isRoot` and confirms `id` output contains `uid=0` (no write commands).
- `DeviceInfoProvider` (public Android APIs / readable system files) + `DiagnosticsRepository` (StateFlow, refresh, error handling).
- Home/Diagnostics UI wired to live snapshot; explicit "Check/Recheck root access" and "Refresh diagnostics" actions.
- Fake providers/tests for root transitions and diagnostics refresh/failure.

## Constraints honored
- No automatic root request at app start.
- No system property/settings modifications, no mounts, no upstream scripts, no tweak execution.
- App remains usable without root.

## Validation (automated)
- `:app:testDebugUnitTest` PASS
- `:app:assembleDebug` PASS
- `:app:lintDebug` PASS

No physical-device runtime verification was performed in this session.
