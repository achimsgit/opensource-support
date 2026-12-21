package org.opensourcesupport;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Offline syntax/provider checks only. Does not resolve DNS or follow redirects. */
public final class SupportUrl {
    private SupportUrl() { }

    public static boolean isValid(String value, String provider, Map<String, List<String>> providers) {
        if (value == null || value.length() > 2048 || !value.equals(value.trim()) ||
                providers == null || !providers.containsKey(provider)) return false;
        for (char c : value.toCharArray()) if (c < 33 || c > 126) return false;
        String upper = value.toUpperCase(Locale.ROOT);
        for (String token : new String[]{"YOUR_", "PLACEHOLDER", "CHANGEME", "REPLACE_ME"}) {
            if (upper.contains(token)) return false;
        }
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            if (!"https".equals(uri.getScheme()) || host == null || uri.getRawUserInfo() != null ||
                    uri.getRawQuery() != null || uri.getRawFragment() != null ||
                    (uri.getPort() != -1 && uri.getPort() != 443) ||
                    uri.getRawPath() == null || uri.getRawPath().isEmpty() || "/".equals(uri.getRawPath())) return false;
            host = host.toLowerCase(Locale.ROOT);
            if (!host.matches("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)*\\.[a-z]{2,63}")) return false;
            for (String suffix : new String[]{"localhost", "invalid", "test", "local", "example", "example.com", "example.net", "example.org"}) {
                if (host.equals(suffix) || host.endsWith("." + suffix)) return false;
            }
            if ("custom".equals(provider)) return true;
            for (String allowed : providers.get(provider)) {
                if (allowed.startsWith("*.") ? host.endsWith(allowed.substring(1)) : host.equals(allowed)) return true;
            }
        } catch (URISyntaxException ignored) {
            return false;
        }
        return false;
    }
}
