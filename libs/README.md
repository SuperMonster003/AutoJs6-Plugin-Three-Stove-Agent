# Host protocol AAR staging

This directory contains the exact, hash-locked AutoJs6 host API distribution consumed by the
plugin. Gradle never resolves host artifacts from sibling repositories or from `mavenLocal()`.

Before any Gradle configuration, stage the audited **release** artifacts named exactly:

- `common-plugin-api.aar` (host module `plugin-api/common-plugin-api`: `PluginInfo`, `IPluginInfoProvider`, shared plugin constants, and since 1.4.0 the settings transfer contract v1 with `PluginSettingsTransferProvider`, roadmap P20)
- `host-capability-api.aar` (host module `plugin-api/host-capability-api`, shared capability broker contract V1)
- `three-stove-agent-api.aar` (host module `plugin-api/three-stove-agent-api`, 3-Stove Agent control plane and model broker contract V2)
- `speech-api.aar` (host module `plugin-api/speech-api`, speech plugin contract V3: `ISpeechPlugin`, `ISpeechSession`, the wake and session callbacks and their constants; the resident listener binds 3-Macaw Speech with it, roadmap D69 / D74 / D98)

Current provenance: the first three release AARs were assembled together from AutoJs6 6.8.0 / 5298,
host commit `86d9bfa26b`, on 2026-09-27. `speech-api.aar` (roadmap D69, 2026-10-17) is byte-identical to the
copy 3-Macaw Speech stages: `:plugin-api:speech-api:assembleRelease` from the host sources of commit
`1d6280bf8` (6.8.0, build 5451), which introduces the module (contract version 1). It is a later host build
than the other three; it only needs `PluginInfo` from `common-plugin-api`, which is unchanged between the two
builds (the module only gained capability key constants). All four move to the published 6.8.0 build together.
Since 1.4.0 (roadmap P20, 2026-11-05) `common-plugin-api.aar` is version 1.1.1, the release artifact of host
commit `1676e7489d` built on 2026-11-05 (unsigned), which adds the settings transfer contract v1 and, over 1.1.0, the
import purpose (`PURPOSE_IMPORT`, `PURPOSE_UNDO`, `Request.isUndo`, D97). It only adds classes and members: `javap` shows the same signatures and constants for the 11 classes of the `86d9bfa26b` build, except
that `PluginCapabilityKeys` gains `SUPPORTED_ABIS`, so the other three AARs keep working with it. License and individual hashes are in
`../THIRD_PARTY_NOTICES.md` and `../locks/host-api-aars.lock`.
Since 1.4.1 (roadmap P22, host feedback-680 P3.5 / Q13 = B, 2026-11-05) `three-stove-agent-api.aar` is the release artifact
of host commit `c8f814c5de` built on 2026-11-05 (unsigned; the module sources are unchanged since `8e3dfa3237`). It adds the
ordered attach reply constants (`ThreeStoveAgentActions.ATTACH_RESULT_ANSWERED`, `ATTACH_REPLY_ACCEPTED`, `META_ATTACH_REPLY`)
and the unavailable reason codes (`ThreeStoveAgentContract.UNAVAILABLE_REASON_*`, `UNAVAILABLE_REASONS`); `javap` shows the
same signatures and constants for every other class of the `86d9bfa26b` build, and the contract version stays 2.
Since 1.4.1 build 445 (roadmap P23, host issue #589, 2026-11-06) `three-stove-agent-api.aar` is the release artifact of
host commit `52ba898be7` built on 2026-11-06 (unsigned). It adds `ThreeStoveAgentContract.UNAVAILABLE_REASON_ROOTS_REJECTED`
(also listed in `UNAVAILABLE_REASONS`), the reason the host now answers at once when the configured script directories are
not accepted; `javap` shows no other change over the `c8f814c5de` build, and the contract version stays 2.

Since 1.5.0 (roadmap P26 / D98, 2026-11-28) `speech-api.aar` is the release artifact of host commit `1b95cc0201`
(2026-11-06, 6.8.1, contract version 3), byte-identical to the copies 3-Macaw Speech and 3-Stone AI stage (51,621 bytes). It
only appends to version 1: `ISpeechWakeCallback.onPaused` / `onResumed`, `ISpeechResidentObserver`, `CALL_VERSION_3`, the
version 3 features and the `background` option. `SpeechContract.CONTRACT_VERSION` became 3, so the resident listener no
longer stamps its requests with it: a request of version 1 carries `CALL_VERSION_1`, and only the background wake session
of 3-Macaw Speech 1.6.0 and later carries `CALL_VERSION_3` (3-Macaw Speech 1.5.0 and earlier refuse a version they do not
know). The minimum host version does not change: Stove binds 3-Macaw Speech directly.

Record the lowercase SHA-256 of every staged artifact in `../locks/host-api-aars.lock`.
`app/build.gradle.kts` rejects missing files, debug artifacts, placeholder hashes, extra lock
entries, and digest mismatches during configuration.

All artifacts are release builds of the host modules and depend on `common-plugin-api.aar`
(the `PluginInfo` parcelable), so they must come from the same host contract line (6.8.0). When the
host contract changes, restage every artifact and extend the lock file in the same commit.

Do not commit locally assembled debug AARs or rename debug outputs to bypass this policy.
