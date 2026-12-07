package local.copyfile;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class SettingsActivity extends Activity {
    private static final String[] DIRECT = {".Copy", ".Save", ".SaveAs", ".Share", ".PdfPng", ".PdfJpeg"};
    static boolean isUnified(Context context) {
        return context.getSharedPreferences("settings", MODE_PRIVATE).getBoolean("unified", false);
    }
    static void syncMode(Context context, boolean unified) {
        PackageManager pm=context.getPackageManager();
        int direct=unified ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        if (unified) pm.setComponentEnabledSetting(new ComponentName(context,context.getPackageName()+".Menu"),PackageManager.COMPONENT_ENABLED_STATE_ENABLED,PackageManager.DONT_KILL_APP);
        for (String suffix:DIRECT) pm.setComponentEnabledSetting(new ComponentName(context,context.getPackageName()+suffix),direct,PackageManager.DONT_KILL_APP);
        if (!unified) pm.setComponentEnabledSetting(new ComponentName(context,context.getPackageName()+".Menu"),PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        syncMode(this, isUnified(this));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(24),dp(24),dp(24),dp(24));
        panel.setOnApplyWindowInsetsListener((v,i) -> {v.setPadding(dp(24),dp(24)+i.getSystemWindowInsetTop(),dp(24),dp(24)+i.getSystemWindowInsetBottom());return i;});
        ImageView logo=new ImageView(this); logo.setImageResource(R.drawable.ic_copy);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(72),dp(72));lp.gravity=Gravity.CENTER_HORIZONTAL;panel.addView(logo,lp);
        TextView title=new TextView(this);title.setText("FileActions");title.setTextSize(26);title.setGravity(Gravity.CENTER);panel.addView(title);
        TextView heading=new TextView(this);heading.setText("Open with mode");heading.setTextSize(20);heading.setPadding(0,dp(28),0,dp(12));panel.addView(heading);
        RadioGroup modes=new RadioGroup(this);modes.setOrientation(RadioGroup.VERTICAL);
        RadioButton individual=new RadioButton(this);individual.setId(101);individual.setText("Individual actions");modes.addView(individual);
        RadioButton unified=new RadioButton(this);unified.setId(102);unified.setText("Unified menu");modes.addView(unified);
        modes.check(isUnified(this)?102:101);panel.addView(modes);
        TextView info=new TextView(this);info.setText("Individual actions: separate entries in Android's system chooser.\n\nUnified menu: one FileActions entry with all available actions inside. Recommended for third-party Open with apps.\n\nThis setting applies to every file chooser. Reopen the chooser after changing it; clear its saved rule if needed.");info.setTextSize(15);info.setPadding(0,dp(12),0,dp(20));panel.addView(info);
        Button apply=new Button(this);apply.setText("Apply");panel.addView(apply);
        apply.setOnClickListener(v -> {
            boolean selected=modes.getCheckedRadioButtonId()==102;
            getSharedPreferences("settings",MODE_PRIVATE).edit().putBoolean("unified",selected).commit();
            syncMode(this, selected);
            Toast.makeText(this,"Mode updated. Reopen Open with.",Toast.LENGTH_LONG).show();
        });
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);setContentView(scroll);
    }
}
