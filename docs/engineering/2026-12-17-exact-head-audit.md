# ARABIFY exact-head audit — 2026-12-17

Branch: `feat/unity-mono-streamingassets`  
Audited HEAD: `8a8f9156bdb521bea9841103deebd2b6dc2231c5`  
Commit: [docs(audit): correct screenshot artifact size](https://github.com/omegathor3-afk/Arabicization-Games/commit/8a8f9156bdb521bea9841103deebd2b6dc2231c5)

## Scope and branch safety

- The permitted branch exists and the repository grants push permission.
- This audit made no changes to `main`, did not merge or close PRs/issues, did not publish a Release/Production build, and did not delete or overwrite project data.
- Open work remains tracked in issues #3–#7. The Unity object-localization issue #6 remains the closest match to the active branch.

## Exact-SHA Actions

The push-event query for this exact SHA returned four runs:

| Workflow | Run | Result |
|---|---:|---|
| Unciv locale slot CI | [49866927618](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49866927618) | **Failure** |
| Mindustry locale slot CI | [49866928058](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49866928058) | Success |
| CodeQL and secret scanning | [49866927464](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49866927464) | Success |
| Andor's Trail resources CI | [49866927319](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/49866927319) | Success |

### Unciv failure details

- The pinned F-Droid Unciv input downloaded and passed its SHA-256 check.
- `assembleDebug assembleDebugAndroidTest` completed successfully.
- The locale-slot instrumentation step completed its preceding localization/signing test, but the visual-render assertion failed in `UncivVisualArabicInstrumentedTest.arabicMenuLabelsAreVisiblyRenderedWithSystemFont`.
- The failure report says `foregroundActivity=com.unciv.app` and `focusedWindow=com.unciv.app`, but `foregroundMatchedFrames=0`, `foregroundRejectedFrames=36`, `framesTried=0`, and no screenshot was produced. The helper also requires the accessibility root to be null or owned by the game. The current report omits that root package, so the evidence does not yet distinguish a system accessibility overlay from a false rejection caused by an Android 15 accessibility-root behavior.
- This is not evidence that Arabic localization itself failed; it is a failed visual proof and must remain red until diagnosed. Do not weaken the foreground gate merely to turn CI green.
- The failure artifact `arabify-unciv-slot-test` is available through 2026-12-30; its ZIP digest is `dd39533992cd65cb0db79553b53611132b67cb7d7a80977734f85ef849cf7edd`. It was not downloaded and unpacked during this audit.
- The screenshot-privacy check passed: 8 scripts were checked for third-party uploads, base64 log payloads, artifact paths and shell syntax.

### Passing workflows

- Mindustry downloaded its pinned APK and passed SHA-256 verification, built app/instrumentation APKs, completed the locale-slot instrumentation step, and verified the localized APK using v1, v2 and v3 signature schemes. Its on-screen OCR reported 61 Arabic letters in each of six sampled frames and a 1080x2340 foreground screenshot.
- Andor's Trail passed its JVM test/build/emulator localization path and its localized APK verified with v1, v2 and v3 signatures.
- CodeQL completed successfully and scanned 23 of 23 GitHub Actions files in that invocation. Gitleaks/secret scanning was included in the successful job.
- These are separate game-specific workflow proofs, not a replacement for the main Android CI workflow. No main Android CI run was returned for this SHA in the push-event query.

## APK and test evidence

- The Unciv workflow built Debug app and instrumentation APKs, but its artifact contains test outputs and localized game material; it is not a verified deliverable inspection of the ARABIFY app APK.
- No fresh ARABIFY Debug APK was independently downloaded, SHA-256 checked, inspected for package/version/SDK/ABI/model contents, or verified with apksig in this audit.
- No JUnit XML report was independently parsed here, so numeric test/failure/error/skipped totals are intentionally not claimed.
- No physical-device test is evidenced.

## Product state supported by repository documentation

The current README describes a real Android app with SAF APK import, bounded APK inspection, native Android string-resource localization, selected text-file localization, a limited Unity Mono StreamingAssets/TextAsset-in-UnityFS writer, local English-to-Arabic translation, and a bundled ARM64 Bergamot fallback. It explicitly limits Unity Mono claims to supported fixtures/emulator tests; no real Unity Player launch has been demonstrated. IL2CPP and Unreal PAK/IoStore remain unsupported. The README also documents substantial outstanding work around model lifecycle, Split APK safety, font matching, and project persistence/resume.

## Self-review and next actions

1. **Diagnose Unciv visual false rejection without relaxing safety.** Extend the diagnostic report to include the accessibility-root package and rejection reason, add unit coverage for the exact foreground combinations, then rerun the exact workflow. If the root is a real system overlay, fix the emulator launch/setup rather than the assertion.
2. **Return to Unity Mono object localization (issue #6).** Expand legally redistributable fixtures and verify byte-preserving round trips across Unity versions; keep unknown objects and external resource streams read-only.
3. **Measure writer peak memory and low-storage rejection.** The README still identifies intermediate copies and constrained-device behavior as risks.
4. **Obtain fresh exact-SHA Android CI and inspect the app APK artifact**, including native libraries/model files and signature verification; parse JUnit XML before reporting totals.
5. Keep the model manager, first-install offline behavior on actual ARM64 hardware, font shaping/rendering, and real Unity Player smoke tests as open release gates.

## Comparison with 2026-12-16

The preceding audit was corrected by commit `8a8f915...` and the previous main Android CI artifact had expired. The current SHA has fresh game-specific evidence: Mindustry and Andor's Trail pass, while Unciv now fails specifically at the visual foreground/render gate. CodeQL/secret scanning passes. This is a materially mixed result, not a green overall build.
