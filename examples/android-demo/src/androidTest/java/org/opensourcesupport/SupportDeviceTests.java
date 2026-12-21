package org.opensourcesupport;

import android.app.Instrumentation;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Platform-only device suite, no third-party runner. Never opens a website or makes a payment. */
public final class SupportDeviceTests extends Instrumentation {
    private int checks;
    private Activity activity;
    private void check(boolean value, String message) { checks++; if (!value) throw new AssertionError(message); }
    @Override public void onCreate(Bundle arguments) { super.onCreate(arguments); start(); }
    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Intent launch = new Intent().setClassName(getTargetContext(), "org.opensourcesupport.demo.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity = startActivitySync(launch);
            runOnMainSync(this::testViews);
            runOnMainSync(() -> activity.finish());
            result.putString("stream", "PASS: " + checks + " native assertions; no provider contacted\n");
            result.putInt("checks", checks);
            finish(Activity.RESULT_OK, result);
        } catch (Throwable failure) {
            if (activity != null) runOnMainSync(() -> activity.finish());
            result.putString("stream", "FAIL: " + failure.toString() + "\n");
            finish(Activity.RESULT_CANCELED, result);
        }
    }
    private void testViews() {
        try {
            Context context = activity;
            String json;
            try (InputStream input = context.getAssets().open("support-preview.json")) { json = read(input); }
            String registry = SupportResources.read(context, R.raw.oss_support_providers);
            SupportConfig config = SupportConfig.parse(json, registry, new HashSet<>(Arrays.asList("en", "de", "fr", "it", "es")));
            check(config.isAvailable(), "preview fixture should validate");
            SupportUi disabled = new SupportUi(context, SupportConfig.disabled(), SupportStyle.system(), uri -> { throw new AssertionError("disabled browser"); });
            check(disabled.createCompactButton().getVisibility() == View.GONE, "disabled support hidden");
            check(!disabled.createCompactButton().isEnabled(), "disabled button nonactionable");
            check(disabled.createScreen(SupportUi.ProductKind.APP).getChildCount() == 1, "disabled screen still renders offline");
            for (String lang : new String[]{"en", "de", "fr", "it", "es", "ja"}) {
                Configuration cfg = new Configuration(context.getResources().getConfiguration()); cfg.setLocale(Locale.forLanguageTag(lang));
                Context localized = context.createConfigurationContext(cfg);
                AtomicInteger calls = new AtomicInteger();
                SupportUi ui = new SupportUi(localized, config, SupportStyle.system(), uri -> { calls.incrementAndGet(); return true; });
                View screen = ui.createScreen(SupportUi.ProductKind.GAME);
                check(calls.get() == 0, "render must not invoke browser");
                check(screen.getBackground() != null, "light/dark background present");
                Button button = ui.createCompactButton();
                check(button.isEnabled() && button.getVisibility() == View.VISIBLE, "enabled compact button");
                check(button.getContentDescription().length() > button.getText().length(), "accessible external action description");
                check(button.getMinimumHeight() >= Math.round(48 * context.getResources().getDisplayMetrics().density), "48dp touch target");
                button.performClick(); check(calls.get() == 1, "exactly one handoff after explicit click");
                check(ui.createScreen(SupportUi.ProductKind.APP).getChildCount() == 1, "non-game variant");
                if ("ja".equals(lang)) check(button.getText().toString().equals("Buy me a beer"), "unsupported language falls back to English");
                if ("de".equals(lang)) check(button.getText().toString().equals("Spendier mir ein Bier"), "German strings");
            }
            for (int night : new int[]{Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES}) {
                Configuration cfg = new Configuration(context.getResources().getConfiguration()); cfg.uiMode = (cfg.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night; cfg.fontScale = 2;
                Context themed = context.createConfigurationContext(cfg);
                SupportUi ui = new SupportUi(themed, config, SupportStyle.system(), uri -> false);
                View screen = ui.createScreen(SupportUi.ProductKind.GAME);
                screen.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY));
                screen.layout(0, 0, 320, 480);
                check(screen.getMeasuredHeight() == 480, "small viewport / large font layout");
                check(ui.createCompactButton().performClick(), "missing browser handled without crash");
            }
            JSONObject nonBeer = new JSONObject(json).put("supportIcon", "tea").put("showHumorousMessage", false);
            SupportConfig tea = SupportConfig.parse(nonBeer.toString(), registry, new HashSet<>(Arrays.asList("en", "de", "fr", "it", "es")));
            Configuration english = new Configuration(context.getResources().getConfiguration()); english.setLocale(Locale.ENGLISH);
            Context en = context.createConfigurationContext(english);
            SupportUi teaUi = new SupportUi(en, tea, new SupportStyle(Color.BLACK, Color.WHITE, Color.WHITE, Color.BLACK, null, null), uri -> false);
            String teaText = collectText(teaUi.createScreen(SupportUi.ProductKind.APP));
            check(teaText.contains("Optional support.") && !teaText.toLowerCase(Locale.ROOT).contains("beer") && !teaText.contains("keyboard"), "non-alcoholic copy and hidden humor");
            AtomicInteger dialogCalls = new AtomicInteger();
            SupportUi dialogUi = new SupportUi(activity, config, SupportStyle.system(), uri -> { dialogCalls.incrementAndGet(); return true; });
            android.app.Dialog dialog = dialogUi.createDialog(SupportUi.ProductKind.GAME);
            check(!dialog.isShowing() && dialogCalls.get() == 0, "constructing dialog must not show it or navigate");
            dialog.show(); check(dialog.isShowing(), "explicit dialog show works with Activity context");
            String closeLabel = SupportResources.localized(activity, config).getString(R.string.oss_support_close);
            Button close = findButton(dialog.getWindow().getDecorView(), closeLabel);
            check(close != null, "translated close action present");
            close.performClick(); check(!dialog.isShowing() && dialogCalls.get() == 0, "close returns without browser");
            AtomicReference<Intent> observed = new AtomicReference<>();
            Context capture = new ContextWrapper(context) {
                @Override public void startActivity(Intent intent) { observed.set(intent); }
            };
            boolean available = new AndroidBrowserGateway(capture).open(java.net.URI.create(config.supportUrl));
            if (available) {
                Intent intent = observed.get(); check(intent != null, "native startActivity invoked");
                check((intent.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) == 0, "Activity context preserves its task for return navigation");
                if (Intent.ACTION_CHOOSER.equals(intent.getAction())) intent = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                check(Intent.ACTION_VIEW.equals(intent.getAction()), "external ACTION_VIEW");
                check(config.supportUrl.equals(intent.getDataString()), "URL unmodified");
                check(intent.getExtras() == null, "no tracking/referrer extras");
                check(intent.getPackage() != null, "browser package constrained");
            }
            AtomicReference<Intent> applicationIntent = new AtomicReference<>();
            Context applicationCapture = new ContextWrapper(context.getApplicationContext()) {
                @Override public void startActivity(Intent intent) { applicationIntent.set(intent); }
            };
            boolean applicationAvailable = new AndroidBrowserGateway(applicationCapture).open(java.net.URI.create(config.supportUrl));
            check(applicationAvailable == available, "Activity and application contexts discover the same browser");
            if (applicationAvailable) check((applicationIntent.get().getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0, "application context adds required task flag");
            Context missing = new ContextWrapper(context) {
                @Override public void startActivity(Intent intent) { throw new ActivityNotFoundException(); }
            };
            check(!new AndroidBrowserGateway(missing).open(java.net.URI.create(config.supportUrl)), "missing/removed browser returns false");
            Context denied = new ContextWrapper(context) {
                @Override public void startActivity(Intent intent) { throw new SecurityException(); }
            };
            check(!new AndroidBrowserGateway(denied).open(java.net.URI.create(config.supportUrl)), "restricted browser returns false");
        } catch (Exception exception) { throw new AssertionError(exception); }
    }
    private String collectText(View view) {
        StringBuilder text = new StringBuilder();
        if (view instanceof TextView) text.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) text.append(collectText(group.getChildAt(i)));
        }
        return text.toString();
    }
    private Button findButton(View view, String label) {
        if (view instanceof Button && ((Button) view).getText().toString().equals(label)) return (Button) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button match = findButton(group.getChildAt(i), label); if (match != null) return match;
            }
        }
        return null;
    }
    private static String read(InputStream input) throws java.io.IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream(); byte[] buffer = new byte[4096]; int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }
}
