package net.kdt.pojavlaunch;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import net.kdt.pojavlaunch.value.DependentLibrary;
import net.kdt.pojavlaunch.value.MinecraftLibraryArtifact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ToolsTest {
    private static DependentLibrary library(String name) {
        DependentLibrary library = new DependentLibrary();
        library.name = name;
        return library;
    }

    private static DependentLibrary library(String name, String path) {
        DependentLibrary library = library(name);
        MinecraftLibraryArtifact artifact = new MinecraftLibraryArtifact();
        artifact.path = path;
        library.downloads = new DependentLibrary.LibraryDownloads(artifact);
        return library;
    }

    @Test
    void fromStringArrayJoinsWithSingleSpaces() {
        assertEquals("", Tools.fromStringArray(new String[0]));
        assertEquals("--demo", Tools.fromStringArray(new String[]{"--demo"}));
        assertEquals("--username Steve", Tools.fromStringArray(new String[]{"--username", "Steve"}));
    }

    @Test
    void artifactToPathPrefersTheDeclaredArtifactPath() {
        assertEquals("some/declared/path.jar",
                Tools.artifactToPath(library("group:artifact:1.0", "some/declared/path.jar")));
    }

    @Test
    void artifactToPathFallsBackToTheMavenCoordinates() {
        assertEquals("com/google/code/gson/gson/2.8.0/gson-2.8.0.jar",
                Tools.artifactToPath(library("com.google.code.gson:gson:2.8.0")));

        DependentLibrary withoutPath = library("com.google.code.gson:gson:2.8.0", null);
        assertEquals("com/google/code/gson/gson/2.8.0/gson-2.8.0.jar", Tools.artifactToPath(withoutPath));
    }

    @Test
    void preProcessLibrariesSkipsUnsupportedLibraries() {
        DependentLibrary[] libraries = {
            library("com.mojang:text2speech:1.11.3"),
            library("net.java.dev.jna:platform:3.4.0"),
            library("org.lwjgl:lwjgl:3.3.1"),
            library("tv.twitch:twitch:6.5"),
            library("com.google.code.gson:gson:2.8.0")
        };
        Tools.preProcessLibraries(libraries);
        for (int i = 0; i < 4; i++) {
            assertTrue(libraries[i]._skip, libraries[i].name + " should be skipped");
        }
        assertFalse(libraries[4]._skip);
    }

    @Test
    void preProcessLibrariesUpgradesOutdatedJna() {
        DependentLibrary outdated = library("net.java.dev.jna:jna:4.4.0");
        DependentLibrary upToDate = library("net.java.dev.jna:jna:5.13.0");
        Tools.preProcessLibraries(new DependentLibrary[]{outdated, upToDate});

        assertEquals("net.java.dev.jna:jna:5.13.0", outdated.name);
        assertEquals("net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar", outdated.downloads.artifact.path);
        assertEquals("https://libraries.minecraft.net/net/java/dev/jna/jna/5.13.0/jna-5.13.0.jar",
                outdated.downloads.artifact.url);
        assertFalse(outdated._skip);

        assertEquals("net.java.dev.jna:jna:5.13.0", upToDate.name);
        assertNull(upToDate.downloads);
    }

    @Test
    void preProcessLibrariesUpgradesOutdatedAsm() {
        DependentLibrary outdated = library("org.ow2.asm:asm-all:4.1");
        DependentLibrary upToDate = library("org.ow2.asm:asm-all:5.2");
        Tools.preProcessLibraries(new DependentLibrary[]{outdated, upToDate});

        assertEquals("org.ow2.asm:asm-all:5.0.4", outdated.name);
        assertNull(outdated.url);
        assertEquals("org/ow2/asm/asm-all/5.0.4/asm-all-5.0.4.jar", outdated.downloads.artifact.path);
        assertEquals("e6244859997b3d4237a552669279780876228909", outdated.downloads.artifact.sha1);
        assertEquals("org.ow2.asm:asm-all:5.2", upToDate.name);
    }

    @Test
    void generateLibClasspathSkipsSkippedLibrariesAndDeduplicates() {
        JMinecraftVersionList.Version version = new JMinecraftVersionList.Version();
        version.libraries = new DependentLibrary[]{
            library("com.google.code.gson:gson:2.8.0"),
            library("com.google.code.gson:gson:2.8.0"),
            library("org.lwjgl:lwjgl:3.3.1")
        };
        String[] classpath = Tools.generateLibClasspath(version);
        assertArrayEquals(new String[]{
            Tools.DIR_HOME_LIBRARY + "/com/google/code/gson/gson/2.8.0/gson-2.8.0.jar"
        }, classpath);
    }

    @Test
    void generateLaunchClassPathIgnoresMissingJarsButAlwaysAppendsTheClientJar() throws IOException {
        JMinecraftVersionList.Version version = new JMinecraftVersionList.Version();
        version.id = "1.20.1";
        version.libraries = new DependentLibrary[]{library("group:missing:1.0")};

        String classpath = Tools.generateLaunchClassPath(version);
        assertEquals(Tools.DIR_HOME_VERSION + "/1.20.1/1.20.1.jar", classpath);
        assertFalse(classpath.contains("missing"));
    }

    @Test
    void generateLaunchClassPathKeepsExistingLibraries(@TempDir Path tempDir) throws IOException {
        assumeTrue(Tools.DIR_HOME_LIBRARY != null && !Tools.DIR_HOME_LIBRARY.startsWith("null"),
                "requires POJAV_GAME_DIR to be set");
        String path = "group/existing/1.0/existing-1.0.jar";
        File jar = new File(Tools.DIR_HOME_LIBRARY, path);
        jar.getParentFile().mkdirs();
        Tools.write(jar.getAbsolutePath(), "jar");
        try {
            JMinecraftVersionList.Version version = new JMinecraftVersionList.Version();
            version.id = "1.20.1";
            version.libraries = new DependentLibrary[]{library("group:existing:1.0", path)};
            assertEquals(Tools.DIR_HOME_LIBRARY + "/" + path + ":"
                    + Tools.DIR_HOME_VERSION + "/1.20.1/1.20.1.jar",
                    Tools.generateLaunchClassPath(version));
        } finally {
            jar.delete();
        }
    }

    @Test
    void writeAndReadRoundTripThroughTheFilesystem(@TempDir Path tempDir) throws IOException {
        File file = tempDir.resolve("nested/dir/file.txt").toFile();
        Tools.write(file.getAbsolutePath(), "hello world");
        assertTrue(file.exists());
        assertEquals("hello world", Tools.read(file.getAbsolutePath()));

        Tools.write(file.getAbsolutePath(), "bytes".getBytes("UTF-8"));
        assertEquals("bytes", Tools.read(file.getAbsolutePath()));
    }

    @Test
    void readAndConvertStreamHandleContentLargerThanTheInternalBuffer() throws IOException {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            builder.append("0123456789");
        }
        String expected = builder.toString();
        assertEquals(expected, Tools.read(new ByteArrayInputStream(expected.getBytes("UTF-8"))));
        assertEquals(expected, Tools.convertStream(new ByteArrayInputStream(expected.getBytes("UTF-8"))));
        assertEquals("", Tools.convertStream(new ByteArrayInputStream(new byte[0])));
    }

    @Test
    void convertStreamHonoursTheGivenCharset() throws IOException {
        byte[] utf8 = "héllo".getBytes("UTF-8");
        assertEquals("héllo", Tools.convertStream(new ByteArrayInputStream(utf8), Charset.forName("UTF-8")));
    }

    @Test
    void copyTransfersTheWholeStream() throws IOException {
        byte[] content = new byte[20000];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i % 128);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Tools.copy(new ByteArrayInputStream(content), output);
        assertArrayEquals(content, output.toByteArray());
    }

    @Test
    void lastFileModifiedIgnoresDirectoriesAndReturnsTheNewestFile(@TempDir Path tempDir) throws IOException {
        Files.createDirectory(tempDir.resolve("subdir"));
        File older = tempDir.resolve("older.txt").toFile();
        File newer = tempDir.resolve("newer.txt").toFile();
        Tools.write(older.getAbsolutePath(), "older");
        Tools.write(newer.getAbsolutePath(), "newer");
        assertTrue(older.setLastModified(1000L));
        assertTrue(newer.setLastModified(100000L));

        assertEquals(newer, Tools.lastFileModified(tempDir.toString()));
    }

    @Test
    void lastFileModifiedReturnsNullForAnEmptyDirectory(@TempDir Path tempDir) {
        assertNull(Tools.lastFileModified(tempDir.toString()));
    }

    @Test
    void moveRecursiveMovesAFileIntoAnExistingDirectory(@TempDir Path tempDir) throws IOException {
        Path to = tempDir.resolve("to");
        to.toFile().mkdirs();
        Path file = tempDir.resolve("file.txt");
        Tools.write(file.toString(), "content");

        Tools.moveRecursive(file.toString(), to.toString());

        assertFalse(file.toFile().exists());
        assertEquals("content", Tools.read(to.resolve("file.txt").toString()));
    }

    @Test
    void moveRecursiveLeavesTheTreeAloneWhenTheDestinationIsMissing(@TempDir Path tempDir)
            throws IOException {
        Path from = tempDir.resolve("from");
        Path to = tempDir.resolve("to");
        Tools.write(from.resolve("child/file.txt").toString(), "content");

        Tools.moveRecursive(from.toString(), to.toString());

        // The destination directories are never created, so the renames fail and nothing moves.
        assertFalse(to.toFile().exists());
        assertEquals("content", Tools.read(from.resolve("child/file.txt").toString()));
    }

    @Test
    void moveInsideMovesTheChildrenAndDropsTheSourceDirectory(@TempDir Path tempDir) throws IOException {
        Path from = tempDir.resolve("from");
        Path to = tempDir.resolve("to");
        Tools.write(from.resolve("a.txt").toString(), "a");
        Tools.write(from.resolve("dir/b.txt").toString(), "b");
        to.toFile().mkdirs();

        Tools.moveInside(from.toString(), to.toString());

        assertFalse(from.toFile().exists());
        assertTrue(to.resolve("dir").toFile().isDirectory());
        assertEquals("a", Tools.read(to.resolve("a.txt").toString()));
        assertEquals("b", Tools.read(to.resolve("dir/b.txt").toString()));
    }
}
