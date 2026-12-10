# ARABIFY engineering audit — 2026-12-10

## Scope and source revision

This audit records evidence from the allowed branch `feat/unity-mono-streamingassets`, revision `fa92840bffdca6c11eda5acb33bb7d2c78735c92` (the branch head identified in PR #2's latest handoff comment). It is an audit snapshot, not a claim that the product is complete.

Exact-revision Android CI: [run 46949804513](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804513), completed successfully on 2026-12-02. Its build job completed unit tests, both Bergamot JNI ABI builds, model staging, Debug APK build, APK structure/signature verification, first-install offline instrumentation, Split APK rebuild/sign/install instrumentation, real Android-native game localization, and Android lint. CodeQL/Gitleaks [run 46949804258](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/46949804258) also completed successfully. The Unciv, Andor's Trail, and Mindustry locale workflows for this same SHA completed successfully.

## Artifact inspection performed for this audit

Downloaded `arabify-debug-apk` from the exact-revision Android CI run.

- Artifact ZIP: 68,975,973 bytes; SHA-256 `44b40709dc7c3174775f4c77d5ba7d99ec4639afcff52e8fa4bb794f325e44ab`.
- APK entry: `app-debug.apk`, 137,873,571 bytes; SHA-256 `e4a4385f0ff7e1d4725e531733f6ccdf8e7305a113f937eb7f4e6e3bfa08e1eb`.
- APK ZIP integrity check passed.
- Native libraries are present for `arm64-v8a` and `x86_64`, including `libarabify_bergamot.so` for both.
- The APK contains the English-to-Arabic Bergamot model package. All four payloads listed in `assets/arabify-models/en-ar/manifest.json` were independently SHA-256 checked against that manifest and matched.
- GitHub's exact-run APK structure/signature verification step passed. This audit did not independently run apksigner because the local Android build-tools executable was unavailable.
- This is a Debug APK, not a Release/Production artifact. No physical-device test is implied.

The same exact-run lint artifact was downloaded and parsed: 26 warnings, zero reported lint errors. Warnings include seven `UsableSpace` findings, six `GradleDependency`, five `NewerVersionAvailable`, three `UseKtx`, two `MonochromeLauncherIcon`, and one each for `OldTargetApi`, `DataExtractionRules`, and `ObsoleteSdkInt`. In particular, the scratch-space checks rely on filesystem `usableSpace`; evaluate Android `StorageManager.getAllocatableBytes` where applicable, while retaining a conservative fallback and avoiding an unsafe dependency upgrade sweep.

## Verified behavior versus limits

Evidence from the exact-run workflow establishes successful CI execution of the first-install offline translation test on Android 15 x86_64, the split-set instrumentation path, and the Android-native Minesweeper localization test. It does not establish physical-device performance or arbitrary-game compatibility.

Unity Mono remains deliberately bounded: supported StreamingAssets text formats and TextAsset objects with a fully resolved supported TypeTree inside supported UnityFS bundles. The exact-run Android CI is not a substitute for a legally redistributable Unity Mono Player install-and-launch test on a physical ARM device. UnityFS Block Info LZMA rewriting, external resource streams, ambiguous/missing TypeTrees, arbitrary SerializedFile object types, IL2CPP, and Unreal PAK/IoStore rewriting remain unsupported.

## Persistent backlog — next gates

1. **Unity Mono runtime proof:** add/maintain a legally redistributable real Unity Mono Player fixture; verify localized install and launch on ARM hardware. Keep synthetic fixture results clearly labelled.
2. **UnityFS writer memory:** replace remaining whole-buffer/intermediate copies with file-backed streaming stages; measure peak RSS and low-storage behavior on constrained devices. Keep source/destination alias and symlink rejection tests.
3. **Split APK completeness:** finish required `splitTypes` / `requiredSplitTypes` targeting validation (ABI, density, language), and retain negative fixtures for missing, mismatched, duplicate, and dependency-invalid splits.
4. **Disk-space safety:** use `StorageManager.getAllocatableBytes` for preflight where available, with API-compatible fallback; test low-space and allocation failure rather than treating a positive `usableSpace` estimate as a guarantee.
5. **Translation lifecycle:** keep exact-hash verification, atomic model replacement/recovery, missing/corrupt model tests, and repeat-after-restart airplane-mode translation coverage. Record peak memory on physical ARM64.
6. **Arabic typography:** continue per-role, license-aware font provenance and shaping/visual fixtures; do not infer shaping or layout safety from cmap coverage alone.
7. **Product honesty:** retain explicit read-only/unsupported states for IL2CPP, Unreal, unhandled Unity objects, and incomplete runtime RTL. Do not turn CI-green into a universal compatibility claim.

## Safety constraints

Work remains on `feat/unity-mono-streamingassets` only. Do not merge PR #2, change its base, update `main`, publish Release/Production, or enable paid test services. Preserve original game inputs and require explicit user confirmation for destructive platform install/uninstall actions.
