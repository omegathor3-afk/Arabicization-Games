# ARABIFY daily engineering status — 2026-12-22

## Scope and branch safety

- Repository: `omegathor3-afk/Arabicization-Games`
- Allowed branch: `feat/unity-mono-streamingassets`
- Exact head inspected through Draft PR #2: `6e951460e798c511c070b46c44293d66d1f65ed4`
- Head commit: `docs: record exact-head ARABIFY verification status`
- No source-code modification, merge, base retarget, main update, Release/Production publication, or destructive operation was performed in this audit.

## Exact-head Actions evidence

Queried workflow runs by the exact SHA above (not by branch name or historical commit):

| Workflow | Run ID | Result |
|---|---:|---|
| CodeQL and secret scanning (push) | 50763765702 | success |
| CodeQL and secret scanning (pull_request) | 50763774132 | success |
| Unciv locale slot CI | 50763765707 | success |
| Andor's Trail resources CI | 50763765709 | success |
| Mindustry locale slot CI | 50763765736 | success |

All five returned runs completed successfully. Their job summaries show successful checkout, build/test or emulator steps, and report upload steps where applicable. **No Android CI or Unity Mono real-player run was returned for this SHA**, so no current-head APK, JUnit XML totals, model package inspection, UnityFS round-trip report, or real-player launch result is claimed here. A green set of path-specific workflows is not a substitute for those missing gates.

## Current capability evidence and limits

The repository's existing handoff records the following bounded implementation, which must continue to be described narrowly:

- Android APK import, default Android string-resource localization, backup/restore, rebuild and signing verification.
- Unity Mono StreamingAssets text handling and a narrowly schema-gated UnityFS TextAsset (class ID 49) rewrite path; unknown/ambiguous schemas and unsupported streams remain untouched.
- UnityFS writer uses file-backed intermediate streams and bounded LZ4 chunks; device-level peak-RSS, low-storage and adversarial concurrent-input behavior remain gates.
- Bundled Bergamot English-to-Arabic model and an earlier exact-head airplane-mode test are documented, but this SHA has no fresh Android workflow evidence.
- Split APK checks cover selected metadata and a synthetic install path; do not imply complete coverage of every ABI/density/language/feature split combination.
- IL2CPP, Unreal PAK/IoStore, broad cross-engine RTL/font layout, and resumable operations remain unsupported or incomplete.

## Today's review findings

1. **CI coverage gap:** the exact-head run set lacks the Android CI and Unity Mono workflow. Dispatch or otherwise trigger those existing workflows on this SHA before relying on prior APK/test evidence.
2. **Unity Mono acceptance gap:** issue #6 remains open. Prior synthetic fixtures are not a substitute for a legally redistributable Unity Mono Player install/launch after localization, ideally on a compatible ARM device.
3. **Safety gate:** retain read-only inspection as the default. Keep LZMA block-info rewriting, encrypted bundles, external resource streams, unresolved TypeTrees, and ambiguous object schemas fail-closed.
4. **Product honesty:** no universal Unity, IL2CPP, Unreal, or full RTL support claim is justified by engine detection or a green unrelated emulator lane.

## Persistent backlog (ordered)

- [ ] Trigger and inspect Android CI on exact head `6e951460e798c511c070b46c44293d66d1f65ed4`: parse every JUnit XML suite (tests/failures/errors/skipped), lint, instrumentation, APK artifact and signature.
- [ ] Trigger and inspect Unity Mono real-player workflow on the same SHA; verify fixture provenance and distinguish synthetic bundle tests from actual player launch.
- [ ] Complete issue #6's safe object-level localization corpus: round-trip unchanged fixtures, translated object verification, stable object IDs/references, and byte-identical unrelated payloads.
- [ ] Add adversarial disk-full, bounded-memory, cancellation/cleanup and concurrent-source-mutation tests for UnityFS file-backed rewriting.
- [ ] Expand Split APK requiredSplitTypes/splitTypes validation for ABI, density, language and feature dependencies.
- [ ] Verify offline model lifecycle on a fresh install: integrity, restart, airplane-mode translation, missing/corrupt model recovery and atomic update.
- [ ] Complete font provenance and visual shaping tests (Arabic joining, diacritics, mixed RTL/LTR, fallback and wrapping); do not equate glyph coverage with correct rendering.
- [ ] Keep IL2CPP and Unreal read-only/unsupported until independent parsers, fixtures and round-trip/runtime evidence exist.
- [ ] Add safe resume checkpoints only after each checkpoint can validate its input/output hashes; cancellation is not resume.

## Next action

The highest-value next action is to obtain exact-head Android + Unity Mono CI evidence and then implement the next narrowly supported Unity SerializedFile object case only where a real fixture and byte-preservation test exist. Do not broaden rewrite support speculatively.
