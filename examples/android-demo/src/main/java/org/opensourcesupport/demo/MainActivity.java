package org.opensourcesupport.demo;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.content.res.Configuration;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.WindowInsets;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import org.opensourcesupport.SupportUi;
import org.opensourcesupport.SupportConfig;
import org.opensourcesupport.SupportStyle;
import org.opensourcesupport.R;

public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) { super.onCreate(state); menu(); }

    public void menu() {
        LinearLayout content = column();
        content.addView(copy(R.string.oss_support_demo_title, 25));
        content.addView(copy(R.string.oss_support_demo_info, 17));
        add(content, R.string.oss_support_demo_game, view -> page(SupportUi.ProductKind.GAME, true));
        add(content, R.string.oss_support_demo_app, view -> page(SupportUi.ProductKind.APP, true));
        add(content, R.string.oss_support_demo_dialog, view -> preview().createDialog(SupportUi.ProductKind.GAME).show());
        content.addView(copy(R.string.oss_support_demo_compact, 16));
        content.addView(preview().createCompactButton());
        add(content, R.string.oss_support_demo_production, view -> page(SupportUi.ProductKind.GAME, false));
        ScrollView scroll = new ScrollView(this); scroll.addView(content); mount(scroll);
    }

    public SupportUi preview() {
        try {
            String json;
            try (InputStream input = getAssets().open("support-preview.json")) { json = read(input); }
            String providers;
            try (InputStream input = getResources().openRawResource(R.raw.oss_support_providers)) { providers = read(input); }
            SupportConfig config = SupportConfig.parse(json, providers, new HashSet<>(Arrays.asList("en", "de", "fr", "it", "es")));
            // Deliberately never invokes a browser. This profile is a fictional preview fixture.
            return new SupportUi(this, config, SupportStyle.system(), uri -> false);
        } catch (java.io.IOException exception) {
            return new SupportUi(this, SupportConfig.disabled(), SupportStyle.system(), uri -> false);
        }
    }

    private void page(SupportUi.ProductKind kind, boolean preview) {
        LinearLayout container = column();
        add(container, R.string.oss_support_close, view -> menu());
        if (preview) container.addView(copy(R.string.oss_support_demo_preview, 14));
        container.addView((preview ? preview() : SupportUi.from(this)).createScreen(kind),
            new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        mount(container);
    }
    private void mount(View view) {
        view.setOnApplyWindowInsetsListener((target, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                target.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            }
            return insets;
        });
        setContentView(view); view.requestApplyInsets();
    }
    private LinearLayout column() {
        LinearLayout view = new LinearLayout(this); view.setOrientation(LinearLayout.VERTICAL);
        view.setPadding(16, 16, 16, 16);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        view.setBackgroundColor(Color.parseColor(dark ? "#111827" : "#FFFFFF")); return view;
    }
    private TextView copy(int id, int size) {
        TextView view = new TextView(this); view.setText(id); view.setTextSize(size); view.setPadding(16, 12, 16, 12);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        view.setTextColor(Color.parseColor(dark ? "#F3F4F6" : "#172033")); return view;
    }
    private void add(LinearLayout parent, int id, View.OnClickListener listener) {
        Button button = new Button(this); button.setText(id); button.setAllCaps(false); button.setOnClickListener(listener);
        parent.addView(button);
    }
    private static String read(InputStream input) throws java.io.IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream(); byte[] buffer = new byte[4096]; int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }
}
