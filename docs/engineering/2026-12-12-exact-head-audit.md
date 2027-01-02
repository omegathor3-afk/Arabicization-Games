# ARABIFY exact-head audit — 2026-12-12

## Scope and branch safety

- Branch: `feat/unity-mono-streamingassets`
- Audited code head: `fa92840bffdca6c11eda5acb33bb7d2c78735c92`
- Audit performed: 2026-12-12.
- No merge, force-push, main-branch update, Release, or Production publication.
- The available CI evidence below is from the exact SHA above. Its Actions runs were created on 2026-12-02; no newer exact-head run was returned by the commit-run query on 2026-12-12.

## Exact-SHA Actions

Push-event runs returned for `fa92840`:

| Workflow | Run | Conclusion |
|---|---:|---|
| Android CI | [46949804513](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804513) | success |
| CodeQL and secret scanning | [46949804258](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804258) | success |
| Unciv locale slot CI | [46949804492](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804492) | success |
| Andor's Trail resources CI | [46949804504](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804504) | success |
| Mindustry locale slot CI | [46949804269](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804269) | success |

The PR-event query returned CodeQL run [46949217630](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949217630), success. No Unity Mono real-player run was returned for this SHA; do not carry forward a Unity result from another commit as current-head evidence.

Android CI job `build` completed every required step successfully: unit tests, both Bergamot ABI builds, bundled model staging, Debug APK build and signature verification, first-install offline test, Split APK production-session install, real-game localization, and lint. The Android job's overall conclusion is success.

## APK evidence — exact SHA

Artifact: `arabify-debug-apk`, artifact ID `15646766554`.

- Downloaded ZIP integrity: passed.
- APK size: 137,873,571 bytes.
- APK SHA-256: `e4a4385f0ff7e1d4725e531733f6ccdf8e7305a113f937eb7f4e6e3bfa08e1eb`.
- Package: `com.omega.arabify`.
- Version: `0.2.0`, versionCode `3`.
- minSdk: 31; targetSdk: 35; compileSdk: 36.
- ABI payloads include `arm64-v8a` and `x86_64` Bergamot JNI libraries.
- apksigner log: v2 signature verified; one signer. v1/v3/v3.1/v3.2/v4 were not present.
- APK ZIP integrity was independently rechecked after downloading the artifact.

The APK contains the four manifest-listed English→Arabic model files. All downloaded payload SHA-256 values matched the embedded manifest:

| File | Bytes | SHA-256 |
|---|---:|---|
| config.yml | 380 | `761acf3ce45ef76bacd08e268ac233705ef6f4f8ff21fd6bde69ecd0231f3f2e` |
| lex.50.50.enar.s2t.bin | 3,139,692 | `2b7194817c5dd9225ca90c0d908cc92e1d6d1f45625781a5feb037ac568d6a61` |
| model.enar.intgemm.alphas.bin | 31,561,787 | `ae659d7045fc2e5d6ba50583586a5d94ee4358d92c019847e37b57a0e627faa8` |
| vocab.enar.spm | 863,591 | `8d93c54aa5e2044c416ec680b5ff9af0227bd698521666e8b1a1ea1b041fbae8` |

## Runtime evidence

### First-install offline translation

Artifact `arabify-bundled-first-install-offline`, ID `15645961101`:

- Instrumentation XML: 1 test, 0 failures, 0 errors, 0 skipped.
- Device log confirms the bundled package was present.
- ML Kit Arabic model was absent on the fresh install.
- Production translator selected `bundled-bergamot` in airplane mode and returned a non-empty output (length 12).

This is an Android 15 x86_64 emulator result, not a physical handset measurement.

### Split APK production install

Artifact `arabify-split-set-install`, ID `15644723306`:

- Instrumentation XML: 1 test, 0 failures, 0 errors, 0 skipped.
- Two-member fixture was localized, signed, ZIP-verified, backup-validated, and staged through the production PackageInstaller session.
- The first install callback reported status -1 with a null message and the emulator required ANR-dialog recovery. The test subsequently observed PackageInstaller completion and confirmed the two-member split set installed (`split-set-installed=true`, split name `config_mdpi`); final app callback reported `INSTALL_SUCCEEDED`.
- Therefore this test passed, but the intermediate callback/ANR behavior is a reliability concern and must not be hidden by the final pass.

The current `ApkRestoreStatusActivity` source logs interpolated status/message values correctly. The older handoff note describing literal interpolation is stale relative to the inspected source and the actual logcat output.

### Real Android game and locale-slot workflows

- Andor's Trail emulator workflow completed successfully.
- Mindustry locale-slot emulator workflow completed successfully.
- Unciv locale-slot emulator workflow completed successfully.

These workflows prove their respective pinned fixtures/adapter paths only; they do not establish arbitrary-game compatibility or a physical-device result.

## Lint and quality observations

The downloaded `lint-results-debug.xml` contains 26 warnings and no errors:
- 7 `UsableSpace` warnings (prefer StorageManager allocatable-space APIs where suitable).
- 6 `GradleDependency` warnings.
- 5 `NewerVersionAvailable` warnings.
- 3 `UseKtx` warnings.
- 2 `MonochromeLauncherIcon` warnings.
- 1 `OldTargetApi` warning (targetSdk 35).
- 1 `DataExtractionRules` warning.
- 1 `ObsoleteSdkInt` warning.

The Gradle `testDebugUnitTest` step completed successfully. Its XML report was not present among the five artifacts exposed by the run-artifact listing, so this audit does not invent a unit-test count. Instrumentation XML counts above are directly available and parsed.

## Current limitations / backlog

1. Re-run Unity Mono real-player workflow on a code SHA and capture exact-head results; the current SHA has no matching run in the commit-run response.
2. Investigate why Split PackageInstaller's first callback is `STATUS_FAILURE`/null before eventual successful completion and why the emulator ANR recovery is needed. Keep the test strict; do not convert the final pass into a claim that the transient is fixed.
3. Add ABI/density/language required-split targeting fixtures and negative tests; the passing fixture currently proves a base + mdpi config split.
4. Resolve the 26 lint warnings deliberately, beginning with storage preflight and backup/data-extraction policy; avoid blind dependency upgrades.
5. Obtain physical ARM64 measurements for memory, heat, and install/launch of localized games.
6. Continue Unity Mono real-player coverage and keep IL2CPP, Unreal PAK/IoStore, full RTL/layout compatibility, and resumable checkpoints explicitly limited until independently proven.

## Self-review

This audit made no runtime-code changes. The only verified product claims are those tied to the exact-head artifacts and test logs above. A successful Android CI run is not equivalent to product completion, and the passing Split APK test still exposes a PackageInstaller/emulator reliability anomaly.


### Parsed emulator XML for pinned game workflows

The downloaded XML files from the exact-SHA artifacts each report one instrumentation test with zero failures, errors, or skips:
- Minesweeper Android Native localization: 1 / 0 / 0 / 0.
- Andor's Trail resource workflow: 1 / 0 / 0 / 0.
- Mindustry locale-slot workflow: 1 / 0 / 0 / 0.
- Unciv locale-slot workflow: 1 / 0 / 0 / 0.

The artifacts' ZIP containers also passed integrity checks. These are four separate emulator fixture/game-path checks, not evidence of a general-purpose translator for arbitrary APKs.
