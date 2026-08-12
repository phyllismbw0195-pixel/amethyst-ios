package net.kdt.pojavlaunch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.kdt.pojavlaunch.value.DependentLibrary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Covers {@link Tools#getVersionInfo}, which reads version manifests from the game directory,
 * so it needs POJAV_GAME_DIR to point somewhere writable.
 */
class ToolsVersionInfoTest {
    private static final String PARENT = "1.20.1";

    @BeforeAll
    static void requireGameDirectory() {
        assumeTrue(Tools.DIR_HOME_VERSION != null && !Tools.DIR_HOME_VERSION.startsWith("null"),
                "requires POJAV_GAME_DIR to be set");
    }

    @BeforeEach
    void writeParentManifest() throws IOException {
        writeVersion(PARENT, "{"
                + "\"id\": \"" + PARENT + "\","
                + "\"assets\": \"5\","
                + "\"mainClass\": \"net.minecraft.client.main.Main\","
                + "\"type\": \"release\","
                + "\"releaseTime\": \"2023-06-12T13:25:51+00:00\","
                + "\"libraries\": ["
                + "  {\"name\": \"com.google.code.gson:gson:2.8.0\"},"
                + "  {\"name\": \"org.lwjgl:lwjgl:3.3.1\"},"
                + "  {\"name\": \"commons-io:commons-io:2.11.0\"}"
                + "],"
                + "\"arguments\": {\"game\": [\"--username\", \"${auth_player_name}\", \"--version\", \"${version_name}\"]}"
                + "}");
    }

    private static void writeVersion(String name, String json) throws IOException {
        Tools.write(Tools.DIR_HOME_VERSION + "/" + name + "/" + name + ".json", json);
    }

    private static List<String> stringArguments(JMinecraftVersionList.Version version) {
        List<String> arguments = new ArrayList<>();
        for (Object argument : version.arguments.game) {
            if (argument instanceof String) {
                arguments.add((String) argument);
            }
        }
        return arguments;
    }

    private static List<String> libraryNames(JMinecraftVersionList.Version version) {
        List<String> names = new ArrayList<>();
        for (DependentLibrary library : version.libraries) {
            names.add(library.name);
        }
        return names;
    }

    @Test
    void standaloneVersionIsReturnedAsIs() throws IOException {
        JMinecraftVersionList.Version version = Tools.getVersionInfo(PARENT);
        assertEquals(PARENT, version.id);
        assertEquals("net.minecraft.client.main.Main", version.mainClass);
        assertEquals(Arrays.asList("--username", "${auth_player_name}", "--version", "${version_name}"),
                stringArguments(version));
    }

    @Test
    void versionInheritingFromItselfIsNotMerged() throws IOException {
        writeVersion("self", "{\"id\": \"self\", \"inheritsFrom\": \"self\", \"libraries\": []}");
        JMinecraftVersionList.Version version = Tools.getVersionInfo("self");
        assertEquals("self", version.id);
        assertEquals("self", version.inheritsFrom);
    }

    @Test
    void inheritedVersionOverridesScalarFieldsAndFusesLibraries() throws IOException {
        writeVersion("fabric", "{"
                + "\"id\": \"fabric\","
                + "\"inheritsFrom\": \"" + PARENT + "\","
                + "\"mainClass\": \"net.fabricmc.loader.impl.launch.knot.KnotClient\","
                + "\"type\": \"custom\","
                + "\"libraries\": ["
                + "  {\"name\": \"com.google.code.gson:gson:2.10.1\"},"
                + "  {\"name\": \"net.fabricmc:fabric-loader:0.14.21\"}"
                + "]"
                + "}");

        JMinecraftVersionList.Version version = Tools.getVersionInfo("fabric");

        assertEquals("fabric", version.id);
        assertEquals(PARENT, version.inheritsFrom);
        assertEquals("net.fabricmc.loader.impl.launch.knot.KnotClient", version.mainClass);
        assertEquals("custom", version.type);
        // The parent assets index is kept because the custom manifest does not declare one.
        assertEquals("5", version.assets);

        List<String> names = libraryNames(version);
        assertTrue(names.contains("com.google.code.gson:gson:2.10.1"), names.toString());
        assertTrue(names.contains("net.fabricmc:fabric-loader:0.14.21"), names.toString());
        assertTrue(names.contains("commons-io:commons-io:2.11.0"), names.toString());
        assertEquals(1, Collections.frequency(names, "com.google.code.gson:gson:2.10.1"),
                "the overriding library must appear exactly once");
        assertEquals(0, Collections.frequency(names, "com.google.code.gson:gson:2.8.0"),
                "the overridden library must be dropped");

        // preProcessLibraries also ran on the fused list.
        for (DependentLibrary library : version.libraries) {
            if (library.name.startsWith("org.lwjgl")) {
                assertTrue(library._skip);
            }
        }
    }

    @Test
    void customGameArgumentsAreAppendedWithoutDuplicatingParentOnes() throws IOException {
        writeVersion("args", "{"
                + "\"id\": \"args\","
                + "\"inheritsFrom\": \"" + PARENT + "\","
                + "\"libraries\": [],"
                + "\"arguments\": {\"game\": [\"--username\", \"overridden\", \"--tweakClass\", \"some.Tweaker\"]}"
                + "}");

        JMinecraftVersionList.Version version = Tools.getVersionInfo("args");

        assertEquals(Arrays.asList("--username", "${auth_player_name}", "--version", "${version_name}",
                "--tweakClass", "some.Tweaker"), stringArguments(version));
    }

    @Test
    void missingManifestIsReportedAsARuntimeException() {
        File missing = new File(Tools.DIR_HOME_VERSION, "does-not-exist");
        assertTrue(!missing.exists() || missing.isDirectory());
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> Tools.getVersionInfo("does-not-exist"));
        assertNotNull(exception.getCause());
    }
}
