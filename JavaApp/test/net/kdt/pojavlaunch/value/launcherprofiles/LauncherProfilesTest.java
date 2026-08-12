package net.kdt.pojavlaunch.value.launcherprofiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import net.kdt.pojavlaunch.Tools;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LauncherProfilesTest {
    private File originalFile;

    @BeforeEach
    void isolateState(@TempDir Path tempDir) {
        originalFile = LauncherProfiles.launcherProfilesFile;
        LauncherProfiles.launcherProfilesFile = tempDir.resolve("launcher_profiles.json").toFile();
        LauncherProfiles.mainProfileJson = null;
    }

    @AfterEach
    void restoreState() {
        LauncherProfiles.launcherProfilesFile = originalFile;
        LauncherProfiles.mainProfileJson = null;
    }

    @Test
    void missingFileYieldsFreshProfilesThatAreCached() {
        MinecraftLauncherProfiles profiles = LauncherProfiles.update();
        assertNotNull(profiles);
        assertSame(profiles, LauncherProfiles.mainProfileJson);
        // Nothing is written until the profiles are updated a second time.
        assertFalse(LauncherProfiles.launcherProfilesFile.exists());
    }

    @Test
    void existingFileIsParsed() throws IOException {
        Tools.write(LauncherProfiles.launcherProfilesFile.getAbsolutePath(), "{"
                + "\"clientToken\": \"token\","
                + "\"analyticsFailcount\": 3,"
                + "\"profiles\": {\"default\": {\"name\": \"Default\", \"lastVersionId\": \"1.20.1\"}},"
                + "\"selectedUser\": {\"account\": \"acc\", \"profile\": \"prof\"}"
                + "}");

        MinecraftLauncherProfiles profiles = LauncherProfiles.update();

        assertEquals("token", profiles.clientToken);
        assertEquals(3, profiles.analyticsFailcount);
        assertEquals("Default", profiles.profiles.get("default").name);
        assertEquals("1.20.1", profiles.profiles.get("default").lastVersionId);
        assertEquals("acc", profiles.selectedUser.account);
    }

    @Test
    void aSecondUpdateWritesTheCachedProfilesBackToDisk() throws IOException {
        MinecraftLauncherProfiles profiles = LauncherProfiles.update();
        profiles.clientToken = "written-token";

        assertSame(profiles, LauncherProfiles.update());
        assertTrue(LauncherProfiles.launcherProfilesFile.exists());
        assertTrue(Tools.read(LauncherProfiles.launcherProfilesFile.getAbsolutePath())
                .contains("written-token"));
    }

    @Test
    void malformedFileIsReportedAsARuntimeException() throws IOException {
        Tools.write(LauncherProfiles.launcherProfilesFile.getAbsolutePath(), "{not json");
        assertThrows(RuntimeException.class, LauncherProfiles::update);
    }

    @Test
    void toJsonRendersTheProfilesTree() {
        MinecraftLauncherProfiles profiles = new MinecraftLauncherProfiles();
        profiles.clientToken = "abc";
        String json = profiles.toJson();
        assertTrue(json.contains("\"clientToken\": \"abc\""), json);
    }
}
