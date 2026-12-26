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


---

## Run 11 — exact-head update (2026-12-24 20:15 +0200)

### Branch and source state

- Allowed branch HEAD at start of this run: `a5eb6e82506ee145731f64d97751cf41e189fd4e` — `docs: record exact-head ARABIFY audit for 2026-12-24`.
- Parent: `c3b36303d150b7aa7a151e4a368bd9f090144b6d`.
- The only file changed by that commit is this daily-status document. The current application source therefore has not changed since the parent commit.
- The branch exists and is not protected. No main/base branch update, merge, release, production publication, or destructive action was performed.

### Exact-SHA Actions and checks

Queried push, pull_request, and schedule runs for exactly `a5eb6e82506ee145731f64d97751cf41e189fd4e`.

| Workflow | Run | Result | Evidence boundary |
|---|---:|---|---|
| Mindustry locale slot CI | [51547546800](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/51547546800) | success | Job steps all passed; emulator fixture test and artifact upload completed. |
| CodeQL and secret scanning (push) | [51547546802](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/51547546802) | success | Gitleaks, Kotlin/Android CodeQL extraction build and analysis all passed. |
| Andor's Trail resources CI | [51547546874](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/51547546874) | success | JVM unit-test stage, app/instrumentation build, emulator test and report upload passed. |
| Unciv locale slot CI | [51547546808](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/51547546808) | success | App/instrumentation build, emulator test and report upload passed. |
| CodeQL and secret scanning (PR) | [51547555347](https://github.com/omegathor3-afk/Arabicization-Games/actions/runs/51547555347) | success | Workflow job passed. |

No Android main CI run, Unity Mono real-player run, or schedule run was returned for this exact SHA. The Android workflow explicitly ignores docs-only changes; therefore this SHA has **no** current-head Android JVM XML totals, lint result, ARABIFY APK, signature verification, bundled-model verification, first-install airplane-mode test, split install test, UnityFS writer test, or real Unity Mono player test. The successful game-specific workflows are not substitutes for those missing gates.

Artifacts from the four push workflows:
- Mindustry: `arabify-mindustry-slot-test`, 81,242,155 bytes.
- Andor's Trail: `arabify-andorstrail-slot-test`, 114,271,650 bytes.
- Unciv: `arabify-unciv-slot-test`, 70,627,093 bytes.
- Gitleaks SARIF: 6,808 bytes.

These are test/security artifacts, not the ARABIFY application APK. They were not downloaded in this run; no APK hash, package metadata, ABI inventory, model payload, or APK signature is claimed.

### Security finding requiring follow-up

The exact SHA has a separate GitHub Advanced Security CodeQL check run [159313488289](https://github.com/omegathor3-afk/Arabicization-Games/runs/159313488289) with conclusion **failure** and summary **one new high-severity alert**. The associated historical PR #2 review annotations identify the rule as an unpinned third-party GitHub Action reference (examples in older workflow diffs included `reactivecircus/android-emulator-runner@v2` and `gradle/actions/setup-gradle@v4`). The current workflow files were scanned for obvious `uses: ...@vN/main/master/latest` references and none were found, but the alert itself remains open/failed and its current annotation details could not be fetched through the available GitHub endpoint. Do not call this resolved until the actual alert is inspected and the CodeQL check is green on a later source-code SHA.

### Code and product review

- Reviewed `ApkSplitSetMetadata.kt`, its unit tests, and `ApkRestoreInstaller.kt`. The split validator already parses bounded `requiredSplitTypes`/`splitTypes`, checks advertised required types against offered types, checks package/version consistency, feature dependencies, config targets, and dependency cycles. Existing unit tests cover successful aggregation and a missing required type. Do not duplicate this completed slice; the unresolved work is real-world targeting semantics and clean-emulator PackageInstaller proof.
- The restore path rechecks APK hashes, size limits, symlink exclusion, manifests, version identity, and matching signer fingerprints before staging a single PackageInstaller session. However, the documented end-to-end split install acceptance remains open; metadata validation is not install success.
- PR #2 remains open and Draft with base `feat/android-localization-engine`; PR #1 remains open/Draft with base `main`; PR #8 remains open against `main`. None was merged or modified. Issues #3–#7 remain open, including Unity object-level rewrite (#6), offline model packaging (#4), font catalog (#5), split APK completeness (#3), and Unreal inspection (#7).

### Persistent backlog — current ordering

1. **Resolve and verify the high-severity CodeQL alert**: retrieve the active alert's exact rule/location, ensure all action references in the PR diff are immutable SHA pins, then require a green Advanced Security check.
2. Obtain a source-code-triggered exact-head Android CI run; parse every JUnit XML suite (tests/failures/errors/skipped), lint, instrumentation and Gradle results.
3. Obtain exact-head Unity Mono real-player run; distinguish a Unity Player install/launch from synthetic APK/UnityFS fixtures.
4. Download and inspect the ARABIFY Debug APK from that exact source SHA: SHA-256, ZIP integrity, package/version/minSdk/targetSdk, ABIs/native libraries, model manifests and payload hashes, signature.
5. Prove first-install offline translation after restart and airplane mode for each shipped ABI; test absent/corrupt model and interrupted model upgrade.
6. Complete file-backed bounded UnityFS rewriting, low-disk/cancellation/concurrent-source-mutation tests, and issue #6 legal-fixture round-trip evidence.
7. Finish Split APK targeting and clean-emulator PackageInstaller acceptance under issue #3.
8. Complete font provenance and actual visual RTL/shaping/fallback/line-wrap evidence.
9. Keep IL2CPP, Unreal PAK/IoStore, broad Godot, cross-engine RTL, and resumable checkpoints explicitly unsupported/incomplete until independently proven.

### Best next action

Prioritize the outstanding CodeQL high-severity alert, then trigger Android and Unity Mono CI on a source-code change (not another docs-only commit). This run did not have a workflow-dispatch capability or local Android SDK/Gradle execution, so no source-code patch, local test, APK build, or APK inspection is claimed.
