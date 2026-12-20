# RUI-Tweak — Integration Decisions (Canonical)

## 1. Decision rules
- Preserve functionality, redesign mechanism.
- Semantic dedup first: user-facing function -> resource -> mechanism.
- One resource owner. No blind upstream copy.
- Runtime preferred where proven; boot/config only when required.

## 2. TrueColorOS ∪ Blurnie dedup matrix (definitive)

| Area | Upstream A (TC) | Upstream B (Blurnie) | Equivalent? | Shared/conflicting resources | Dependencies | Selected unified mechanism | Discarded mechanism | Justification |
|---|---|---|---|---|---|---|---|---|
| Animation tier | Runtime `setprop persist.sys.oplus.anim_level` 1/2/3 (root), readback; no baseline | Boot `system.prop` sets `persist.sys.oplus.anim_level=1` then `2` (conflict) | Same user-facing intent, same key, different mechanism | Exact same key VR-001; self-conflict in Blurnie | root; reboot may be needed for effect | Single `AnimationTierOwner` runtime control; baseline snapshot; optional reboot prompt | Blurnie boot duplicate/conflicting prop; TC no-baseline behavior | One key cannot have two owners/values. A/B showed key stayed 1 while other Blurnie props reverted. |
| OEM animation level | No direct control | Boot `ro.oplus.animationlevel=3` | **Not proven equivalent** to VR-001 | Different key VR-016 | boot capability | Keep separate boot-capability candidate under BootBlurCapabilityOwner/profile | Blurnie blind system.prop injection | Different key/namespace; no consumer proof. |
| CC blur (glass) | `debug.systemui.gaussblur_level=1` with ad-hoc backup | no direct equivalent | N/A | VR-002 shared with Live CC | SystemUI restart | Keep distinct user feature; claim-based GaussBlurOwner | TC ad-hoc shared backup ordering | Shared prop caused restore bug. |
| CC blur (live) | System settings `system_material_blur_enable` + `animationBlurrySwitch`; conditional gaussblur prop | no direct equivalent | N/A | VR-004/005 + optional VR-002 | SystemUI restart | Keep distinct user feature; transactional owner | TC non-transactional partial restore risk | Behavior may differ; resources overlap partially. |
| Blur capability props | no runtime equivalent | SF/gaussian/launcher/volume/window/rounded props via system.prop | Partial semantic overlap only | VR-013..020 | boot consumers unknown | Managed boot capability profile (minimal explicit keys) | Blurnie full system.prop payload | A/B proved prop layer changed; mechanism must be narrow/reversible. |
| OEM fluid/blockable flags | no TC mechanism | Blurnie overlay added same flags | Equivalent to OEM stock (already present) | VR-021/023 | OEM extension loader | Keep OEM native; no-op verify | Blurnie duplicate overlay | Stock B already contains flags. |
| Wallpaper animation/zoom | none | Blurnie overlay added flags missing in stock B | Unique | VR-021 | OEM extension file | Per-file OEM delta merge (stock baseline + selected flag) | Blurnie whole-dir mount/static payload | Missing in stock B, present in A; need preserve OEM files. |
| Launcher premium/vibration/spring/gc/layout/auto-search | none | Blurnie overlay/feature files | Unique (mixed risk) | VR-022 | launcher consumers | Per-file OEM delta merge, per-flag enablement, risk-gated | Blurnie whole-dir mount/duplicates | Preserve capability but avoid masking 53 OEM files. |
| Extension delivery | none | Bind-mount whole dirs | Not equivalent to safe merge | VR-021..025 dirs/files | boot mount | OEM Extension Manager per-file delta | Blurnie bind-mount whole-dir | A/B proved 53 OEM files masked. |
| Global side effects | none | v2.0 service.sh locale/BT settings | Not visual feature | global settings | boot service | Exclude | Blurnie service.sh side effects | Unrelated; absent in installed v2.1; null in A/B. |

## 3. Mandatory decisions (owner + evidence)

- `persist.sys.oplus.anim_level`: one unified controller (RUI-VIS-005). Do not preserve Blurnie conflicting duplicate values. Do not assume `ro.oplus.animationlevel == persist.sys.oplus.anim_level`.
- Glass Blur and Live CC Blur remain distinct user-facing features; shared resources consolidated under GaussBlurOwner/LiveCcBlurOwner with conflict resolution.
- OEM capabilities: do not duplicate declarations unnecessarily. "Observed OEM declaration" != "verified functional support".
- Cross-layer blur: SF/boot props are capability candidates; SystemUI settings/debug props are runtime controls. Group dependencies, not user-facing controls.

## 4. Blurnie per-capability intended integration

| Capability (RUI) | Existing OEM capability? | Runtime config | Boot-dependent config | OEM extension config | Combined dependency | Pending verification |
|---|---|---|---|---|---|---|
| RUI-VIS-011 SF background blur | Unknown | no | Yes (profile) | no | with runtime blur toggles | consumer/effect on RMX3943 |
| RUI-VIS-012 Media panel blur | Unknown | no | Yes | no | same | same |
| RUI-VIS-013 Gaussian level | Partial/unknown (stock had 1 in B) | no | Yes | no | with blur stack | semantics of value 3 |
| RUI-VIS-014 OEM animation level | Unknown | no | Yes | no | with UVF-005? | equivalence/consumer |
| RUI-VIS-015 Launcher blur/app-launch | Unknown | no | Yes | no | launcher | semantics |
| RUI-VIS-016 Volume blur | OEM systemui feature exists (`disable_volume_blur` in stock file) | maybe | Maybe | Maybe | prop + OEM XML | which mechanism wins |
| RUI-VIS-017 Window blur policy | Unknown | no | Yes | no | blur stack | actual meaning/risk |
| RUI-VIS-018 Rounded corner | Unknown | no | Maybe | no | display stack | no observed effect |
| RUI-VIS-019 Blockable animation | Yes (stock B) | no | no | no | n/a | none (verify only) |
| RUI-VIS-020 Fluid entry | Yes | no | no | no | n/a | verify |
| RUI-VIS-021 Fluid replace ntf | Yes | no | no | no | n/a | verify |
| RUI-VIS-022 Wallpaper animation | No in stock B | no | no | Yes (delta) | OEM loader | consumer/effect |
| RUI-VIS-023 Zoom wallpaper | No in stock B | no | no | Yes | OEM loader | consumer/effect |
| RUI-VIS-024 DEVICE_LEVEL_HIGH | No in stock B | no | no | Yes | launcher | side effects |
| RUI-VIS-025 NEW_RECENTS_VIBRATION | No in stock B | no | no | Yes | launcher | effect |
| RUI-VIS-026 gc_when_user_present | No in stock B | no | no | Yes | launcher perf | jank/perf risk |
| RUI-VIS-027 spring animation app start | No in stock B | no | no | Yes | launcher | effect |
| RUI-VIS-028 DISABLE_USE_NEW_LAYOUT | No in stock B | no | no | Yes | launcher | regression risk |
| RUI-VIS-029 auto_add_search widget | No in stock B | no | no | Yes | launcher | UX side effect |
| RUI-VIS-030 OEM extension integrity | n/a | audit | audit | audit | all extension features | stock baseline capture |
