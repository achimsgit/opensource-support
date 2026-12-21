package org.opensourcesupport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Immutable local build configuration. Malformed input disables support. */
public final class SupportConfig {
    private static final Set<String> FIELDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "schemaVersion", "studioName", "developerAlias", "supportProvider", "supportUrl",
        "supportButtonLabel", "supportIcon", "supportEnabled", "defaultLanguage", "enabledLanguages",
        "showHumorousMessage", "humorousMessage")));
    public final String studioName, developerAlias, supportProvider, supportUrl, supportIcon, defaultLanguage;
    public final boolean supportEnabled, showHumorousMessage;
    public final List<String> enabledLanguages;
    public final Map<String, String> supportButtonLabel, humorousMessage;
    private final Map<String, List<String>> providers;
    private final boolean valid;

    private SupportConfig() {
        studioName = developerAlias = supportUrl = "";
        supportProvider = "custom"; supportIcon = "heart"; defaultLanguage = "en";
        supportEnabled = showHumorousMessage = valid = false;
        enabledLanguages = Collections.singletonList("en");
        supportButtonLabel = humorousMessage = Collections.emptyMap();
        providers = Collections.emptyMap();
    }

    private SupportConfig(JSONObject json, JSONObject registry, Set<String> availableLanguages) throws JSONException {
        Set<String> keys = new HashSet<>();
        json.keys().forEachRemaining(keys::add);
        require(keys.equals(FIELDS));
        Object schema = json.get("schemaVersion");
        require(schema instanceof Number && ((Number) schema).doubleValue() == 1);
        studioName = string(json, "studioName"); developerAlias = string(json, "developerAlias");
        supportProvider = string(json, "supportProvider"); supportUrl = string(json, "supportUrl");
        supportIcon = string(json, "supportIcon"); defaultLanguage = string(json, "defaultLanguage");
        supportEnabled = bool(json, "supportEnabled"); showHumorousMessage = bool(json, "showHumorousMessage");
        require(Arrays.asList("beer", "coffee", "tea", "heart").contains(supportIcon));
        Map<String, List<String>> p = new HashMap<>();
        Iterator<String> providerKeys = registry.keys();
        while (providerKeys.hasNext()) {
            String key = providerKeys.next();
            p.put(key, Collections.unmodifiableList(stringArray(registry.getJSONArray(key))));
        }
        providers = Collections.unmodifiableMap(p);
        require(providers.containsKey(supportProvider));
        List<String> languages = stringArray(json.getJSONArray("enabledLanguages"));
        require(!languages.isEmpty() && languages.size() == new HashSet<>(languages).size() &&
            availableLanguages.containsAll(languages) && languages.contains("en") && languages.contains(defaultLanguage));
        enabledLanguages = Collections.unmodifiableList(languages);
        supportButtonLabel = localized(json.getJSONObject("supportButtonLabel"), availableLanguages);
        humorousMessage = localized(json.getJSONObject("humorousMessage"), availableLanguages);
        if (supportEnabled) {
            require(SupportUrl.isValid(supportUrl, supportProvider, providers));
            for (String name : new String[]{studioName, developerAlias})
                require(!name.trim().isEmpty() && !name.toUpperCase(Locale.ROOT).contains("YOUR_"));
        }
        valid = true;
    }

    public static SupportConfig disabled() { return new SupportConfig(); }

    public static SupportConfig parse(String json, String providers, Set<String> availableLanguages) {
        if (json == null || providers == null || availableLanguages == null || json.length() > 32768 || providers.length() > 32768) return disabled();
        try { return new SupportConfig(new JSONObject(json), new JSONObject(providers), availableLanguages); }
        catch (JSONException | IllegalArgumentException exception) { return disabled(); }
    }

    public boolean isConfigurationValid() { return valid; }
    public boolean isAvailable() { return valid && supportEnabled && SupportUrl.isValid(supportUrl, supportProvider, providers); }

    /** Language subtags are matched by base language; unknown languages use the configured default. */
    public String languageFor(String requested) {
        if (requested != null) {
            String language = requested.toLowerCase(Locale.ROOT).split("[-_]", 2)[0];
            if (enabledLanguages.contains(language)) return language;
        }
        return defaultLanguage;
    }

    public static String localizedOverride(Map<String, String> values, String language, String fallback) {
        String value = values.get(language);
        if (value == null) value = values.get("en");
        return value == null ? fallback : value;
    }

    private static Map<String, String> localized(JSONObject json, Set<String> languages) throws JSONException {
        Map<String, String> result = new HashMap<>();
        Iterator<String> keys = json.keys();
        while (keys.hasNext()) {
            String key = keys.next(); String value = string(json, key);
            require(languages.contains(key) && !value.trim().isEmpty() && value.length() <= 1000);
            result.put(key, value);
        }
        return Collections.unmodifiableMap(result);
    }
    private static List<String> stringArray(JSONArray array) throws JSONException {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object value = array.get(i); require(value instanceof String); values.add((String) value);
        }
        return values;
    }
    private static String string(JSONObject json, String key) throws JSONException {
        Object value = json.get(key); require(value instanceof String && ((String) value).length() <= 2048);
        return (String) value;
    }
    private static boolean bool(JSONObject json, String key) throws JSONException {
        Object value = json.get(key); require(value instanceof Boolean); return (boolean) value;
    }
    private static void require(boolean value) { if (!value) throw new IllegalArgumentException("Invalid support configuration"); }
}
