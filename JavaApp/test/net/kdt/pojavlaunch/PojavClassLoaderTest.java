package net.kdt.pojavlaunch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PojavClassLoaderTest {
    private String originalClassPath;

    @BeforeEach
    void rememberClassPath() {
        originalClassPath = System.getProperty("java.class.path");
    }

    @AfterEach
    void restoreClassPath() {
        System.setProperty("java.class.path", originalClassPath);
    }

    @Test
    void addUrlAlsoAppendsToTheJavaClassPathProperty(@TempDir Path tempDir) throws IOException {
        File jar = Files.createFile(tempDir.resolve("library.jar")).toFile();
        try (PojavClassLoader loader = new PojavClassLoader(getClass().getClassLoader())) {
            loader.addURL(jar.toURI().toURL());
            assertEquals(originalClassPath + ":" + jar.getAbsolutePath(),
                    System.getProperty("java.class.path"));
            assertEquals(1, loader.getURLs().length);
        }
    }

    @Test
    void nonFileUrlsAreAddedButLeaveTheClassPathAlone() throws IOException {
        try (PojavClassLoader loader = new PojavClassLoader(getClass().getClassLoader())) {
            loader.addURL(new URL("http://example.com/a b.jar"));
            assertEquals(originalClassPath, System.getProperty("java.class.path"));
            assertEquals(1, loader.getURLs().length);
        }
    }

    @Test
    void appendToClassPathForInstrumentationResolvesRelativePaths(@TempDir Path tempDir)
            throws IOException {
        File jar = Files.createFile(tempDir.resolve("agent.jar")).toFile();
        try (PojavClassLoader loader = new PojavClassLoader(getClass().getClassLoader())) {
            synchronized (loader) {
                loader.appendToClassPathForInstrumentation(jar.getAbsolutePath());
            }
            URL[] urls = loader.getURLs();
            assertEquals(1, urls.length);
            assertTrue(urls[0].toString().endsWith("agent.jar"), urls[0].toString());
            // this path goes through URLClassLoader.addURL, so java.class.path is untouched
            assertEquals(originalClassPath, System.getProperty("java.class.path"));
        }
    }

    @Test
    void getFileUrlCanonicalizesPaths(@TempDir Path tempDir) throws IOException {
        File jar = Files.createFile(tempDir.resolve("library.jar")).toFile();
        File indirect = new File(tempDir.toFile(), "." + File.separator + "library.jar");
        URL url = PojavClassLoader.getFileURL(indirect);
        assertNotNull(url);
        assertEquals(jar.getCanonicalFile().toURI().toURL().getPath(), url.getPath());
    }

    @Test
    void classesAreStillLoadedFromTheParentLoader() throws Exception {
        try (PojavClassLoader loader = new PojavClassLoader(getClass().getClassLoader())) {
            assertEquals(Tools.class, loader.loadClass(Tools.class.getName()));
            assertThrows(ClassNotFoundException.class, () -> loader.loadClass("does.not.Exist"));
        }
    }
}
