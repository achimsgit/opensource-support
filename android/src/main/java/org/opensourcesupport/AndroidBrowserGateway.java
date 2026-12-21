package org.opensourcesupport;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ContextWrapper;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Parcelable;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Opens an installed browser, including user-installed browsers; never a payment deep-link app. */
public final class AndroidBrowserGateway implements SupportOpener.BrowserGateway {
    private final Context context;
    public AndroidBrowserGateway(Context context) { this.context = context; }

    @Override public boolean open(URI uri) {
        try {
            PackageManager manager = context.getPackageManager();
            Intent discovery = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER);
            Set<String> packages = new LinkedHashSet<>();
            for (ResolveInfo browser : manager.queryIntentActivities(discovery, 0)) {
                if (browser.activityInfo != null && browser.activityInfo.exported && browser.activityInfo.enabled)
                    packages.add(browser.activityInfo.packageName);
            }
            List<Intent> choices = new ArrayList<>();
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(uri.toASCIIString())).addCategory(Intent.CATEGORY_BROWSABLE);
            ResolveInfo preferred = manager.resolveActivity(view, PackageManager.MATCH_DEFAULT_ONLY);
            String preferredPackage = preferred != null && preferred.activityInfo != null ? preferred.activityInfo.packageName : "";
            for (String packageName : packages) {
                Intent candidate = new Intent(view).setPackage(packageName);
                if (manager.resolveActivity(candidate, PackageManager.MATCH_DEFAULT_ONLY) != null) choices.add(candidate);
            }
            if (choices.isEmpty()) return false;
            Intent chosen = null;
            for (Intent candidate : choices) if (preferredPackage.equals(candidate.getPackage())) chosen = candidate;
            if (chosen == null && choices.size() == 1) chosen = choices.get(0);
            if (chosen == null) {
                chosen = Intent.createChooser(choices.get(0), null);
                chosen.putExtra(Intent.EXTRA_INITIAL_INTENTS, choices.subList(1, choices.size()).toArray(new Parcelable[0]));
            }
            // No referrer, package IDs, device data, tracking extras or activity-for-result.
            // Preserve normal Back navigation for Activity hosts. Application contexts need a new task.
            Context owner = context;
            while (owner instanceof ContextWrapper && !(owner instanceof Activity)) {
                Context base = ((ContextWrapper) owner).getBaseContext();
                if (base == owner) break;
                owner = base;
            }
            if (!(owner instanceof Activity)) chosen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chosen);
            return true;
        } catch (ActivityNotFoundException | SecurityException exception) { return false; }
    }
}
