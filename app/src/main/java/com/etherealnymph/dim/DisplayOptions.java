package com.etherealnymph.dim;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

/** Per-activity overrides. Never change the device's font or night mode. */
final class DisplayOptions {
    private static final int[] WIDTHS = {0, 360, 480, 720};
    private static final float[] SCALES = {1f, .90f, 1.15f, 1.30f};

    private DisplayOptions() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("display", Context.MODE_PRIVATE);
    }

    private static int option(Context c, String key, int count) {
        int value = prefs(c).getInt(key, 0);
        return value >= 0 && value < count ? value : 0;
    }

    static void apply(Activity a) {
        int mode = option(a.getBaseContext(), "theme", 3);
        int font = option(a.getBaseContext(), "font", SCALES.length);
        if (mode == 0 && font == 0) return;
        Configuration changes = new Configuration();
        if (mode != 0) changes.uiMode = mode == 2
                ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        if (font != 0) changes.fontScale = a.getBaseContext().getResources()
                .getConfiguration().fontScale * SCALES[font];
        a.applyOverrideConfiguration(changes);
    }

    static boolean dark(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context c, int n) {
        return Math.round(n * c.getResources().getDisplayMetrics().density);
    }

    // Android owns the actual task size. Clamp the content to the available
    // viewport in split screen, landscape and free-form windows.
    static void fit(View view) {
        Context c = view.getContext();
        int width = WIDTHS[option(c, "width", WIDTHS.length)];
        if (width == 0) return;
        View parent = (View) view.getParent();
        int limit = dp(c, width);
        parent.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            int available = r - l;
            if (available <= 0) return;
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) view.getLayoutParams();
            int target = Math.min(available, limit);
            if (lp.width != target) {
                lp.width = target;
                lp.gravity = Gravity.CENTER_HORIZONTAL;
                view.setLayoutParams(lp);
            }
        });
    }

    private static Spinner row(LinearLayout parent, int label, int values, int index) {
        Context c = parent.getContext();
        TextView heading = new TextView(c);
        heading.setText(label);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextSize(14);
        heading.setTextColor(dark(c) ? 0xFF91CBFF : 0xFF225AA9);
        heading.setPadding(0, dp(c, 12), 0, 0);
        parent.addView(heading);
        Spinner choices = new Spinner(c, Spinner.MODE_DIALOG);
        choices.setId(View.generateViewId());
        heading.setLabelFor(choices.getId());
        choices.setPromptId(label);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                c, values, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        choices.setAdapter(adapter);
        choices.setSelection(index);
        choices.setMinimumHeight(dp(c, 48));
        parent.addView(choices, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        return choices;
    }

    static String version(Context c) {
        try {
            String name = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            if (name != null && !name.isEmpty()) return name;
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {}
        return "unknown";
    }

    static TextView releaseInfo(Context c) {
        boolean chinese = "zh".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage());
        String pending = chinese ? "待确认" : "Unconfirmed";
        String version = version(c);
        if ("unknown".equals(version)) version = pending;
        String date = version.equals(c.getString(R.string.released_version))
                ? c.getString(R.string.released_date) : pending;
        TextView info = new TextView(c);
        info.setText((chinese ? "版本号  " : "Version  ") + version + (chinese ? "\n更新日期  " : "\nLast updated  ") + date);
        info.setTextSize(14);
        info.setLineSpacing(dp(c, 3), 1f);
        info.setPadding(0, dp(c, 10), 0, dp(c, 4));
        info.setTextColor(dark(c) ? 0xFFD2DDEF : 0xFF344860);
        return info;
    }

    static android.widget.Button authorButton(Activity a, Context c) {
        android.widget.Button link = new android.widget.Button(c, null, android.R.attr.borderlessButtonStyle);
        boolean chinese = "zh".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage());
        link.setAllCaps(false);
        link.setText((chinese ? "作者  " : "Author  ") + "Etherealnymph  ↗");
        link.setContentDescription(link.getText());
        link.setMinHeight(dp(c, 48));
        link.setOnClickListener(v -> {
            android.net.Uri homepage = android.net.Uri.parse("https://etherealnymph.github.io/web-projects/index.html");
            try {
                a.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, homepage));
            } catch (android.content.ActivityNotFoundException | SecurityException ex) {
                android.widget.Toast.makeText(a, homepage.toString(), android.widget.Toast.LENGTH_LONG).show();
            }
        });
        return link;
    }

    static AlertDialog show(Activity a) {
        AlertDialog.Builder builder = new AlertDialog.Builder(a, R.style.DisplayDialog);
        builder.setIcon(R.drawable.app_mark);
        Context c = builder.getContext();
        ScrollView scroll = new ScrollView(c);
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(c, 24), 0, dp(c, 24), dp(c, 8));
        scroll.addView(body);
        Spinner theme = row(body, R.string.display_theme, R.array.display_themes,
                option(a, "theme", 3));
        Spinner font = row(body, R.string.display_text, R.array.display_fonts,
                option(a, "font", SCALES.length));
        Spinner width = row(body, R.string.display_width, R.array.display_sizes,
                option(a, "width", WIDTHS.length));
        TextView note = new TextView(c);
        note.setText(R.string.display_hint);
        note.setTextSize(13);
        note.setPadding(0, dp(c, 10), 0, dp(c, 6));
        body.addView(note);
        body.addView(releaseInfo(c));
        android.widget.Button update = new android.widget.Button(c, null, android.R.attr.borderlessButtonStyle);
        update.setAllCaps(false);
        update.setText("en".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage())
                ? "Check for updates" : "检查更新");
        update.setMinHeight(dp(c, 48));
        update.setOnClickListener(v -> io.github.etherealnymph.updates.AppUpdateActivity.open(a));
        body.addView(update);
        body.addView(authorButton(a, c));
        AlertDialog dialog = builder.setTitle(R.string.display_title).setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.display_save, (d, which) -> {
                    prefs(a).edit().putInt("theme", theme.getSelectedItemPosition())
                            .putInt("font", font.getSelectedItemPosition())
                            .putInt("width", width.getSelectedItemPosition()).apply();
                    a.recreate();
                }).show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(Math.min(dp(c, 460),
                    c.getResources().getDisplayMetrics().widthPixels), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        return dialog;
    }
}
