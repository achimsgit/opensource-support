# Branding and localization

## Native styling

The default palette follows the current light/dark system mode and uses accessible dark-on-light/light-on-dark text and button contrast. Hosts can override background, foreground, accent and onAccent using ARGB integers; keep their contrast adequate and verify disabled/focus states. Pass a local Typeface and optional local Drawable for the studio logo. No font/logo download occurs.

```java
SupportStyle style = new SupportStyle(
    0xff111827, 0xfff3f4f6, 0xff93c5fd, 0xff111827,
    android.graphics.Typeface.DEFAULT, getDrawable(R.drawable.studio_logo));
SupportUi support = SupportUi.from(this, style);
```

Omit any override using null; `SupportStyle.system()` follows the system. The optional logo is decorative because studio/alias are also rendered as text; keep the logo free of essential instructions. No logo is shipped by default. The four original icons are MIT licensed under this repository's LICENSE; they are not provider trademarks. Android vectors and framework-neutral SVGs represent the same original shapes. Keep both in sync when changing icons.

Change `supportIcon` to beer, coffee, tea or heart. The compact action uses the vector icon plus localized text (rather than relying on emoji rendering). The beer button is the visual equivalent of “🍺 Buy me a beer”. Coffee, tea and heart use non-alcoholic headline/appeal/footer defaults. Localized button/footer overrides are optional. `showHumorousMessage=false` removes the footer. Use `ProductKind.APP` for non-game wording.

## Translation workflow

`translations/en.json` is the canonical key set and fallback. All user-facing copy, including demo copy, errors and accessibility descriptions, belongs in translation resources; public branding/config values are the deliberate exception. Android resource generation merges missing translated keys from English, escapes Android/XML characters, sorts keys and emits UTF-8. Never insert visible strings into Java logic.

To add a language: copy en.json to a new base-language filename such as nl.json, translate values, retain existing keys, add the language to enabledLanguages, then build/test. No UI source change is required. Do not edit generated resources. Unknown keys fail the build; the contract tests require all five initial translations to be complete. Partially translated newly added languages can fall back per key.

System/app language subtags match their base language (de-AT -> de). A disabled/unknown language uses defaultLanguage, normally en. An individual missing translation uses English even if a different default language is configured. Explicit localized overrides use the requested language, then the English override, then built-in copy. Recreate UI after a locale/theme configuration change.

## Accessibility and layout checks

Buttons use native semantics, an external-browser accessibility description, at least a 48dp touch target and scalable text. Full content is scrollable and text uses sp units; headings are marked for accessibility on API 28+. No animation, timers, popups or focus traps. The dialog has a translated Close action. The host handles screen navigation and window insets. Test TalkBack, keyboard/switch navigation, contrast, long translations, large font sizes and both orientations on your actual host app; passing automated layout assertions does not replace this review.
