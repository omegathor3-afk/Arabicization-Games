# ARABIFY daily engineering status — 2026-12-24

## Scope and exact branch state

- Repository: `omegathor3-afk/Arabicization-Games`
- Allowed branch: `feat/unity-mono-streamingassets`
- Branch HEAD inspected before this report: `c3b36303d150b7aa7a151e4a368bd9f090144b6d`
- HEAD message: `docs: record exact-head ARABIFY status and engineering gates`
- The previous daily status file was stale: it described an older SHA (`6e951460...`) while being committed at `c3b3630...`. This report corrects the evidence boundary.
- No merge, base change, main update, Release/Production publication, or destructive operation was performed.

## Exact-HEAD Actions audit

Queried push workflow runs for exactly `c3b36303d150b7aa7a151e4a368bd9f090144b6d` (not branch-wide historical runs). Four runs were returned:

| Workflow | Run ID | Job | Result |
|---|---:|---|---|
| Unciv locale slot CI | 51056935144 | unciv-slot | success |
| CodeQL and secret scanning | 51056935148 | CodeQL and Gitleaks | success |
| Andors Trail resources CI | 51056935142 | andorstrail-resources | success |
| Mindustry locale slot CI | 51056935342 | mindustry-slot | success |

All steps in those four jobs completed successfully. Their steps include app/instrumentation APK builds for the game-specific emulator workflows, emulator execution, and report artifact upload. CodeQL source extraction/build and analysis also succeeded.

**No Android app CI run and no Unity Mono real-player run were returned for this exact SHA.** The current commit changed only documentation, while those workflows are path-filtered to app/native/workflow paths. Therefore this SHA has no verified current-head Android JVM JUnit totals, lint result, ARABIFY Debug APK, APK signature report, bundled-model verification, airplane-mode translation result, UnityFS round-trip test result, or Unity Mono player test. Do not infer these from the four successful unrelated/game-specific workflows.

Artifacts available from the returned runs:
- `arabify-unciv-slot-test` — 68,810,984 bytes; expires 2027-01-05.
- `arabify-andorstrail-slot-test` — 114,327,927 bytes; expires 2027-01-05.
- `arabify-mindustry-slot-test` — 81,198,558 bytes; expires 2027-01-05.
- `gitleaks-results.sarif` — 6,808 bytes; expires 2027-03-22.

These are test/security artifacts, not evidence of an ARABIFY app APK from this SHA.

## Code and product review

The current UnityFS writer source was inspected. Its supported path remains narrowly constrained: file-backed decoded/rebuilt streams, bounded LZ4 storage chunks, SHA-256 validation of file-backed replacement inputs, temporary output verification, and atomic publication. The rewrite path rejects symbolic-link replacement files and replacement sources that alias the input/output. Unknown or ambiguous schemas, external resource streams, encrypted bundles and unsupported compression layouts must remain fail-closed.

The repository contains tests and fixtures for UnityFS, SerializedFile, split metadata and Android localization, but this run did not execute those tests locally. The available environment here exposes GitHub repository read/write and Actions read operations, but no local Android SDK/Gradle execution or workflow-dispatch action. Consequently, no code change is claimed and no test result is invented.

## Open PRs and issues reviewed

- Draft PR #2 remains open and intentionally unmerged. Its description records the bounded Android/Unity Mono scope and outstanding acceptance gates; its embedded historical run snapshots are not current-head evidence.
- PR #8, `Auto-wrap over-wide single-line values`, remains open from a contributor fork. It is not merged or modified.
- Issue #6 (safe Unity SerializedFile/AssetBundle string-object localization) remains open.
- Issue #7 (Unreal PAK/IoStore adapter) remains open; Unreal must remain read-only/unsupported until its independent parser and fixtures pass.
- Split-set targeting and font provenance/layout gaps remain in the backlog described in Draft PR #2.

## Persistent backlog — ordered

- [ ] Obtain fresh exact-head Android CI: parse every JUnit XML suite (tests/failures/errors/skipped), inspect lint, instrumentation, APK contents, package metadata and signature.
- [ ] Obtain fresh exact-head Unity Mono real-player CI; distinguish synthetic UnityFS fixtures from an actual install/launch after localization.
- [ ] Download and inspect the app APK from that exact run; verify SHA-256, ZIP integrity, package/version/minSdk/targetSdk, ABI libraries, bundled model manifest/weights and APK signature.
- [ ] Re-run fresh-install offline translation after model verification and app restart; test missing/corrupt model and interrupted update recovery.
- [ ] Complete issue #6 with real legal fixture provenance, object-table stability, translated-object checks and byte-identical unrelated payloads.
- [ ] Add adversarial UnityFS tests for low disk, bounded peak RSS, cancellation cleanup and concurrent source mutation.
- [ ] Expand Split APK requiredSplitTypes/splitTypes tests for ABI, density, language and feature dependencies.
- [ ] Complete font provenance and visual tests for Arabic joining, diacritics, mixed RTL/LTR, fallback and line wrapping.
- [ ] Keep IL2CPP, Unreal PAK/IoStore, broad cross-engine RTL/layout and resumable checkpoints explicitly unsupported/incomplete until independent evidence exists.

## Best next action

The highest-value next action is to run Android app CI and Unity Mono real-player CI on a current source-code SHA, then use their artifacts to select the next narrow code fix. A docs-only SHA does not validate the app. Do not broaden Unity rewriting without a real fixture and byte-preservation proof.
