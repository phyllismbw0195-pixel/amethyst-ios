package net.kdt.pojavlaunch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JVersionTest {
    @Test
    void versionNamesContainDotsAndVersionCodesDoNot() {
        assertFalse(JVersion.from("1.8.0").isVersionCode());
        assertTrue(JVersion.from("180").isVersionCode());
        assertEquals("1.8.0", JVersion.from("1.8.0").getVersion());
    }

    @Test
    void versionNameConvertsToVersionCode() {
        JVersion version = JVersion.from("1.8.0");
        assertSame(version, version.toVersionCode());
        assertEquals("180", version.getVersion());
        assertTrue(version.isVersionCode());
    }

    @Test
    void versionCodeConvertsToVersionName() {
        JVersion version = JVersion.from("180");
        assertSame(version, version.toVersionName());
        assertEquals("1.8.0", version.getVersion());
        assertFalse(version.isVersionCode());
    }

    @Test
    void conversionToTheSameRepresentationIsRejected() {
        assertThrows(RuntimeException.class, () -> JVersion.from("180").toVersionCode());
        assertThrows(RuntimeException.class, () -> JVersion.from("1.8.0").toVersionName());
    }

    @Test
    void singleCharacterVersionCodeRoundTrips() {
        assertEquals("8", JVersion.from("8").toVersionName().getVersion());
        assertEquals("8", JVersion.from("8").getVersion());
    }
}
