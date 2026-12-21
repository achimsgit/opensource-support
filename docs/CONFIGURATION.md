# Configuration contract v1

Canonical example: `config/support.example.json`. Machine-readable shape: `config/support.schema.json`. Unknown keys and wrong types are rejected; do not add private fields, remote toggles, pricing or tracking parameters. Configuration is local JSON, packaged at build time.

| Field | Meaning |
| --- | --- |
| schemaVersion | Integer 1. Future incompatible schemas require a major version decision. |
| studioName | Approved public studio name. No legal identity; do not assert name availability without checking it. |
| developerAlias | Approved public pseudonym. |
| supportProvider | Key from config/providers.json. |
| supportUrl | Static HTTPS profile/support page. No credentials, query, fragment, custom port, local IP or placeholder. |
| supportButtonLabel | Optional per-language overrides, e.g. `{ "en": "Support this project", "de": "Projekt unterstützen" }`. Empty object uses icon-specific translations. |
| supportIcon | beer, coffee, tea or heart. Default example: beer. |
| supportEnabled | Boolean. Default false. Enabling requires reviewed public branding and a valid production URL. |
| defaultLanguage | Enabled base language, en by default. Used for unsupported system/app languages. |
| enabledLanguages | Unique supported base-language list including en and defaultLanguage. Initially en/de/fr/it/es. |
| showHumorousMessage | Whether the footer is visible. Disable for a neutral presentation. |
| humorousMessage | Optional localized footer overrides. Empty object uses translated beer/generic copy. |

Fields are all required; maps can be empty. Localized overrides fall back to their English override, then the translated default. Strings have bounded lengths. The active URL must have a non-root path, so select a specific support page/profile, not a provider homepage. Unicode hostnames must be converted to reviewed ASCII/punycode explicitly. No URLs are shortened, rewritten or decorated automatically.

The validator checks syntax and configured host, not whether an account exists, is controlled by you, is anonymous, is a production rather than test-mode payment link, or redirects to another domain. Review these facts yourself before setting supportEnabled=true. A valid-looking URL alone is not proof of a real production account.

Build-time errors stop the build without printing the URL. Runtime parsing independently returns a disabled configuration for missing/malformed resources, unknown schema/provider/icon/languages or enabled invalid URLs. The disabled compact button is GONE and nonactionable; an explicitly opened disabled screen contains only the translated unavailable notice. Gameplay/app functionality is unaffected.

## Providers

Provider-specific hosts are in `config/providers.json`; switching between registered providers requires only changing the provider and URL. Adding a new provider may add its host mapping; no payment logic is needed. A custom HTTPS support page uses provider `custom`. It must have a public-looking DNS hostname and a path. Public DNS names can still resolve to private hosts or redirect; no network probing is performed.

This intentionally restrictive first version rejects all URL query parameters, including benign ones. If a provider can only supply a parameterized link, use your own static HTTPS support page linking to that checkout, or review and version an explicit policy change. Never blindly allow all query parameters or add device/app identifiers.

For one centrally maintained public studio profile across multiple apps, add a reviewed config/support.public.json to this module after owner approval and point host builds at vendor/opensource-support/config/support.public.json. Pin the module commit containing it in each app. Alternatively keep a host-specific public JSON file as described in INTEGRATION.md. The initial repository deliberately contains no production profile.
