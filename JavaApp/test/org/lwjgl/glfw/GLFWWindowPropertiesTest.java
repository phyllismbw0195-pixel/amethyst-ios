package org.lwjgl.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GLFWWindowPropertiesTest {
    @Test
    void freshPropertiesStartUnsetWithEmptyModeMaps() {
        GLFWWindowProperties properties = new GLFWWindowProperties();
        assertEquals(0, properties.width);
        assertEquals(0, properties.height);
        assertEquals(0f, properties.x);
        assertEquals(0f, properties.y);
        assertEquals(0L, properties.monitor);
        assertNull(properties.title);
        assertFalse(properties.shouldClose);
        assertFalse(properties.isInitialSizeCalled);
        assertFalse(properties.isCursorEntered);
        assertTrue(properties.inputModes.isEmpty());
        assertTrue(properties.windowAttribs.isEmpty());
    }

    @Test
    void inputModesAndWindowAttributesAreStoredPerWindow() {
        GLFWWindowProperties properties = new GLFWWindowProperties();
        properties.inputModes.put(GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
        properties.windowAttribs.put(GLFW.GLFW_HOVERED, GLFW.GLFW_TRUE);

        assertEquals(GLFW.GLFW_CURSOR_DISABLED, properties.inputModes.get(GLFW.GLFW_CURSOR));
        assertEquals(GLFW.GLFW_TRUE, properties.windowAttribs.get(GLFW.GLFW_HOVERED));
        assertNull(properties.inputModes.get(GLFW.GLFW_RAW_MOUSE_MOTION));
    }

    @Test
    void toStringReportsGeometry() {
        GLFWWindowProperties properties = new GLFWWindowProperties();
        properties.width = 1920;
        properties.height = 1080;
        properties.x = 12.5f;
        properties.y = 7f;
        assertEquals("width=1920, height=1080, x=12.5, y=7.0, ", properties.toString());
    }
}
