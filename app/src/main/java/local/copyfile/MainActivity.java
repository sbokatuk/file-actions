package local.copyfile;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.util.UUID;

public class MainActivity extends Activity {
    private Uri source;
    private String name, type;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        // The activity is translucent; only the chooser or a small progress indicator is drawn.
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setContentView(new android.widget.FrameLayout(this));
        Intent i = getIntent();
        source = Intent.ACTION_SEND.equals(i.getAction()) ? (Uri) i.getParcelableExtra(Intent.EXTRA_STREAM) : i.getData();
        if(source == null || !"content".equals(source.getScheme())) { done("No readable file received"); return; }
        name = "file";
        try(Cursor c = getContentResolver().query(source,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)) {
            if(c != null && c.moveToFirst() && !c.isNull(0)) name = c.getString(0);
        } catch(Exception ignored) {}
        name = FileNames.sanitize(name);
        try { type = getContentResolver().getType(source); } catch (Exception ignored) { type = null; } if(type==null) type=i.getType(); if(type==null) type="application/octet-stream"; if(name.equals("file") && type.equals("application/pdf")) name="file.pdf";
        String action = i.getComponent() == null ? "" : i.getComponent().getClassName();
        Uri referrer = getReferrer();
        String caller = getCallingPackage();
        boolean fromOpenWith = "com.openwith.app".equals(caller) ||
            (referrer != null && "com.openwith.app".equals(referrer.getHost()));
        if (state != null && state.getBoolean("pickingDestination")) { pickingDestination = true; return; }
        if (SettingsActivity.isUnified(this) || fromOpenWith || action.endsWith(".Menu") ||
            !(action.endsWith(".Copy") || action.endsWith(".Save") || action.endsWith(".Share") || action.endsWith(".SaveAs") || action.endsWith(".PdfPng") || action.endsWith(".PdfJpeg"))) {
            showActions();
        } else {
            perform(action);
        }
    }
    private boolean pickingDestination;
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("pickingDestination", pickingDestination);
        super.onSaveInstanceState(state);
    }
    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void showActions() {
        final boolean dark = (getResources().getConfiguration().uiMode &
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES;
        final int fg = dark ? 0xfff5f5f7 : 0xff202124;
        final int muted = dark ? 0xffb8b8c0 : 0xff666970;
        final android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16),dp(12),dp(16),dp(16));
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        background.setCornerRadius(dp(28));
        background.setColor(dark ? 0xeb252529 : 0xf5ffffff);
        panel.setBackground(background);
        panel.setClipToOutline(true);
        android.view.View handle = new android.view.View(this);
        android.graphics.drawable.GradientDrawable handleBg = new android.graphics.drawable.GradientDrawable();
        handleBg.setColor(dark ? 0xff67676c : 0xffd2d3d8);
        handleBg.setCornerRadius(dp(2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(32),dp(4));
        hp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        panel.addView(handle,hp);
        TextView title = new TextView(this);
        title.setText("FileActions"); title.setTextSize(20); title.setTextColor(fg);
        title.setGravity(android.view.Gravity.CENTER);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
        title.setPadding(0,dp(17),0,dp(4)); panel.addView(title);
        TextView subtitle = new TextView(this);
        subtitle.setText(name); subtitle.setTextSize(13); subtitle.setTextColor(muted);
        subtitle.setGravity(android.view.Gravity.CENTER);
        subtitle.setMaxLines(2); subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subtitle.setPadding(dp(8),0,dp(8),dp(20)); panel.addView(subtitle);
        String[] labels = {"Copy file", "Save to\nDownloads", "Save as", "Share file", "Save as PNG", "Save as JPEG"};
        String[] actions = {".Copy", ".Save", ".SaveAs", ".Share", ".PdfPng", ".PdfJpeg"};
        int[] icons = {R.drawable.ic_copy, R.drawable.ic_download, R.drawable.ic_folder, R.drawable.ic_share, R.drawable.ic_png, R.drawable.ic_jpeg};
        boolean pdf = PdfImageSpec.isPdf(type, name) || PdfImageSpec.isPdf(getIntent().getType(), name);
        int columns = pdf ? 3 : 4;
        int count = pdf ? 6 : 4;
        LinearLayout grid = null;
        for (int index=0; index<count; index++) {
            if (index % columns == 0) {
                grid = new LinearLayout(this);
                grid.setOrientation(LinearLayout.HORIZONTAL);
                grid.setGravity(android.view.Gravity.CENTER);
                panel.addView(grid,new LinearLayout.LayoutParams(-1,-2));
            }
            final String selected = actions[index];
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(2),dp(6),dp(2),dp(8));
            android.util.TypedValue ripple = new android.util.TypedValue();
            if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground,ripple,true))
                tile.setBackgroundResource(ripple.resourceId);
            ImageView icon = new ImageView(this); icon.setImageResource(icons[index]);
            icon.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tile.addView(icon,new LinearLayout.LayoutParams(dp(52),dp(52)));
            TextView label = new TextView(this); label.setText(labels[index]);
            label.setTextSize(12); label.setTextColor(fg);
            label.setGravity(android.view.Gravity.CENTER); label.setMinLines(2);
            label.setPadding(0,dp(5),0,0);
            tile.addView(label,new LinearLayout.LayoutParams(-1,-2));
            tile.setContentDescription(labels[index].replace('\n',' '));
            tile.setFocusable(true);
            tile.setOnClickListener(v -> {dialog.dismiss(); perform(selected);});
            grid.addView(tile,new LinearLayout.LayoutParams(0,-2,1));
        }
        TextView cancel = new TextView(this);
        cancel.setText("Cancel"); cancel.setTextSize(16); cancel.setTextColor(fg);
        cancel.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable cancelBg = new android.graphics.drawable.GradientDrawable();
        cancelBg.setColor(dark ? 0xff38383e : 0xffeff0f3); cancelBg.setCornerRadius(dp(16));
        cancel.setBackground(cancelBg);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,dp(48));
        cp.topMargin=dp(10); panel.addView(cancel,cp);
        cancel.setFocusable(true); cancel.setOnClickListener(v -> {dialog.dismiss(); finish();});
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setFillViewport(false); scroll.setVerticalScrollBarEnabled(false); scroll.addView(panel);
        dialog.setContentView(scroll);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnCancelListener(d -> finish());
        dialog.show();
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.24f);
            android.view.WindowManager.LayoutParams p = window.getAttributes();
            p.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL;
            int available = getResources().getDisplayMetrics().widthPixels;
            p.width = Math.min(available - dp(24),dp(540));
            p.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT;
            p.y = dp(16);
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                p.flags |= android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                p.setBlurBehindRadius(dp(12));
            }
            window.setAttributes(p);
        }
    }
    private void perform(String action) {
        if (action.endsWith(".PdfPng") || action.endsWith(".PdfJpeg")) {
            convertPdf(action.endsWith(".PdfPng"));
            return;
        }
        if(action.endsWith("SaveAs")) { if(!pickingDestination){Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE,name); pickingDestination = true; startActivityForResult(create,1);} return; }
        new Thread(() -> { try {
            if(action.endsWith("Save")) { saveDownload(); runOnUiThread(() -> done("Saved to Downloads")); }
            else if(action.endsWith("Share")) { Uri u=localCopy(); runOnUiThread(() -> { Intent send=new Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM,u); send.setClipData(ClipData.newUri(getContentResolver(),name,u)); send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); startActivity(Intent.createChooser(send,"Share file")); finish(); }); }
            else { Uri u=localCopy(); runOnUiThread(() -> { try { ClipData clip = new ClipData(name,new String[]{type},new ClipData.Item(u)); PersistableBundle extra=new PersistableBundle(); extra.putBoolean("android.content.extra.IS_SENSITIVE",true); clip.getDescription().setExtras(extra); ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(clip); done("File copied"); } catch(Exception e){done("Copy failed: "+e.getMessage());} }); }
        } catch(Exception e) {runOnUiThread(() -> done("Failed: "+e.getMessage()));} }).start();
    }
    private void convertPdf(boolean png) {
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Converting PDF…");
        progress.setCancelable(false);
        progress.show();
        new Thread(() -> {
            String result;
            try {
                int count = PdfImageExporter.export(this, source, name, png,
                    (current,total) -> runOnUiThread(() -> {
                        if (!isFinishing() && progress.isShowing())
                            progress.setMessage("Converting page " + current + " of " + total + "…");
                    }));
                result = "Saved " + count + (count == 1 ? " image" : " images") + " to Downloads";
            } catch (Exception e) {
                result = "Conversion failed: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            } catch (OutOfMemoryError e) {
                result = "Conversion failed: not enough memory";
            }
            final String message = result;
            runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) { progress.dismiss(); done(message); } });
        }).start();
    }
    private void transfer(OutputStream out) throws IOException { if(out==null) throw new IOException("Cannot open output"); try(OutputStream o=out; InputStream in=getContentResolver().openInputStream(source)){if(in==null) throw new IOException("Cannot open input"); byte[] b=new byte[65536]; int n; while((n=in.read(b))!=-1) o.write(b,0,n); } }
    private Uri localCopy() throws IOException { File root=new File(getFilesDir(),"clipboard"); File dir=new File(root,UUID.randomUUID().toString()); if(!dir.mkdirs()) throw new IOException("Cannot create directory"); File file=new File(dir,name); try { transfer(new FileOutputStream(file)); } catch(IOException e){file.delete();dir.delete();throw e;} return FileProvider.getUriForFile(this,"local.copyfile.files",file); }
    private void saveDownload() throws Exception { ContentValues v=new ContentValues(); v.put(MediaStore.MediaColumns.DISPLAY_NAME,name); v.put(MediaStore.MediaColumns.MIME_TYPE,type); v.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS); v.put(MediaStore.MediaColumns.IS_PENDING,1); Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v); if(u==null) throw new IOException("Cannot create download"); try {transfer(getContentResolver().openOutputStream(u)); v.clear();v.put(MediaStore.MediaColumns.IS_PENDING,0);getContentResolver().update(u,v,null,null);} catch(Exception e){getContentResolver().delete(u,null,null);throw e;} }
    @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data); pickingDestination = false;if(r!=1||result!=RESULT_OK||data==null||data.getData()==null){finish();return;} new Thread(() -> {try{transfer(getContentResolver().openOutputStream(data.getData()));runOnUiThread(() -> done("Saved"));}catch(Exception e){runOnUiThread(() -> done("Failed: "+e.getMessage()));}}).start();}
    private void done(String message){Toast.makeText(this,message,Toast.LENGTH_LONG).show();finish();}
}
