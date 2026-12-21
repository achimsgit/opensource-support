package org.opensourcesupport;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Explicitly mounted native support UI. Nothing is shown or opened automatically. */
public final class SupportUi {
    public enum ProductKind { GAME, APP }
    private final Context host, textContext;
    private final SupportConfig config;
    private final SupportStyle style;
    private final SupportOpener.BrowserGateway browser;
    private final int background, foreground, accent, onAccent;
    private final String language;

    public static SupportUi from(Context context) {
        return new SupportUi(context, SupportResources.load(context), SupportStyle.system(), new AndroidBrowserGateway(context));
    }

    public static SupportUi from(Context context, SupportStyle style) {
        return new SupportUi(context, SupportResources.load(context), style, new AndroidBrowserGateway(context));
    }

    public SupportUi(Context context, SupportConfig config, SupportStyle style) {
        this(context, config, style, new AndroidBrowserGateway(context));
    }

    /** Gateway injection is intended for tests; production hosts should use the default browser gateway. */
    public SupportUi(Context context, SupportConfig config, SupportStyle style, SupportOpener.BrowserGateway browser) {
        this.host = context; this.config = config == null ? SupportConfig.disabled() : config;
        this.style = style == null ? SupportStyle.system() : style; this.browser = browser;
        textContext = SupportResources.localized(context, this.config);
        language = textContext.getResources().getConfiguration().getLocales().get(0).getLanguage();
        boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        background = this.style.background != null ? this.style.background : Color.parseColor(dark ? "#111827" : "#FFFFFF");
        foreground = this.style.foreground != null ? this.style.foreground : Color.parseColor(dark ? "#F3F4F6" : "#172033");
        accent = this.style.accent != null ? this.style.accent : Color.parseColor(dark ? "#93C5FD" : "#164A8A");
        onAccent = this.style.onAccent != null ? this.style.onAccent : Color.parseColor(dark ? "#111827" : "#FFFFFF");
    }

    public boolean isAvailable() { return config.isAvailable(); }

    /** Hidden when disabled. Mount only in a user-selected menu/settings/about location. */
    public Button createCompactButton() {
        Button button = actionButton(label());
        button.setVisibility(isAvailable() ? View.VISIBLE : View.GONE);
        button.setEnabled(isAvailable());
        Drawable icon = host.getDrawable(iconId()).mutate();
        icon.setTint(onAccent); icon.setBounds(0, 0, dp(24), dp(24));
        button.setCompoundDrawablesRelative(icon, null, null, null);
        button.setCompoundDrawablePadding(dp(10));
        button.setContentDescription(label() + ". " + text(R.string.oss_support_external_short));
        button.setOnClickListener(view -> open());
        return button;
    }

    /** Complete scrollable screen. Disabled configuration is displayed without an actionable link. */
    public ScrollView createScreen(ProductKind kind) {
        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true); scroll.setBackgroundColor(background);
        LinearLayout content = new LinearLayout(host);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(24), dp(24), dp(24));
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (style.studioLogo != null) {
            ImageView logo = new ImageView(host);
            logo.setImageDrawable(style.studioLogo); logo.setAdjustViewBounds(true);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            content.addView(logo, new LinearLayout.LayoutParams(dp(96), dp(72)));
        }
        if (!isAvailable()) {
            content.addView(paragraph(text(R.string.oss_support_disabled), 18, false));
            return scroll;
        }
        boolean game = kind != ProductKind.APP;
        boolean beer = "beer".equals(config.supportIcon);
        int headline = game ? (beer ? R.string.oss_support_title_game_beer : R.string.oss_support_title_game_generic) :
            (beer ? R.string.oss_support_title_app_beer : R.string.oss_support_title_app_generic);
        content.addView(paragraph(text(headline), 28, true));
        content.addView(paragraph(text(R.string.oss_support_principles), 16, false));
        content.addView(paragraph(text(game ? R.string.oss_support_free_game : R.string.oss_support_free_app), 18, false));
        int appeal = game ? (beer ? R.string.oss_support_appeal_game_beer : R.string.oss_support_appeal_game_generic) :
            (beer ? R.string.oss_support_appeal_app_beer : R.string.oss_support_appeal_app_generic);
        content.addView(paragraph(text(appeal), 18, false));
        content.addView(paragraph(config.studioName + " · " + config.developerAlias, 16, false));
        content.addView(createCompactButton(), row());
        content.addView(paragraph(text(R.string.oss_support_voluntary), 16, false));
        content.addView(paragraph(text(R.string.oss_support_external_notice), 14, false));
        // Show the exact destination before the user chooses to leave the app.
        content.addView(paragraph(config.supportUrl, 14, false));
        if (config.showHumorousMessage) {
            String footer = SupportConfig.localizedOverride(config.humorousMessage, language,
                text(beer ? R.string.oss_support_humor_beer : R.string.oss_support_humor_generic));
            content.addView(paragraph(footer, 14, false));
        }
        return scroll;
    }

    /** Creates but does not show the dialog. The host calls show() only following a menu click. */
    public Dialog createDialog(ProductKind kind) {
        Dialog dialog = new Dialog(host);
        dialog.setTitle(text(R.string.oss_support_menu_label));
        LinearLayout frame = new LinearLayout(host); frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackgroundColor(background);
        frame.addView(createScreen(kind), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        Button close = actionButton(text(R.string.oss_support_close));
        close.setOnClickListener(view -> dialog.dismiss()); frame.addView(close, row());
        dialog.setContentView(frame);
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        });
        return dialog;
    }

    private void open() {
        SupportOpener.Result result = SupportOpener.open(config, browser);
        if (result != SupportOpener.Result.OPENED)
            Toast.makeText(host, text(result == SupportOpener.Result.NO_BROWSER ? R.string.oss_support_no_browser : R.string.oss_support_disabled), Toast.LENGTH_LONG).show();
    }
    private String label() {
        int id;
        switch (config.supportIcon) {
            case "beer": id = R.string.oss_support_button_beer; break;
            case "coffee": id = R.string.oss_support_button_coffee; break;
            case "tea": id = R.string.oss_support_button_tea; break;
            default: id = R.string.oss_support_button_heart;
        }
        return SupportConfig.localizedOverride(config.supportButtonLabel, language, text(id));
    }
    private int iconId() {
        switch (config.supportIcon) {
            case "beer": return R.drawable.oss_support_beer;
            case "coffee": return R.drawable.oss_support_coffee;
            case "tea": return R.drawable.oss_support_tea;
            default: return R.drawable.oss_support_heart;
        }
    }
    private String text(int id) { return textContext.getString(id); }
    private int dp(int value) { return Math.round(value * host.getResources().getDisplayMetrics().density); }
    private LinearLayout.LayoutParams row() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    private TextView paragraph(String value, int size, boolean heading) {
        TextView view = new TextView(host); view.setText(value); view.setTextSize(size); view.setTextColor(foreground);
        view.setPadding(0, dp(8), 0, dp(8)); view.setLayoutParams(row());
        view.setTypeface(style.typeface == null ? Typeface.DEFAULT : style.typeface, heading ? Typeface.BOLD : Typeface.NORMAL);
        if (heading && android.os.Build.VERSION.SDK_INT >= 28) view.setAccessibilityHeading(true);
        return view;
    }
    private Button actionButton(String value) {
        Button button = new Button(host); button.setText(value); button.setAllCaps(false);
        button.setTextSize(16); button.setMinHeight(dp(48)); button.setMinimumHeight(dp(48));
        button.setTextColor(onAccent); button.setBackgroundTintList(ColorStateList.valueOf(accent));
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        if (style.typeface != null) button.setTypeface(style.typeface);
        return button;
    }
}
