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
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL); panel.setGravity(android.view.Gravity.CENTER); panel.setPadding(32,32,32,32);
        ProgressBar progress = new ProgressBar(this); panel.addView(progress);
        TextView status = new TextView(this); status.setText("Processing file…"); status.setTextSize(16); status.setPadding(0,24,0,0); panel.addView(status); setContentView(panel);
        panel.setOnApplyWindowInsetsListener((view, insets) -> { view.setPadding(32,32+insets.getSystemWindowInsetTop(),32,32+insets.getSystemWindowInsetBottom()); return insets; });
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
            !(action.endsWith(".Copy") || action.endsWith(".Save") || action.endsWith(".Share") || action.endsWith(".SaveAs"))) {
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
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(12), dp(4), dp(12), dp(8));
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("FileActions").setMessage(name).setView(list)
            .setNegativeButton("Cancel", (d,w) -> finish()).create();
        String[] labels = {"Copy file", "Save to Downloads", "Save as", "Share file"};
        String[] actions = {".Copy", ".Save", ".SaveAs", ".Share"};
        int[] icons = {R.drawable.ic_copy, R.drawable.ic_download, R.drawable.ic_folder, R.drawable.ic_share};
        for (int index=0; index<labels.length; index++) {
            final String selected = actions[index];
            LinearLayout row = new LinearLayout(this);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12),dp(8),dp(12),dp(8));
            android.util.TypedValue ripple = new android.util.TypedValue();
            if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground,ripple,true))
                row.setBackgroundResource(ripple.resourceId);
            ImageView icon = new ImageView(this); icon.setImageResource(icons[index]);
            row.addView(icon,new LinearLayout.LayoutParams(dp(44),dp(44)));
            TextView label = new TextView(this); label.setText(labels[index]); label.setTextSize(16);
            label.setPadding(dp(16),0,0,0); row.addView(label);
            row.setOnClickListener(v -> {dialog.dismiss(); perform(selected);});
            list.addView(row,new LinearLayout.LayoutParams(-1,-2));
        }
        dialog.setOnCancelListener(d -> finish());
        dialog.show();
    }
    private void perform(String action) {
        if(action.endsWith("SaveAs")) { if(!pickingDestination){Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE,name); pickingDestination = true; startActivityForResult(create,1);} return; }
        new Thread(() -> { try {
            if(action.endsWith("Save")) { saveDownload(); runOnUiThread(() -> done("Saved to Downloads")); }
            else if(action.endsWith("Share")) { Uri u=localCopy(); runOnUiThread(() -> { Intent send=new Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM,u); send.setClipData(ClipData.newUri(getContentResolver(),name,u)); send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); startActivity(Intent.createChooser(send,"Share file")); finish(); }); }
            else { Uri u=localCopy(); runOnUiThread(() -> { try { ClipData clip = new ClipData(name,new String[]{type},new ClipData.Item(u)); PersistableBundle extra=new PersistableBundle(); extra.putBoolean("android.content.extra.IS_SENSITIVE",true); clip.getDescription().setExtras(extra); ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(clip); done("File copied"); } catch(Exception e){done("Copy failed: "+e.getMessage());} }); }
        } catch(Exception e) {runOnUiThread(() -> done("Failed: "+e.getMessage()));} }).start();
    }
    private void transfer(OutputStream out) throws IOException { if(out==null) throw new IOException("Cannot open output"); try(OutputStream o=out; InputStream in=getContentResolver().openInputStream(source)){if(in==null) throw new IOException("Cannot open input"); byte[] b=new byte[65536]; int n; while((n=in.read(b))!=-1) o.write(b,0,n); } }
    private Uri localCopy() throws IOException { File root=new File(getFilesDir(),"clipboard"); File dir=new File(root,UUID.randomUUID().toString()); if(!dir.mkdirs()) throw new IOException("Cannot create directory"); File file=new File(dir,name); try { transfer(new FileOutputStream(file)); } catch(IOException e){file.delete();dir.delete();throw e;} return FileProvider.getUriForFile(this,"local.copyfile.files",file); }
    private void saveDownload() throws Exception { ContentValues v=new ContentValues(); v.put(MediaStore.MediaColumns.DISPLAY_NAME,name); v.put(MediaStore.MediaColumns.MIME_TYPE,type); v.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS); v.put(MediaStore.MediaColumns.IS_PENDING,1); Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v); if(u==null) throw new IOException("Cannot create download"); try {transfer(getContentResolver().openOutputStream(u)); v.clear();v.put(MediaStore.MediaColumns.IS_PENDING,0);getContentResolver().update(u,v,null,null);} catch(Exception e){getContentResolver().delete(u,null,null);throw e;} }
    @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data); pickingDestination = false;if(r!=1||result!=RESULT_OK||data==null||data.getData()==null){finish();return;} new Thread(() -> {try{transfer(getContentResolver().openOutputStream(data.getData()));runOnUiThread(() -> done("Saved"));}catch(Exception e){runOnUiThread(() -> done("Failed: "+e.getMessage()));}}).start();}
    private void done(String message){Toast.makeText(this,message,Toast.LENGTH_LONG).show();finish();}
}
