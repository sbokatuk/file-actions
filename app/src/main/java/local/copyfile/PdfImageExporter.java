package local.copyfile;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

final class PdfImageExporter {
    interface Progress { void page(int current, int total); }
    static int export(Context context, Uri source, String name, boolean png, Progress progress) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        // PdfRenderer requires a seekable descriptor. Stage the source in private cache.
        File temporary = File.createTempFile("pdf-export-", ".pdf", context.getCacheDir());
        List<Uri> outputs = new ArrayList<>();
        boolean success = false;
        try {
            try (InputStream input = resolver.openInputStream(source); OutputStream out = new FileOutputStream(temporary)) {
                if (input == null) throw new IOException("Cannot read PDF");
                byte[] buffer = new byte[65536];
                int n;
                while ((n = input.read(buffer)) != -1) out.write(buffer,0,n);
            }
            // PdfRenderer owns the descriptor after construction.
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(temporary,ParcelFileDescriptor.MODE_READ_ONLY);
            PdfRenderer renderer;
            try { renderer = new PdfRenderer(fd); }
            catch (RuntimeException | IOException e) { fd.close(); throw e; }
            try (PdfRenderer document = renderer) {
                int total = document.getPageCount();
                if (total < 1) throw new IOException("PDF has no pages");
                for (int i=0; i<total; i++) {
                    progress.page(i+1,total);
                    try (PdfRenderer.Page page = document.openPage(i)) {
                        int[] size = PdfImageSpec.dimensions(page.getWidth(),page.getHeight());
                        Bitmap bitmap = Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);
                        try {
                            bitmap.eraseColor(Color.WHITE);
                            Matrix matrix = new Matrix();
                            matrix.setScale((float)size[0]/page.getWidth(),(float)size[1]/page.getHeight());
                            page.render(bitmap,null,matrix,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                            ContentValues values = new ContentValues();
                            values.put(MediaStore.MediaColumns.DISPLAY_NAME,PdfImageSpec.filename(name,i+1,total,png));
                            values.put(MediaStore.MediaColumns.MIME_TYPE,png?"image/png":"image/jpeg");
                            values.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/");
                            values.put(MediaStore.MediaColumns.IS_PENDING,1);
                            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
                            if (uri == null) throw new IOException("Cannot create image in Downloads");
                            outputs.add(uri);
                            try (OutputStream out = resolver.openOutputStream(uri)) {
                                if (out == null || !bitmap.compress(png?Bitmap.CompressFormat.PNG:Bitmap.CompressFormat.JPEG,png?100:95,out))
                                    throw new IOException("Cannot encode image");
                            }
                        } finally { bitmap.recycle(); }
                    }
                }
            }
            for (Uri uri:outputs) {
                ContentValues ready = new ContentValues();
                ready.put(MediaStore.MediaColumns.IS_PENDING,0);
                if (resolver.update(uri,ready,null,null) != 1) throw new IOException("Cannot publish image");
            }
            success=true;
            return outputs.size();
        } finally {
            if (!success) for (Uri uri:outputs) {
                try { resolver.delete(uri,null,null); } catch (RuntimeException ignored) {}
            }
            temporary.delete();
        }
    }
}
