package gui.ava.html;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.junit.jupiter.api.Assertions;

/**
 * @author Yoav Aharoni
 */
public class BaseTest {

	/**
	 * Test output goes below {@code target/}, so {@code mvn clean} removes it and it never shows up in git.
	 * Relative paths resolve against the working directory, which Maven sets to the module directory.
	 */
	private static final Path TEST_OUTPUT_DIR = Path.of("target", "test-output").toAbsolutePath();

	private static final String TEST1_PATH = "test1.html";

	static {
		try {
			Files.createDirectories(TEST_OUTPUT_DIR);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public static File getTestOutputFile(String filename) {
		return TEST_OUTPUT_DIR.resolve(filename).toFile();
	}

	public static URL getTest1Url() {
		try {
			return getURL(TEST1_PATH);
		} catch (FileNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	public static URL getURL(String filename) throws FileNotFoundException {
		URL url = Thread.currentThread().getContextClassLoader().getResource(filename);
		if (url == null) throw new FileNotFoundException(filename + " not found");
		return url;
	}

	public static File getTest1File() throws FileNotFoundException {
		return getTestResourceFile(TEST1_PATH);
	}

	public static File getTestResourceFile(String filename) throws FileNotFoundException {
		try {
			File input = new File(getURL(filename).toURI());
			if (input.exists()) return input;
		} catch (URISyntaxException e) {
			throw new IllegalArgumentException(e);
		}
		throw new FileNotFoundException(filename);
	}

	/**
	 * Asserts that the file is a decodable image in the expected format ("png", "jpeg", "gif", "bmp"),
	 * so e.g. PNG data in a .jpg file is caught. Returns the decoded image.
	 */
	public static BufferedImage assertImage(File file, String expectedFormat) {
		Assertions.assertTrue(file.isFile() && file.length() > 0, file + " was not written");
		try (ImageInputStream in = ImageIO.createImageInputStream(file)) {
			final Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
			Assertions.assertTrue(readers.hasNext(), file + " is not a known image format");
			final ImageReader reader = readers.next();
			try {
				Assertions.assertEquals(expectedFormat, reader.getFormatName().toLowerCase(Locale.ROOT), "format of " + file);
				reader.setInput(in);
				final BufferedImage image = reader.read(0);
				Assertions.assertTrue(image.getWidth() > 0 && image.getHeight() > 0, "empty image " + file);
				return image;
			} finally {
				reader.dispose();
			}
		} catch (java.io.IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** True if some pixel is within {@code tolerance} (per channel) of the given color. */
	public static boolean hasColor(BufferedImage image, int red, int green, int blue, int tolerance) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				final int rgb = image.getRGB(x, y);
				if (Math.abs(((rgb >> 16) & 0xff) - red) <= tolerance
						&& Math.abs(((rgb >> 8) & 0xff) - green) <= tolerance
						&& Math.abs((rgb & 0xff) - blue) <= tolerance) {
					return true;
				}
			}
		}
		return false;
	}

	public static void assertPdf(File file) {
		Assertions.assertTrue(file.isFile() && file.length() > 0, file + " was not written");
		Assertions.assertTrue(readString(file).startsWith("%PDF-"), file + " is not a PDF");
	}

	public static String readString(File file) {
		try {
			return Files.readString(file.toPath(), StandardCharsets.ISO_8859_1);
		} catch (java.io.IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public static int count(String text, String part) {
		int count = 0;
		for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
			count++;
		}
		return count;
	}

}
