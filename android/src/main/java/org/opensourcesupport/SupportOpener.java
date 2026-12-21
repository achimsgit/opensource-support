package org.opensourcesupport;

import java.net.URI;

/** Browser handoff only; no payment result or connectivity checks. Call only from an explicit click. */
public final class SupportOpener {
    public enum Result { OPENED, DISABLED, NO_BROWSER }
    public interface BrowserGateway {
        /** False when there is no compatible/allowed browser. Must not append data. */
        boolean open(URI uri);
    }
    private SupportOpener() { }
    public static Result open(SupportConfig config, BrowserGateway browser) {
        if (config == null || !config.isAvailable()) return Result.DISABLED;
        return browser != null && browser.open(URI.create(config.supportUrl)) ? Result.OPENED : Result.NO_BROWSER;
    }
}
