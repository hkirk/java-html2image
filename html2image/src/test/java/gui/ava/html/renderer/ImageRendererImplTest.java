package gui.ava.html.renderer;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

import gui.ava.html.BaseTest;
import gui.ava.html.parser.HtmlParserImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Yoav Aharoni
 */
public class ImageRendererImplTest extends BaseTest {

	private HtmlParserImpl parser;
	private ImageRendererImpl renderer;

	@BeforeEach
	public void createParser() {
		parser = new HtmlParserImpl();
		renderer = new ImageRendererImpl(parser);
	}

	@Test
	public void testSaveStream() throws Exception {
		parser.load(getTest1Url());
		final java.io.File file = getTestOutputFile("file1.png");
		renderer.saveImage(new FileOutputStream(file), true);
		assertImage(file, "png");
	}

	@Test
	public void testSaveFile() throws Exception {
		parser.load(getTest1Url());
		renderer.saveImage(getTestOutputFile("test.gif"));
		renderer.saveImage(getTestOutputFile("test.png"));
		renderer.saveImage(getTestOutputFile("test.jpg"));
		renderer.saveImage(getTestOutputFile("test.bmp"));

		assertImage(getTestOutputFile("test.gif"), "gif");
		assertImage(getTestOutputFile("test.png"), "png");
		assertImage(getTestOutputFile("test.jpg"), "jpeg");
		assertImage(getTestOutputFile("test.bmp"), "bmp");
	}

	static final String html5 = """
			<!DOCTYPE html>
			<html>
				<head>
					<meta charset="UTF-8">
					<style>
						h1 { color: red; }
					</style>
				</head>
				<body>
					<h1>Hello html5 world!</h1>
				</body>
			</html>
			""";


	@Test
	public void testHtml5() throws Exception {
		//parser.loadHtml(html5);
		parser.load( getURL("html5.html") );
		renderer.saveImage(getTestOutputFile("html5.jpg"));

		final BufferedImage image = assertImage(getTestOutputFile("html5.jpg"), "jpeg");
		Assertions.assertTrue(hasColor(image, 255, 0, 0, 60), "expected the red h1 from the stylesheet");
	}


	static final String html_inline_block = """
			<!DOCTYPE html>
			<html>
			<head>
			<style>
				.container {
					background-color: DodgerBlue;
				}
				.container > div {
					display: inline-block;
					background-color: #f1f1f1;
					margin: 10px;
					padding: 20px;
					font-size: 30px;
					text-align: center;
				}
			</style>
			</head>
			<body>
				<h1>Inline Block divs</h1>
				<div class="container">
					<div style="width: 32px">1</div>
					<div style="width: 64px">2</div>
					<div>3</div>
				</div>
			</body>
			</html>
			""";

	@Test
	public void testInlineBlock() throws Exception {
		parser.loadHtml(html_inline_block);
		renderer.saveImage(getTestOutputFile("inline.png"));

		final BufferedImage image = assertImage(getTestOutputFile("inline.png"), "png");
		Assertions.assertTrue(hasColor(image, 30, 144, 255, 2), "expected the DodgerBlue container");
		Assertions.assertTrue(hasColor(image, 0xf1, 0xf1, 0xf1, 2), "expected the inline-block divs");
	}

	private byte[] saveToStream() {
		parser.loadHtml("<html><body><b>hi</b></body></html>");
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		renderer.saveImage(out, true);
		return out.toByteArray();
	}

	private static void assertPng(byte[] bytes) {
		Assertions.assertTrue(bytes.length > 4 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G',
				"expected PNG data");
	}

	private static void assertJpeg(byte[] bytes) {
		Assertions.assertTrue(bytes.length > 2 && (bytes[0] & 0xff) == 0xFF && (bytes[1] & 0xff) == 0xD8,
				"expected JPEG data");
	}

	@Test
	public void streamIsPngByDefault() {
		assertPng(saveToStream());
	}

	@Test
	public void setImageTypeIsUsedWhenSavingToStream() {
		renderer.setImageType("jpg");
		assertJpeg(saveToStream());
	}

	@Test
	public void setImageTypeIsCaseInsensitive() {
		renderer.setImageType("PNG");
		assertPng(saveToStream());
	}

	@Test
	public void formatFollowsFileNameWhenNoImageTypeIsSet() throws Exception {
		parser.loadHtml("<html><body><b>hi</b></body></html>");
		final java.io.File jpg = getTestOutputFile("format-by-name.jpg");
		renderer.saveImage(jpg);
		assertJpeg(java.nio.file.Files.readAllBytes(jpg.toPath()));
	}

}
