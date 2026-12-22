# Release process

Use Semantic Versioning. VERSION is the library release version. Breaking configuration/public API/URL-policy changes require deliberate versioning; for 0.x releases a minor version can be breaking and must be documented. Published releases and tags are immutable. Hosts pin a reviewed full commit or release tag; a gitlink always records an exact commit.

## Current source publication

The owner explicitly approved committing and pushing the project. Public source: [https://github.com/achimsgit/opensource-support](https://github.com/achimsgit/opensource-support), canonical branch `main`. This authorizes source publication; no release tag or binary release is created by that push. Keep the approved generic contributor commit identity and disabled support defaults.

## Before the first tagged release

1. Owner chooses an approved public studio, pseudonym, public Git author/committer identity, repository location and support profile. No personal identity is inferred from the workstation. MIT is selected for reusable source, documentation, translations and original artwork; preserve third-party notices.
2. Owner completes PRIVACY.md checks for the real profile, redirects, checkout, confirmation, receipts and statements. Do not activate real payments during automated tests.
3. Keep default example support disabled. A release of this library need not contain the owner's production profile; each host can supply its reviewed public config.
4. Verify no local files, generated reports, signing keys, credentials, private metadata or personal screenshots are staged. Inspect actual Git authors/committers. Local config and `.gradle/`/build output stay ignored.
5. Run all validation in TESTING.md. Check merged library/demo permissions and release runtime dependencies. Compare two clean library builds under the same toolchain; record exact limitations. Run device/browser and accessibility checks before claiming them.
6. Review CHANGELOG and validation report; use one VERSION and a corresponding proposed `v0.1.0` tag.

## Public identity for commits

These commands use intentionally non-personal placeholders. Replace them with an approved public alias/noreply identity before public use, or retain a clearly documented generic contributor identity. Never change global Git settings for this task.

```sh
git config --local user.name "opensource-support contributors"
git config --local user.email "contributors@opensource-support.invalid"
git config --local user.useConfigOnly true
git log --format='%h %an <%ae> | %cn <%ce>'
git diff --cached --check
```

The placeholder email is non-deliverable. A dedicated public security contact is still pending; use SECURITY.md for reporting guidance. Do not add a remote with a personal identity embedded in its URL. Git remote URLs, repository owner/account profiles and author/committer metadata are all public review surfaces.

## Authorized publication only

No external repository/account/upload/release is created automatically. **Publishing requires explicit owner approval**, as required by the project brief. After approval, create the approved public repository, add its HTTPS/SSH remote without embedded credentials, review source/history and push the source branch. Then create/push the immutable release tag and source release notes through the approved workflow. Do not publish a locally built debug demo as a production app.

```sh
# Only after explicit publication approval and passing the release review:
git tag -a v0.1.0 -m "opensource-support 0.1.0"
git push origin HEAD
git push origin v0.1.0
```

If the repository uses signed tags, use the owner's existing approved signing workflow; do not generate or expose private signing material. No Android signing key is needed to publish the source library. The demo release APK is unsigned; debug signing is local development tooling only.

## Updates and rollback

Update VERSION, documentation, contract/API tests and CHANGELOG. Hosts fetch the approved release, inspect changes, check out a specific tag/hash and commit the gitlink. Rolling back uses an earlier reviewed gitlink and a tested configuration compatible with that version. Do not modify previous published tags or silently rewrite production URLs. See INTEGRATION.md for commands.
