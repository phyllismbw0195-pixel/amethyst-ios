package android.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ObjectsTest {
    private static class Scalars {
        static String ignoredStatic = "static";
        transient String ignoredTransient = "transient";
        int integer = 1234;
        String string = "hello";
        char character = 'c';
        boolean flag = true;
    }

    private static class Arrays {
        boolean[] booleans = {true, false};
        byte[] bytes = {1, 2};
        char[] chars = {'a', 'b'};
        double[] doubles = {1.5d};
        float[] floats = {2.5f};
        int[] ints = {1, 2, 3};
        long[] longs = {4L};
        short[] shorts = {5};
        String[] strings = {"a", "b"};
    }

    private static class Empty {
    }

    @Test
    void equalHandlesNullsAndIdentity() {
        String value = "value";
        assertTrue(Objects.equal(null, null));
        assertTrue(Objects.equal(value, value));
        assertTrue(Objects.equal("a", "a"));
        assertFalse(Objects.equal("a", "b"));
        assertFalse(Objects.equal(null, "a"));
        assertFalse(Objects.equal("a", null));
    }

    @Test
    void hashCodeOfNullIsZero() {
        assertEquals(0, Objects.hashCode(null));
        assertEquals("a".hashCode(), Objects.hashCode("a"));
    }

    @Test
    void toStringRendersInstanceFieldsAndSkipsStaticAndTransientOnes() {
        String rendered = Objects.toString(new Scalars());
        assertEquals("Scalars[integer=1234,string=\"hello\",character='c',flag=true]", rendered);
    }

    @Test
    void toStringRendersEveryPrimitiveArrayType() {
        String rendered = Objects.toString(new Arrays());
        assertEquals("Arrays[booleans=[true, false],bytes=[1, 2],chars=[a, b],doubles=[1.5],"
                + "floats=[2.5],ints=[1, 2, 3],longs=[4],shorts=[5],strings=[a, b]]", rendered);
    }

    @Test
    void toStringOfFieldlessObjectOnlyRendersTheClassName() {
        assertEquals("Empty[]", Objects.toString(new Empty()));
    }
}
