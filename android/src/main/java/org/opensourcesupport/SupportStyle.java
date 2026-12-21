package org.opensourcesupport;

import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** Host branding overrides. Null colors follow system light/dark mode. */
public final class SupportStyle {
    public final Integer background, foreground, accent, onAccent;
    public final Typeface typeface;
    public final Drawable studioLogo;
    public SupportStyle(Integer background, Integer foreground, Integer accent, Integer onAccent,
                        Typeface typeface, Drawable studioLogo) {
        this.background = background; this.foreground = foreground; this.accent = accent;
        this.onAccent = onAccent; this.typeface = typeface; this.studioLogo = studioLogo;
    }
    public static SupportStyle system() { return new SupportStyle(null, null, null, null, null, null); }
}
