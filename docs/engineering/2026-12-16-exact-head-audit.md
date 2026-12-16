# ARABIFY exact-head audit — 2026-12-16

Branch: `feat/unity-mono-streamingassets`  
Audited HEAD: `fa92840bffdca6c11eda5acb33bb7d2c78735c92`  
Commit: [docs(handoff): record UnityFS replacement source safety guard](https://github.com/omegathor3-afk/Arabicization-Games/commit/fa92840bffdca6c11eda5acb33bb7d2c78735c92)

## Branch and scope

- The allowed branch exists and its PR #2 remains Draft; its base was not changed.
- No main update, merge, release, production publication, or destructive operation was performed.
- The current branch HEAD is still the 2026-12-02 handoff commit. This audit does not treat later or older SHAs as current evidence.

## Exact-SHA Actions

Push workflows associated with `fa92840...`:
- Android CI run [46949804513](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804513): **success**. All listed steps completed, including JVM unit tests, ARM64 and x86_64 Bergamot JNI builds, verified en-ar model staging, Debug APK build, APK structure/signature verification, instrumentation APK build, first-install airplane-mode translation on Android 15 x86_64, Split APK set rebuild/sign/install, real-game localization, and lint.
- Andor's Trail resources CI [46949804504](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804504): **success**.
- Unciv locale-slot CI [46949804492](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804492): **success**.
- Mindustry locale-slot CI [46949804269](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804269): **success**.
- CodeQL and secret scanning [46949804258](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804258): **success**.
- Pull-request CodeQL run [46949217630](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949217630): **success**.

The Android job's Gradle log confirms `:app:testDebugUnitTest` completed and Gradle reported BUILD SUCCESSFUL. The XML result artifact had a 7-day retention period and is no longer available for an independent test/failure/error/skipped count in this audit; therefore no numeric JUnit totals are asserted here. Android lint completed successfully and its report was uploaded.

## Runtime and APK evidence

- The exact-head Android CI log explicitly reports the bundled first-install test passed on a clean Android 15 x86_64 emulator with airplane mode enabled, Wi-Fi/mobile data disabled, and zero internet-capable networks.
- The exact-head Split APK set rebuild/sign/install step completed successfully on Android 15 x86_64.
- The exact-head real-game localization step completed and produced a 1080x2340 screenshot (130,155 bytes). The test is a controlled Android Native resources game fixture, not proof of arbitrary-game compatibility.
- The APK verification log reports v2 signature verification true for the initial Debug APK. The later localized game APK reports v1, v2 and v3 verification true.
- The Debug APK artifact was 68,975,973 bytes and was uploaded as artifact 15646766554. Its retention ended at 2026-12-16 19:48 UTC; at this audit time it is no longer safely assumed downloadable. It was not independently downloaded and inspected in this run. No APK from a newer SHA is available.
- No physical-device test is evidenced. Emulator evidence must not be presented as phone compatibility.

## Source review

- `ApkRestoreInstaller.kt` validates package identity, archive membership, per-file size/hash, all split manifests, package/version identity, and matching signer fingerprints before staging one PackageInstaller session. The mutable callback uses a private Activity, checks the callback action, and only launches confirmation intents resolved to a system installer.
- `UnityFsBundleRewriter.kt` snapshots replacement-file SHA-256 and verifies size/hash while streaming. Its multi-node entry point rejects symlink replacements and aliases to the input/output paths; tests cover input alias, output alias, symlink and mutation after registration. The latest commit itself only updates the handoff document; these code guards were introduced in the preceding code commit and are not new changes in this audit.
- The source currently logs PackageInstaller status and message using actual Kotlin interpolation (not escaped literal expressions). The prior diagnostic defect noted in an older handoff is therefore already corrected in the current file.
- The writer is file-backed, but its own source documentation describes a four-file concurrent working set and disk-space preflight. Peak RSS, low-storage behavior on real devices, and adversarial concurrent mutation remain device-level gates.

## Persistent backlog

1. [ ] Obtain a fresh exact-HEAD CI run after any source change; retain JUnit XML long enough to parse test/suite/failure/error/skipped counts and archive them in the audit.
2. [ ] Rebuild and inspect a fresh Debug APK: SHA-256, package/version/minSdk/targetSdk, ABIs, JNI libraries, model manifest/weights and APK signature schemes.
3. [ ] Continue Unity Mono SerializedFile/TextAsset coverage with real legally redistributable fixtures across engine versions; prove player install/launch on an ABI-compatible environment. Keep unsupported external resource streams and LZMA block-info rewriting fail-closed.
4. [ ] Measure UnityFS writer peak RSS, disk-space rejection and cancellation/recovery under constrained-device conditions.
5. [ ] Finish font provenance and role-specific visual fixtures; cmap/GSUB/GPOS structural checks do not prove runtime rendering.
6. [ ] Keep IL2CPP, Unreal PAK/IoStore and full cross-engine RTL/layout explicitly limited to independently validated capabilities.
7. [ ] Complete user-facing workflow gaps: safe project persistence, resumable checkpoints, and transparent per-stage progress/cancel behavior.

## Comparison with 2026-12-14 audit

The 2026-12-14 audit described a failing Android run on an older SHA. The exact current branch head is now `fa92840...`, whose exact-SHA Android run is green and includes successful offline, split-set, real-game and lint steps. This is a different commit and a different run; the older failure must not be carried forward as the current CI state. Conversely, the green CI does not close the broader product backlog above.
