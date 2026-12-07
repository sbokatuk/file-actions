package local.copyfile;
import java.util.Locale;
final class PdfImageSpec {
    static boolean isPdf(String mime, String name) {
        return "application/pdf".equalsIgnoreCase(mime) ||
            (name != null && name.toLowerCase(Locale.ROOT).endsWith(".pdf"));
    }
    static int[] dimensions(int width, int height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid PDF page size");
        double scale = Math.min(200.0/72.0, Math.min(4096.0/Math.max(width,height),
            Math.sqrt(12000000.0/((double)width*height))));
        return new int[]{Math.max(1,(int)Math.floor(width*scale)),Math.max(1,(int)Math.floor(height*scale))};
    }
    static String filename(String name, int page, int total, boolean png) {
        String base = FileNames.sanitize(name);
        if (base.toLowerCase(Locale.ROOT).endsWith(".pdf")) base=base.substring(0,base.length()-4);
        if (base.isEmpty()) base="document";
        if (base.length()>70) {
            int end=70;
            if (Character.isHighSurrogate(base.charAt(end-1))) end--;
            base=base.substring(0,end);
        }
        if (total>1) base+=String.format(Locale.ROOT,"-page-%03d",page);
        return base+(png?".png":".jpg");
    }
}
