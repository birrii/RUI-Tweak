# RUI-Tweak — Stellar Selected Features (Owner-approved subset)

**Status:** only these 10 features are in scope. No full Stellar import, no opaque daemon, no presets, no extra features.

## Global constraints
- Do not copy/bundle Stellar daemon binaries or scripts.
- Do not spoof device identity, bypass game restrictions, disable thermal safeguards, weaken security services, or interfere with essential system functionality.
- Use supported device capabilities and preserve manufacturer safety limits.
- If not safely implementable/verifiable: keep in scope as `BLOCKED` with reason.

## Feature matrix

| ID | Feature | Upstream evidence / availability | Stellar daemon dependency | Independent implementation alternative | RMX3943 compatibility (current evidence) | Runtime/Boot | Conflicts | Power/thermal/stability/notification impact | Reversibility | Validation required | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|
| RUI-DSP-001 | Maximum refresh rate | Stellar UI/README claims refresh control; no source in tracked repo; V23 UI keys visible | High in Stellar (daemon/vendor controllers) | Android display mode/settings APIs / supported vendor interfaces only after proof | RMX3943 exposes 50/60/90/120.00001 modes; default config peak 90; no write proof | Runtime | min>max, forced mode, battery saver | Higher power/heat possible | High if baseline restored | read supported modes/default policy; apply/readback/effect; restore | BLOCKED (needs RMX3943 write-path proof) |
| RUI-DSP-002 | Minimum refresh rate | same | High | same | same; do not assume 120 active | Runtime | max<min | can force high idle drain | High | same + idle/battery observation | BLOCKED |
| RUI-DSP-003 | Force refresh rate | same | High | mode-lock only via supported API | unknown on RMX3943 | Runtime | overrides adaptive/battery saver | power/thermal/jank tradeoff | High | prove mode sticks across app/screen states | BLOCKED |
| RUI-DSP-004 | Battery saver refresh-rate policy | Stellar claim | Medium/High | system setting/vendor policy if exposed | unknown | Runtime | forced mode | may affect smoothness/battery | High | baseline/readback under battery saver on/off | BLOCKED |
| RUI-DSP-005 | Remove default OS-level FPS limitations, where supported | Stellar claim "unlock FPS" | High; some upstream implies spoof (excluded) | only supported non-spoof OEM setting/capability; else none | no RMX3943 evidence | Runtime/Boot TBD | game/thermal/vendor limits | battery/thermal/stability risk | Unknown until mechanism known | identify exact supported mechanism; prove no spoof/thermal bypass | BLOCKED (no supported non-spoof mechanism proven) |
| RUI-PRF-001 | CPU governor management | Stellar UI/config mentions cpu_governors; no source | High | direct read/write of proven sysfs nodes via root executor | RMX3943 nodes unknown; kernel 5.15 Android13-8 | Runtime or Boot | thermal, DVFS, battery, scheduler | heat/battery/stability risk; can worsen perf | Medium if baseline captured | enumerate nodes; baseline; apply/readback; stress/thermal check; rollback | BLOCKED (node/permission/safety proof missing) |
| RUI-PRF-002 | GPU governor management | Stellar UI mentions gpu_governors | High | proven GPU sysfs nodes only | unknown | Runtime or Boot | thermal, frame stability | UI jank/heat risk | Medium | same + gfx benchmark/thermal observation | BLOCKED |
| RUI-PRF-003 | I/O scheduler management | Stellar UI mentions io_schedulers | High | block queue scheduler nodes per device | unknown | Runtime or Boot | storage perf/latency | IO regressions, app lag | Medium | identify block devices/schedulers; readback; rollback | BLOCKED |
| RUI-PRF-004 | Adaptive SurfaceFlinger latency | Stellar claim only | High | only if supported SF property/service knob proven | unknown | Runtime/Boot TBD | refresh/blur/jank | can increase jank or latency | Unknown | prove exact knob and effect; rollback | BLOCKED (no mechanism evidence) |
| RUI-PWR-001 | Google Play Services background activity management | Stellar "GMS Doze" style claim | Medium/High | constrained package/appops/background restriction APIs with explicit warnings | unknown; must not break critical notifications | Runtime | push notifications, account sync, location, safety alerts | missed notifications/sync; possible battery gain | High if restored | test notifications (FCM), sync, Play services health, rollback | BLOCKED (needs safe mechanism + notification validation) |

## Excluded Stellar items (not in scope)
- Opaque `stellar-daemon`, boot scripts, installer/updater, spoofing, charging/thermal bypass, DVFS locks, renderer/frame-rate hacks, logger/GMS-doze global toggles, game preloading, presets, all non-listed features.

