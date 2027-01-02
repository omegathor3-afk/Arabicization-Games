# ARABIFY daily engineering audit — 2026-12-14

Branch: `feat/unity-mono-streamingassets`
Audited HEAD: `d645a3de02d91a5935146c2682d26d1d2d8d350d`
Previous audit commit: `eacbdf9ef4a45d660bd7fe6481faa9b96612e201`

## Current branch and CI evidence

The branch advanced beyond the previous audit. The latest push SHA is `d645a3d` (message: `fix(androidTest): import assertion used by offline engine check`).

For this exact SHA, Android CI run [49288750455](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49288750455) completed with failure. Other exact-SHA workflows reported:
- CodeQL and secret scanning: success (run 49288750350)
- Bergamot Android native CI: success (run 49288750453)
- Andors Trail resources CI: success (run 49288750532)
- Unity Mono real player CI: success (run 49288750451)
- Pixel Wheels gettext CI: success (run 49288750411)
- Unciv locale slot CI: success (run 49288750318)
- Mindustry locale slot CI: success (run 49288750384)
- Unity 6 IL2CPP real-game pipeline: success (run 49288750480)
- Mindustry real translation CI: success (run 49288750459)
- Firebase Test Lab run 49288750421 was skipped.

## What is now proven

In Android CI run 49288750455:
- Unit tests completed successfully.
- Bergamot JNI builds completed for arm64-v8a and x86_64.
- The verified en-ar offline model was staged.
- Debug APK build and APK structure/signature verification succeeded.
- Instrumentation APK build succeeded.
- First-install bundled translation test on Android 15 x86_64 succeeded.
- Split-APK set rebuild/sign/install step succeeded.
- Real-game localization flow completed and reported 199 translated strings out of 322, 119 already Arabic, and 4 left unchanged; 2 entries were rejected for missing symbols and 2 for lost variables.
- Android lint completed successfully.
- The final Debug APK and instrumentation APK artifacts were uploaded.

This is stronger evidence than the previous audit: the earlier Kotlin test-compilation failure is no longer present on this SHA, and offline first-install and split-set install checks now pass.

## Remaining Android CI failures (not compile failures)

Two jobs in Android CI still fail:

1. `build` job, step “Prove the binding fixture on Android 15 x86_64 (a fixture, not a game)”.
   The test APK compiles and the instrumentation test starts. The single test fails because the fixture is launched showing its English default resources:
   `👆 OPEN THE DOOR` and `Nothing pressed yet.`
   The assertion expects Arabic. The test currently calls `am start` after installing the localized fixture but does not explicitly select the app's Arabic locale. The observed hierarchy therefore points to a locale-selection/test-precondition gap, not the earlier missing Kotlin symbol. Confirm the Android per-app locale command/API and assert the selected locale before treating the fixture proof as valid.

2. `alongside-install / tap-through` job.
   The localization output APK is 6,944,387 bytes and `apksigner verify` reports v1, v2, and v3 verification true. The PackageInstaller confirmation screen appears (“Do you want to install this app? / Cancel / Install”), but the expected alongside package is not installed after the automation flow. The current evidence indicates the confirmation step was not accepted (or the UI automation failed to activate Install). This is an install-flow automation failure; it is not evidence that APK signing failed.

Do not weaken these assertions or silently accept a missing install. Fix the test's explicit locale precondition and the installer confirmation interaction, then rerun the exact workflows.

## APK status

A Debug APK was built, structure/signature checks passed, and the artifact was uploaded by CI. The tap-through output APK was pulled from the emulator and verified with apksigner (v1/v2/v3 true). This audit did not download the artifact ZIP to independently inspect its manifest, SHA-256, ABI contents, and model payload; those remain a separate artifact-inspection task. No Release APK or production release was created.

## Backlog (persistent)

- [ ] Fix the binding fixture test to set and verify app locale Arabic before asserting translated resources.
- [ ] Fix PackageInstaller confirmation automation to accept the explicit user-consent screen and then verify package installation; preserve the consent UI in production.
- [ ] Download and independently inspect Debug APK artifact: checksum, manifest/version/SDK levels, ABIs, native libraries, and actual model payload.
- [ ] Parse and archive XML test counts (tests/failures/errors/skipped) for unit and connected instrumentation reports.
- [ ] Continue real Unity Mono object-level rewrite/round-trip fixtures and player validation; current exact-SHA Unity Mono pipeline is green but does not prove broad game compatibility.
- [ ] Keep IL2CPP and Unreal support claims scoped to their tested paths; do not infer full engine support from one green pipeline.
- [ ] Verify RTL/font fallback and visual layout across representative games/devices.

## Safety and scope

No main-branch changes, merges, releases, destructive operations, or paid services were used. No claim of full product completion is made.
