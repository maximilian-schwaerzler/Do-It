# Release Checklist

Follow these steps in order when cutting a new release.

## 1. Pre-release checks

- [ ] All intended commits are merged to `master`
- [ ] `./gradlew check` passes clean (lint + unit tests)
- [ ] `./gradlew connectedAndroidTest` passes on an emulator
- [ ] Open translation pull requests are reviewed and merged

> [!WARNING]
> `connectedAndroidTest` runs on every connected device and uninstalls the app afterwards, which deletes its todos and settings. Disconnect any phone that has the app installed.

## 2. Version bump

Update the version in **both** of the following files:

| File                   | Field(s) to change                                                                      |
|------------------------|-----------------------------------------------------------------------------------------|
| `app/build.gradle.kts` | Increment `versionCode` by 1; set `versionName` to the new semver string                |
| `CITATION.cff`         | Set `version:` to match the new `versionName`; set `date-released:` to the release date |

## 3. Changelogs

Create `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` with the English release notes.

Other languages can be filled in with DeepL. This only adds missing files, so review the result before committing:

```bash
python tools/translate.py fastlane --api-key KEY de fr
```

## 4. Commit & tag

```bash
git add app/build.gradle.kts CITATION.cff fastlane/
git commit -m "chore: release v<versionName>"
git tag v<versionName>
git push && git push --tags
```

## 5. Build the release APK

Use the **F-Droid Build** run configuration in Android Studio, or:

```bash
docker compose run --rm fdroid-build
```

This produces a reproducible build using the F-Droid buildserver Docker image.
Verify the output at `app/build/outputs/apk/release/Do-It-release.apk`.

## 6. GitHub Release

- [ ] Create a GitHub Release for the new tag (`v<versionName>`)
- [ ] Paste the `en-US` changelog as the release description
- [ ] Attach `Do-It-release.apk`

## 7. Post-release

- [ ] Set `commit:` in `CITATION.cff` to the hash of the tagged release commit (`git rev-parse "v<versionName>^{commit}"`), then commit and push it as `chore: update commit hash for version <versionName> in CITATION.cff`
- [ ] F-Droid detects the new tag automatically via fastlane metadata — monitor the [F-Droid build status](https://monitor.f-droid.org/builds) page
- [ ] Confirm the new version appears on F-Droid (typically takes a few days)
