package gui.ava.html.link;

import java.awt.geom.Rectangle2D;
import java.util.List;

import javax.swing.JEditorPane;

import gui.ava.html.image.SynchronousHTMLEditorKit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LinkHarvesterTest {

	private static List<LinkInfo> harvest(String html, int width) {
		final JEditorPane pane = new JEditorPane();
		pane.setEditorKit(new SynchronousHTMLEditorKit());
		pane.setContentType("text/html");
		pane.setSize(width, 600);
		pane.setText(html);
		pane.getPreferredSize(); // lay the document out at this width
		return new LinkHarvester(pane).getLinks();
	}

	@Test
	public void linkOnOneLineHasOneBox() {
		final List<LinkInfo> links = harvest("<html><body><a href=\"http://a\" title=\"A\">short</a></body></html>", 400);

		Assertions.assertEquals(1, links.size());
		Assertions.assertEquals("http://a", links.get(0).getHref());
		Assertions.assertEquals("A", links.get(0).getTitle());
		Assertions.assertEquals(1, links.get(0).getBounds().size());
	}

	/** A link wrapping over several lines used to fail with a NullPointerException. */
	@Test
	public void linkWrappingOverLinesHasOneBoxPerLine() {
		final List<LinkInfo> links = harvest("<html><body><a href=\"http://a\">a fairly long link text that has to wrap "
				+ "over several lines when the width is this small</a></body></html>", 120);

		Assertions.assertEquals(1, links.size());
		final List<Rectangle2D> bounds = links.get(0).getBounds();
		Assertions.assertTrue(bounds.size() >= 2, "expected one box per wrapped line, got " + bounds.size());
		for (Rectangle2D box : bounds) {
			Assertions.assertTrue(box.getWidth() > 0 && box.getHeight() > 0, "empty box " + box);
		}
		for (int i = 1; i < bounds.size(); i++) {
			Assertions.assertTrue(bounds.get(i).getY() > bounds.get(i - 1).getY(), "boxes should go down the page");
		}
	}

}
