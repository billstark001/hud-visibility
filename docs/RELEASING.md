# Releasing

CI validates the Gradle wrapper and GitHub Actions syntax, runs the Java and release-packaging tests,
builds all targets, and checks their injection points, metadata, dependencies and translations.
Release bundles include only distributable JARs.

## Prepare a version

1. Set `mod_version` in `gradle.properties` and add its nonempty section at the top of `CHANGELOG.md`.
2. Keep `gradle/targets.gradle` current. `writeTargetManifest` supplies the Minecraft matrix to release packaging and Modrinth automatically.
3. Run the checks below, commit, push `main`, and wait for CI to pass.

```powershell
python -m unittest discover -s tests/release -v
.\gradlew.bat testAll collectArtifacts writeTargetManifest --no-parallel
python scripts/prepare-release.py --tag v0.1.0
```

Replace the example tag with the version being released. Packaging rejects a mismatched tag/changelog,
a stale target manifest, missing JARs, or unexpected JARs. The `build/release/` directory contains the selected
runtime JARs, release notes, `SHA256SUMS`, and `manifest.json` with the source commit and per-file hashes.

## GitHub first

```powershell
git tag -a v0.1.0 -m "HUD Visibility v0.1.0"
git push origin v0.1.0
```

The **Release** workflow checks out the exact tag, validates it against the version and changelog, tests/builds once,
then publishes the JARs, checksums and manifest to GitHub. Pushing a `v*` tag publishes only to GitHub.
Mod versions with a suffix become GitHub prereleases. Stable versions become regular releases.
Only the GitHub publishing job has `contents: write`. The build receives no publishing secrets.

To retry an existing tag, run **Release → Run workflow**, enter its tag and leave `publish_modrinth` disabled.
This updates that tag's GitHub Release. Never move an already published tag to different code.

## Add a Minecraft series to an existing mod version

Keep `mod_version` unchanged and use a new tag of the form `mc-<major>.<minor>-v<mod_version>`.
Run the full build above before checking the supplemental bundle. For example, `mc-26.4-v0.1.0`
selects 26.4 and its numeric patch releases, including 26.4.1, for both loaders.
Packaging validates the full distribution and changelog, then limits the JARs, checksums, manifest,
release notes and Modrinth jobs to that series. A series with no stable targets fails validation.

```powershell
python scripts/prepare-release.py --tag mc-26.4-v0.1.0
```

Check `build/release/manifest.json` for previously published Minecraft/loader pairs before uploading.
Once the new commit passes CI, tag it and run **Release** manually. Pushing an `mc-*` tag alone does
not trigger publication. A single run creates a separate GitHub Release and can also publish to
Modrinth when configured below. Set `publish_modrinth=false` for GitHub only.

```powershell
git tag -a mc-26.4-v0.1.0 -m "HUD Visibility v0.1.0 for Minecraft 26.4 and 26.4.1"
git push origin mc-26.4-v0.1.0
gh workflow run release.yml -f tag=mc-26.4-v0.1.0 -f publish_modrinth=true
```

## Optional Modrinth publication

Create the Modrinth project separately. Configure these repository settings:

- Variable `MODRINTH_PROJECT_ID`: the project's ID or slug.
- Secret `MODRINTH_TOKEN`: a token permitted to create project versions.

Run **Release** manually for the existing tag with `publish_modrinth` enabled. For example:

```powershell
gh workflow run release.yml -f tag=v0.1.0 -f publish_modrinth=true
```

GitHub must publish successfully before the Modrinth jobs run. The jobs use the same verified build bundle,
with one version per Minecraft/loader pair, an exact game version, and client-side metadata.
Both loaders declare Cloth Config as required. Fabric additionally declares Fabric API as required and Mod Menu as optional.
An explicitly requested Modrinth run fails clearly if its project ID or token is missing; ordinary GitHub releases need neither.

Use `README_MODRINTH.md` for the project description. The local `scripts/build-modrinth.ps1` command only collects JARs; it never uploads them.
