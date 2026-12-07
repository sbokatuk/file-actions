package local.copyfile;
import org.junit.Test;
import static org.junit.Assert.*;
public class PdfImageSpecTest {
    @Test public void singlePage() { assertEquals("receipt.png",PdfImageSpec.filename("receipt.PDF",1,1,true)); }
    @Test public void multiplePages() { assertEquals("receipt-page-002.jpg",PdfImageSpec.filename("receipt.pdf",2,3,false)); }
    @Test public void a4() { assertArrayEquals(new int[]{1652,2338},PdfImageSpec.dimensions(595,842)); }
    @Test public void largePage() { int[] d=PdfImageSpec.dimensions(50000,50000); assertTrue(d[0]<=4096); assertTrue((long)d[0]*d[1]<=12000000); }
    @Test public void pdfDetection() { assertTrue(PdfImageSpec.isPdf("application/octet-stream","report.PDF")); assertFalse(PdfImageSpec.isPdf("image/png","report.png")); }
}
