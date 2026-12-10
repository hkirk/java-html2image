package gui.ava.html.image;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class HtmlImageGeneratorBackgroundTest {
    private static final Color TRANSLUCENT = new Color(255, 0, 0, 128);

    private static BufferedImage blank() {
        return new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
    }

    /** Like the real renderer output: the editor pane has already painted the background color. */
    private static BufferedImage rendered(Color background) {
        BufferedImage image = blank();
        Graphics2D g = image.createGraphics();
        g.setColor(background);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.dispose();
        return image;
    }

    @Test
    public void nullBackgroundIsRejected() {
        Assertions.assertThrows(NullPointerException.class, () -> new HtmlImageGenerator(null));
    }

    @Test
    public void opaqueBackgroundOnJpegUsesRgbAndCanBeEncoded() throws Exception {
        BufferedImage result = HtmlImageGenerator.composeForFormat(blank(), Color.BLUE, "jpg");
        Assertions.assertEquals(BufferedImage.TYPE_INT_RGB, result.getType());
        Assertions.assertEquals(Color.BLUE.getRGB(), result.getRGB(1, 1));

        File file = File.createTempFile("bg-test", ".jpg");
        try {
            Assertions.assertTrue(ImageIO.write(result, "jpg", file));
            Assertions.assertTrue(file.length() > 0);
        } finally {
            file.delete();
        }
    }

    @Test
    public void translucentBackgroundOnPngKeepsAlpha() {
        BufferedImage result = HtmlImageGenerator.composeForFormat(rendered(TRANSLUCENT), TRANSLUCENT, "png");
        Assertions.assertEquals(BufferedImage.TYPE_INT_ARGB, result.getType());
        // background must not be applied a second time (that would give alpha 192)
        Assertions.assertEquals(TRANSLUCENT.getRGB(), result.getRGB(1, 1));
    }

    @Test
    public void opaqueBackgroundOnPngIsFullyOpaque() {
        BufferedImage result = HtmlImageGenerator.composeForFormat(rendered(Color.WHITE), Color.WHITE, "png");
        Assertions.assertEquals(255, result.getRGB(1, 1) >>> 24);
    }

    @Test
    public void translucentBackgroundOnJpegIsRejected() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> HtmlImageGenerator.composeForFormat(blank(), TRANSLUCENT, "jpg"));
    }

    @Test
    public void translucentBackgroundOnGifIsRejected() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> HtmlImageGenerator.checkBackgroundSupported(TRANSLUCENT, "gif"));
    }

    @Test
    public void saveAsImageFailsFastForTranslucentJpeg() throws Exception {
        File file = new File(System.getProperty("java.io.tmpdir"), "bg-test-never-written.jpeg");
        try {
            new HtmlImageGenerator(TRANSLUCENT).saveAsImage(file);
            Assertions.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            Assertions.assertTrue(expected.getMessage().contains("jpg"));
            Assertions.assertFalse(file.exists());
        }
    }
}
