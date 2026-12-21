# Permanent development rules

- Never introduce advertising, tracking, mandatory payments, subscriptions, premium-only functionality or gameplay advantages.
- Never introduce proprietary dependencies. Preserve F-Droid compatibility.
- Never expose private developer information, including Git author metadata. Use approved public pseudonyms only; do not inherit a personal Git identity for commits.
- Never integrate payment processing directly. Open a validated, static HTTPS support page in an external browser only following an explicit user action.
- Never add payment callbacks, authentication, payment status, remote configuration, identifiers or telemetry.
- Keep the module independent of individual applications and frameworks. Additional framework adapters require an explicit request.
- Maintain backward compatibility wherever possible. Use Semantic Versioning and pin dependencies/submodules.
- Update documentation whenever functionality changes; add meaningful tests for new functionality.
- All visible strings belong in translations. English is the fallback language.
- Keep production configuration disabled until its URL and public identity have been reviewed.
- Do not publish, upload, create external accounts or submit F-Droid metadata without explicit user approval.
- Run `python -m unittest discover -s tests -v`, `./gradlew test lint assembleRelease :android-demo:assembleDebug :android-demo:assembleAndroidTest`. Run device tests when a device is available; distinguish actual results from manual checks still pending.
- Never commit signing keys, local paths, generated output, personal data or payment credentials.

See docs/ARCHITECTURE.md, docs/INTEGRATION.md and docs/RELEASE_PROCESS.md before changing the public API.
