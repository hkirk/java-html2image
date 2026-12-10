package gui.ava.html.image;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Renders real HTML (no display needed) and checks the pixels. */
public class HtmlImageGeneratorRenderTest {
    private static final String HTML = "<html><body><h1>Hello</h1></body></html>";

    private static BufferedImage render(Color background) {
        HtmlImageGenerator generator = new HtmlImageGenerator(background);
        generator.setSize(new Dimension(300, 120));
        generator.loadHtml(HTML);
        return generator.getBufferedImage();
    }

    private static int cornerPixel(BufferedImage image) {
        return image.getRGB(image.getWidth() - 3, image.getHeight() - 3);
    }

    @Test
    public void imageHasRequestedSize() {
        BufferedImage image = render(Color.WHITE);
        Assertions.assertEquals(300, image.getWidth());
        Assertions.assertEquals(120, image.getHeight());
    }

    @Test
    public void opaqueBackgroundIsUsed() {
        Assertions.assertEquals(0xff78aaff, cornerPixel(render(new Color(0x78, 0xaa, 0xff))));
    }

    @Test
    public void translucentBackgroundKeepsItsAlphaExactly() {
        Assertions.assertEquals(0x80ff0000, cornerPixel(render(new Color(255, 0, 0, 128))));
    }

    @Test
    public void transparentBackgroundIsFullyTransparent() {
        Assertions.assertEquals(0, cornerPixel(render(new Color(255, 255, 255, 0))) >>> 24);
    }

    @Test
    public void textIsStillDrawnOverATransparentBackground() {
        BufferedImage image = render(new Color(255, 255, 255, 0));
        boolean foundInk = false;
        for (int y = 0; y < image.getHeight() && !foundInk; y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 200) {
                    foundInk = true;
                    break;
                }
            }
        }
        Assertions.assertTrue(foundInk, "expected opaque text pixels");
    }
}
