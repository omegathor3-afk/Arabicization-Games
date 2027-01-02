# ARABIFY CI regression note — 2026-12-13

## Scope
Branch inspected: `feat/unity-mono-streamingassets`.
No merge, base change, main update, Release, or Production publication was performed.

## Exact commit-run query
The Push-event Actions query for SHA `3ce99db223e910be70d7c30c7ce87f9b67e3ebe9` returned these runs:

| Workflow | Run | Result |
|---|---:|---|
| Unciv locale slot CI | [49009040809](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49009040809) | failure |
| Andor's Trail resources CI | [49009040761](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49009040761) | failure |
| Mindustry locale slot CI | [49009040943](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49009040943) | failure |
| CodeQL and secret scanning | [49009040750](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49009040750) | success |

The three game workflows all failed at `:app:compileDebugAndroidTestKotlin`; their emulator steps were skipped. The shared compiler diagnostic was:

`BindingFixtureDeviceInstrumentedTest.kt:108:71 Unresolved reference 'dumpWindowHierarchy'.`

The app's normal `:app:assembleDebug` task completed before Android-test compilation failed. This is a test-source compile failure, not a runtime test failure. No instrumentation XML or emulator result was produced by these three runs.

## Current source inspection
The branch version of `app/src/androidTest/java/com/omega/arabify/BindingFixtureDeviceInstrumentedTest.kt` was fetched independently during this audit. Its hierarchy helper is now implemented locally as `dumpHierarchy()`, using `UiAutomation.rootInActiveWindow` and recursive accessibility-node traversal; the test calls `dumpHierarchy()`, and no `dumpWindowHierarchy` reference remains in the fetched file.

This indicates that the failing compiler diagnostic belongs to an earlier source snapshot than the file currently returned from the branch. It is **not** evidence that the current branch head has passed CI: the branch-head SHA could not be independently resolved through the available branch-search response, and no exact-head passing run was established in this audit.

Fetched current-branch source blob: `98832a1c16667e3cb0ee91de913a23798327c494`.

## Additional observations
- Android app module currently reports `versionCode = 5` in `app/build.gradle.kts`; do not reuse the older versionCode 3 APK audit as evidence for this newer source state.
- CodeQL/Gitleaks completed successfully on the queried SHA.
- The three emulator workflows did not reach emulator execution because Android-test Kotlin compilation failed.
- Compiler warnings included nullable File access in `RenpyArabicSetup.kt`, an always-true condition in `UnityBundleDeepInspector.kt`, and a data-class copy visibility warning in `UnityTextAssetPatchManifest.kt`. These are warnings, not the reported build-stopping error.

## Backlog
1. Resolve the exact branch HEAD SHA and query all Push/PR Actions runs for that SHA.
2. Confirm a fresh Android-test APK compilation after the local `dumpHierarchy()` implementation; then rerun the three emulator workflows and inspect their XML artifacts.
3. Keep the Split APK PackageInstaller callback/ANR anomaly open until a clean exact-head install test passes.
4. Continue Unity Mono real-player and ARM32 device validation; existing x86_64 fixture evidence is not an ARM32 launch proof.
5. Preserve the current app module's versionCode 5 context when selecting future APK artifacts; do not conflate it with the older versionCode 3 APK.

## Self-review
No production code was changed in this audit. The actionable finding is a reproducible shared Android-test compilation error on the queried SHA and a current branch file that appears to contain its source-level correction. The latter still requires a new exact-head CI run; no success is claimed.
