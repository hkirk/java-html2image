package gui.ava.html;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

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

}
