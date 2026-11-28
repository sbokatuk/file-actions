package local.copyfile;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
public class FileNamesTest {
 @Test public void normalName(){assertEquals("receipt.pdf",FileNames.sanitize("receipt.pdf"));}
 @Test public void traversal(){assertEquals(".._receipt.pdf",FileNames.sanitize("../receipt.pdf"));}
 @Test public void empty(){assertEquals("file",FileNames.sanitize(""));assertEquals("file",FileNames.sanitize(".."));}
}
