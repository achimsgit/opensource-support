package org.opensourcesupport;

import android.content.Context;
import android.content.res.Configuration;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Locale;

final class SupportResources {
    private SupportResources() { }
    static SupportConfig load(Context context) {
        try {
            String languages = context.getString(R.string.oss_support_available_languages);
            return SupportConfig.parse(read(context, R.raw.oss_support_config), read(context, R.raw.oss_support_providers),
                new HashSet<>(Arrays.asList(languages.split(","))));
        } catch (IOException | android.content.res.Resources.NotFoundException ignored) { return SupportConfig.disabled(); }
    }
    // Library ships all locales. AAB hosts must disable language splitting; see INTEGRATION.md.
    @android.annotation.SuppressLint("AppBundleLocaleChanges")
    static Context localized(Context context, SupportConfig config) {
        Configuration copy = new Configuration(context.getResources().getConfiguration());
        String requested = copy.getLocales().isEmpty() ? "en" : copy.getLocales().get(0).toLanguageTag();
        copy.setLocale(Locale.forLanguageTag(config.languageFor(requested)));
        return context.createConfigurationContext(copy);
    }
    static String read(Context context, int id) throws IOException {
        try (InputStream input = context.getResources().openRawResource(id); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > 32768) throw new IOException("Resource too large");
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
