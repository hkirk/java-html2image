package gui.ava.html.image;

import gui.ava.html.image.util.FormatNameUtil;
import gui.ava.html.image.util.SynchronousHTMLEditorKit;
import gui.ava.html.link.LinkInfo;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author Yoav Aharoni
 */
public class HtmlImageGenerator {
    private JEditorPane editorPane;
    private Color backgroundColor = Color.WHITE;
    static final Dimension DEFAULT_SIZE = new Dimension(800, 800);

    public HtmlImageGenerator() {
        editorPane = createJEditorPane();
    }

    /**
     * @param backgroundColor background of the generated image. A translucent color
     *                        (alpha &lt; 255) can only be saved to formats that support
     *                        transparency (png); see {@link #saveAsImage(File)}.
     */
    public HtmlImageGenerator(Color backgroundColor) {
        this.backgroundColor = Objects.requireNonNull(backgroundColor, "backgroundColor");
        editorPane = createJEditorPane();
    }

    public ComponentOrientation getOrientation() {
        return editorPane.getComponentOrientation();
    }

    public void setOrientation(ComponentOrientation orientation) {
        editorPane.setComponentOrientation(orientation);
    }

    public Dimension getSize() {
        return editorPane.getSize();
    }

    public void setSize(Dimension dimension) {
        editorPane.setPreferredSize(dimension);
    }

    public void loadUrl(URL url) {
        try {
            editorPane.setPage(url);
        } catch (IOException e) {
            throw new RuntimeException(String.format("Exception while loading %s", url), e);
        }
    }

    public void loadUrl(String url) {
        try {
            editorPane.setPage(url);
        } catch (IOException e) {
            throw new RuntimeException(String.format("Exception while loading %s", url), e);
        }
    }

    public void loadHtml(String html) {
        editorPane.setEditable(false);
        editorPane.setText(html);
        editorPane.setContentType("text/html");
        onDocumentLoad();
    }

    public String getLinksMapMarkup(String mapName) {
        final StringBuilder markup = new StringBuilder();
        markup.append("<map name=\"").append(mapName).append("\">\n");
        for (LinkInfo link : getLinks()) {
            final List<Rectangle> bounds = link.getBounds();
            for (Rectangle bound : bounds) {
                final int x1 = (int) bound.getX();
                final int y1 = (int) bound.getY();
                final int x2 = (int) (x1 + bound.getWidth());
                final int y2 = (int) (y1 + bound.getHeight());
                markup.append(String.format("<area href=\"%s\" coords=\"%s,%s,%s,%s\" shape=\"rect\"", link.getHref(), x1, y1, x2, y2));
                final String title = link.getTitle();
                if (title != null && !title.equals("")) {
                    markup.append(" title=\"").append(title.replace("\"", "&quot;")).append("\"");
                }
                markup.append(">\n");
            }
        }
        markup.append("</map>\n");
        return markup.toString();
    }

    public List<LinkInfo> getLinks() {
//        final LinkHarvester harvester = new LinkHarvester(editorPane);
//        return harvester.getLinks();
        return Collections.emptyList();
    }

    public void saveAsHtmlWithMap(String file, String imageUrl) {
        saveAsHtmlWithMap(new File(file), imageUrl);
    }

    public void saveAsHtmlWithMap(File file, String imageUrl) {
        FileWriter writer = null;
        try {
            writer = new FileWriter(file);
            writer.append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">\n");
            writer.append("<html>\n<head></head>\n");
            writer.append("<body style=\"margin: 0; padding: 0; text-align: center;\">\n");
            final String htmlMap = getLinksMapMarkup("map");
            writer.write(htmlMap);
            writer.append("<img border=\"0\" usemap=\"#map\" src=\"");
            writer.append(imageUrl);
            writer.append("\"/>\n");
            writer.append("</body>\n</html>");
        } catch (IOException e) {
            throw new RuntimeException(String.format("Exception while saving '%s' html file", file), e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignore) {
                }
            }
        }

    }

    public void saveAsImage(String file) {
        saveAsImage(new File(file));
    }

    /**
     * Renders the document and saves it to the given file; the format is chosen from the file extension.
     *
     * @throws IllegalArgumentException if the background color is translucent and the format
     *                                  (e.g. jpg, gif) does not support transparency
     */
    public void saveAsImage(File file) {
        final String formatName = FormatNameUtil.formatForFilename(file.getName());
        checkBackgroundSupported(backgroundColor, formatName);

        BufferedImage bufferedImageToWrite = composeForFormat(getBufferedImage(), backgroundColor, formatName);

        try {
            if (!ImageIO.write(bufferedImageToWrite, formatName, file)) {
                throw new IOException("No formatter for specified file type [" + formatName + "] available");
            }
        } catch (IOException e) {
            throw new RuntimeException(String.format("Exception while saving '%s' image", file), e);
        }
    }

    static boolean supportsTransparency(String formatName) {
        return "png".equals(formatName);
    }

    static void checkBackgroundSupported(Color backgroundColor, String formatName) {
        if (backgroundColor.getAlpha() < 255 && !supportsTransparency(formatName)) {
            throw new IllegalArgumentException(String.format(
                    "Format '%s' does not support transparency but the background color is translucent (alpha=%d); "
                            + "use an opaque background color or save as png",
                    formatName, backgroundColor.getAlpha()));
        }
    }

    /**
     * Converts the rendered image into an image type the format can encode: ARGB for formats with
     * transparency, RGB otherwise (jpeg cannot write an alpha channel).
     * <p>
     * The rendered image already contains the background color (painted by the editor pane), so it is
     * not drawn again for ARGB output: that would composite a translucent color twice and raise its alpha.
     * For RGB output the (opaque) color is drawn underneath so no transparent pixel can turn black.
     */
    static BufferedImage composeForFormat(BufferedImage image, Color backgroundColor, String formatName) {
        checkBackgroundSupported(backgroundColor, formatName);
        final boolean alpha = supportsTransparency(formatName);
        final int type = alpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        final BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), type);
        final Graphics2D graphics = result.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, alpha ? null : backgroundColor, null);
        } finally {
            graphics.dispose();
        }
        return result;
    }

    protected void onDocumentLoad() {
    }

    public Dimension getDefaultSize() {
        return DEFAULT_SIZE;
    }

    /**
     * Renders the document, over the background color, into an ARGB image.
     * <p>
     * The editor pane paints itself straight into the image instead of going through a (hidden) JFrame:
     * the frame's root/content panes paint the look-and-feel's opaque panel color, which makes a
     * translucent or transparent background impossible. It also works without a display.
     */
    public BufferedImage getBufferedImage() {
        final Dimension size = editorPane.getPreferredSize();
        editorPane.setSize(size);

        final BufferedImage img = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = img.createGraphics();
        // The background is painted here, once, and the (otherwise opaque) pane is made non-opaque while it
        // renders: how a look-and-feel paints an opaque text component with a translucent color differs.
        final boolean wasOpaque = editorPane.isOpaque();
        try {
            graphics.setColor(backgroundColor);
            graphics.fillRect(0, 0, size.width, size.height);

            editorPane.setOpaque(false);
            editorPane.paint(graphics);
        } finally {
            editorPane.setOpaque(wasOpaque);
            graphics.dispose();
        }

        return img;
    }

    protected JEditorPane createJEditorPane() {
        final JEditorPane editorPane = new JEditorPane();
        editorPane.setSize(getDefaultSize());
        editorPane.setEditable(false);
        editorPane.setBackground(this.backgroundColor);
        final SynchronousHTMLEditorKit kit = new SynchronousHTMLEditorKit();
        editorPane.setEditorKitForContentType("text/html", kit);
        editorPane.setContentType("text/html");
        editorPane.addPropertyChangeListener(new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent evt) {
                if (evt.getPropertyName().equals("page")) {
                    onDocumentLoad();
                }
            }
        });
        return editorPane;
    }

    public void show() {
        JFrame.setDefaultLookAndFeelDecorated(true);
        JFrame frame = new JFrame();
        frame.setTitle("My First Swing Application");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JLabel label = new JLabel("Welcome");
        frame.add(label);
        frame.add(editorPane);
        frame.pack();
        frame.setVisible(true);
    }
}
