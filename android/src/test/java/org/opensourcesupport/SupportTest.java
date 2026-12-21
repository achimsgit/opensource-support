package org.opensourcesupport;

import org.json.JSONObject;
import org.json.JSONArray;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class SupportTest {
    private JSONObject json;
    private String registry;
    private final Set<String> languages = new HashSet<>(Arrays.asList("en", "de", "fr", "it", "es"));
    @Before public void setup() throws Exception {
        Path root = Path.of(System.getProperty("support.moduleRoot"));
        json = new JSONObject(new String(Files.readAllBytes(root.resolve("config/support.example.json")), StandardCharsets.UTF_8));
        registry = new String(Files.readAllBytes(root.resolve("config/providers.json")), StandardCharsets.UTF_8);
    }
    private SupportConfig config() { return SupportConfig.parse(json.toString(), registry, languages); }
    private Set<String> keys() {
        Set<String> result = new HashSet<>(); json.keys().forEachRemaining(result::add); return result;
    }
    private void enable() throws Exception {
        json.put("studioName", "Public Studio").put("developerAlias", "Public Alias").put("supportEnabled", true)
            .put("supportUrl", "https://buymeacoffee.com/public-profile");
    }
    @Test public void shippedConfigIsValidButDisabled() { assertTrue(config().isConfigurationValid()); assertFalse(config().isAvailable()); }
    @Test public void validProductionConfigIsAvailable() throws Exception { enable(); assertTrue(config().isAvailable()); }
    @Test public void missingAndCorruptConfigFailClosed() {
        for (String value : new String[]{null, "", "{", "[]", "{}", "null"}) assertFalse(SupportConfig.parse(value, registry, languages).isAvailable());
        assertFalse(SupportConfig.parse(json.toString(), null, languages).isConfigurationValid());
    }
    @Test public void allMissingFieldsAreRejected() throws Exception {
        for (String key : keys()) {
            JSONObject changed = new JSONObject(json.toString()); changed.remove(key);
            assertFalse(key, SupportConfig.parse(changed.toString(), registry, languages).isConfigurationValid());
        }
    }
    @Test public void wrongTypesAndUnknownKeysAreRejected() throws Exception {
        for (String key : keys()) {
            JSONObject changed = new JSONObject(json.toString()); changed.put(key, JSONObject.NULL);
            assertFalse(key, SupportConfig.parse(changed.toString(), registry, languages).isConfigurationValid());
        }
        json.put("apiKey", "not-allowed"); assertFalse(config().isConfigurationValid());
    }
    @Test public void versionMustBeSupported() throws Exception { json.put("schemaVersion", 2); assertFalse(config().isConfigurationValid()); }
    @Test public void enabledPlaceholderIsRejected() throws Exception { json.put("supportEnabled", true); assertFalse(config().isAvailable()); }
    @Test public void studioAndAliasMustBeConfigured() throws Exception {
        enable(); json.put("studioName", "YOUR_STUDIO_NAME"); assertFalse(config().isAvailable());
        enable(); json.put("developerAlias", ""); assertFalse(config().isAvailable());
    }
    @Test public void urlRejectsUnsafeVariants() throws Exception {
        enable();
        String[] unsafe = {"http://buymeacoffee.com/person", "javascript:alert(1)", "file:///tmp/x", "intent://buymeacoffee.com/x",
            "https://buymeacoffee.com.evil.org/person", "https://evil.org/buymeacoffee.com", "https://buymeacoffee.com@evil.org/p",
            "https://person:password@buymeacoffee.com/p", "https://buymeacoffee.com/p?app=game", "https://buymeacoffee.com/p#device",
            "https://buymeacoffee.com:444/p", "https://buymeacoffee.com/", "https://buymeacoffee.com/YOUR_USERNAME",
            " https://buymeacoffee.com/person", "https://buymeacoffee.com/person\n", "https://buymeacoffee.com/ä", "https://buymeacoffee.com\\@evil.org/p"};
        for (String url : unsafe) { json.put("supportUrl", url); assertFalse(url, config().isAvailable()); }
    }
    @Test public void customRequiresPublicHttpsPage() throws Exception {
        enable(); json.put("supportProvider", "custom");
        for (String url : new String[]{"https://localhost/p", "https://127.0.0.1/p", "https://192.168.1.1/p", "https://[::1]/p",
            "https://support.invalid/p", "https://foo.local/p", "https://example.com/p", "https://sub.example.org/p"}) {
            json.put("supportUrl", url); assertFalse(url, config().isAvailable());
        }
        json.put("supportUrl", "https://donations.public-studio.org/support"); assertTrue(config().isAvailable());
    }
    @Test public void providerChangesNeedOnlyConfig() throws Exception {
        enable();
        String[][] cases = {{"ko-fi", "ko-fi.com/public-alias"}, {"liberapay", "liberapay.com/public-alias"},
            {"opencollective", "opencollective.com/public-alias"}, {"stripe", "buy.stripe.com/public-link"},
            {"paypal", "paypal.me/public-alias"}, {"itchio", "public-alias.itch.io/support"}};
        for (String[] entry : cases) { json.put("supportProvider", entry[0]); json.put("supportUrl", "https://" + entry[1]); assertTrue(entry[0], config().isAvailable()); }
    }
    @Test public void unknownProviderAndIconAreRejected() throws Exception {
        json.put("supportProvider", "unknown"); assertFalse(config().isConfigurationValid());
        setup(); json.put("supportIcon", "unlicensed-logo"); assertFalse(config().isConfigurationValid());
    }
    @Test public void localizedFallbackAndRegions() throws Exception {
        assertEquals("de", config().languageFor("de-AT")); assertEquals("fr", config().languageFor("fr_CA"));
        assertEquals("en", config().languageFor("ja")); assertEquals("en", config().languageFor(null));
        json.put("defaultLanguage", "it"); assertEquals("it", config().languageFor("xx"));
        json.put("supportButtonLabel", new JSONObject().put("en", "Support this project").put("de", "Projekt unterstützen"));
        assertEquals("Projekt unterstützen", SupportConfig.localizedOverride(config().supportButtonLabel, "de", "fallback"));
        assertEquals("Support this project", SupportConfig.localizedOverride(config().supportButtonLabel, "es", "fallback"));
        assertEquals("fallback", SupportConfig.localizedOverride(config().humorousMessage, "es", "fallback"));
    }
    @Test public void languageSettingsAreValidated() throws Exception {
        for (JSONArray values : new JSONArray[]{new JSONArray(), new JSONArray("[\"de\"]"), new JSONArray("[\"en\",\"en\"]"), new JSONArray("[\"en\",\"xx\"]")}) {
            json.put("enabledLanguages", values); assertFalse(config().isConfigurationValid());
        }
    }
    @Test public void localizedOverridesAreValidated() throws Exception {
        json.put("supportButtonLabel", new JSONObject().put("xx", "Support")); assertFalse(config().isConfigurationValid());
        json.put("supportButtonLabel", new JSONObject().put("en", " ")); assertFalse(config().isConfigurationValid());
    }
    @Test public void disabledSupportNeverInvokesBrowser() {
        AtomicInteger calls = new AtomicInteger();
        assertEquals(SupportOpener.Result.DISABLED, SupportOpener.open(config(), uri -> { calls.incrementAndGet(); return true; }));
        assertEquals(SupportOpener.Result.DISABLED, SupportOpener.open(null, null)); assertEquals(0, calls.get());
    }
    @Test public void explicitHandoffUsesUnmodifiedStaticUrl() throws Exception {
        enable(); AtomicReference<URI> received = new AtomicReference<>();
        SupportConfig loaded = config(); assertNull(received.get());
        assertEquals(SupportOpener.Result.OPENED, SupportOpener.open(loaded, uri -> { received.set(uri); return true; }));
        assertEquals(json.getString("supportUrl"), received.get().toString());
        assertNull(received.get().getQuery()); assertNull(received.get().getFragment());
    }
    @Test public void missingBrowserDoesNotBlockHost() throws Exception {
        enable(); assertEquals(SupportOpener.Result.NO_BROWSER, SupportOpener.open(config(), uri -> false));
        assertEquals(SupportOpener.Result.NO_BROWSER, SupportOpener.open(config(), null)); assertTrue(config().isAvailable());
    }
    @Test public void offlineNeedsNoNetworkState() throws Exception {
        enable(); // No connectivity collaborator exists: support rendering/config do not depend on network availability.
        assertTrue(config().isAvailable()); assertEquals(SupportOpener.Result.OPENED, SupportOpener.open(config(), uri -> true));
    }
    @Test public void collectionsAreImmutable() {
        assertThrows(UnsupportedOperationException.class, () -> config().enabledLanguages.add("xx"));
        assertThrows(UnsupportedOperationException.class, () -> config().supportButtonLabel.put("en", "changed"));
    }
}
