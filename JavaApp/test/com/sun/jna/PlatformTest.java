package com.sun.jna;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The patched JNA {@code Platform} always reports an ARM64 macOS host so that mods and libraries
 * loaded by the launcher pick the darwin native bindings.
 */
class PlatformTest {
    @Test
    void osTypeIsAlwaysMac() {
        assertEquals(Platform.MAC, Platform.getOSType());
        assertFalse(Platform.isAndroid());
        assertFalse(Platform.isLinux());
        assertFalse(Platform.isWindows());
        assertFalse(Platform.isWindowsCE());
        assertFalse(Platform.isAIX());
        assertFalse(Platform.isSolaris());
        assertFalse(Platform.isFreeBSD());
        assertFalse(Platform.isOpenBSD());
        assertFalse(Platform.isNetBSD());
        assertFalse(Platform.isDragonFlyBSD());
        assertFalse(Platform.isGNU());
        assertFalse(Platform.iskFreeBSD());
        assertFalse(Platform.isX11());
    }

    @Test
    void architectureIsReportedAsArm64() {
        assertTrue(Platform.isARM());
        assertTrue(Platform.is64Bit());
        assertFalse(Platform.isIntel());
        assertFalse(Platform.isPPC());
        assertFalse(Platform.isSPARC());
        assertFalse(Platform.isMIPS());
        assertFalse(Platform.isLoongArch());
        assertFalse(Platform.isSoftFloat());
        assertTrue(Platform.hasRuntimeExec());
    }

    @Test
    void capabilityFlagsMatchTheHostedJvm() {
        assertTrue(Platform.RO_FIELDS);
        assertTrue(Platform.HAS_BUFFERS);
        assertTrue(Platform.HAS_AWT);
        assertFalse(Platform.HAS_JAWT);
        assertFalse(Platform.HAS_DLL_CALLBACKS);
        assertEquals("c", Platform.C_LIBRARY_NAME);
        assertEquals("m", Platform.MATH_LIBRARY_NAME);
        assertEquals(System.getProperty("os.arch"), Platform.ARCH);
    }

    @Test
    void resourcePrefixIsAlwaysDarwinFlavoured() {
        assertEquals("darwin-" + System.getProperty("os.arch"), Platform.RESOURCE_PREFIX);
        assertEquals("darwin-aarch64", Platform.getNativeLibraryResourcePrefix(Platform.MAC, "aarch64", "Mac OS X"));
        // The OS type and name are deliberately ignored by the patched implementation.
        assertEquals("darwin-x86", Platform.getNativeLibraryResourcePrefix(Platform.LINUX, "x86", "Linux"));
    }

    @Test
    void architectureNamesAreNotCanonicalized() {
        assertEquals("aarch64", Platform.getCanonicalArchitecture("aarch64", Platform.MAC));
        assertEquals("x86-64", Platform.getCanonicalArchitecture("x86-64", Platform.LINUX));
    }

    @Test
    void isMacIsTrueForCallersThatAreNotVoiceChatMods() {
        assertTrue(Platform.isMac());
    }
}
