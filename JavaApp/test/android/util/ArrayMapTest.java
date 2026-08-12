package android.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ArrayMapTest {
    private static ArrayMap<String, Integer> mapOf(int count) {
        ArrayMap<String, Integer> map = new ArrayMap<>();
        for (int i = 0; i < count; i++) {
            map.put("key" + i, i);
        }
        return map;
    }

    @Test
    void newMapIsEmpty() {
        ArrayMap<String, Integer> map = new ArrayMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("missing"));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue(1));
        assertEquals("{}", map.toString());
    }

    @Test
    void putReturnsPreviousValueAndReplacesIt() {
        ArrayMap<String, Integer> map = new ArrayMap<>();
        assertNull(map.put("a", 1));
        assertEquals(1, map.put("a", 2));
        assertEquals(2, map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    void putGrowsBeyondTheInitialCapacity() {
        ArrayMap<String, Integer> map = mapOf(64);
        assertEquals(64, map.size());
        for (int i = 0; i < 64; i++) {
            assertEquals(i, map.get("key" + i));
        }
    }

    @Test
    void keysAreStoredSortedByHashSoLookupsStayConsistent() {
        ArrayMap<String, Integer> map = mapOf(32);
        int[] hashes = new int[map.size()];
        for (int i = 0; i < map.size(); i++) {
            hashes[i] = map.keyAt(i).hashCode();
        }
        int[] sorted = hashes.clone();
        Arrays.sort(sorted);
        assertArrayEqualsInt(sorted, hashes);
    }

    private static void assertArrayEqualsInt(int[] expected, int[] actual) {
        assertEquals(Arrays.toString(expected), Arrays.toString(actual));
    }

    @Test
    void nullKeysAndValuesAreSupported() {
        ArrayMap<String, String> map = new ArrayMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals(2, map.size());
        assertEquals("nullKey", map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    void indexOfKeyReportsInsertionPointWhenAbsent() {
        ArrayMap<String, Integer> map = mapOf(4);
        assertTrue(map.indexOfKey("key0") >= 0);
        assertTrue(map.indexOfKey("absent") < 0);
        assertTrue(new ArrayMap<String, Integer>().indexOfKey("absent") < 0);
        assertTrue(new ArrayMap<String, Integer>().indexOfKey(null) < 0);
    }

    @Test
    void keyAtValueAtAndSetValueAtOperateOnTheBackingArray() {
        ArrayMap<String, Integer> map = mapOf(3);
        int index = map.indexOfKey("key1");
        assertEquals("key1", map.keyAt(index));
        assertEquals(1, map.valueAt(index));
        assertEquals(1, map.setValueAt(index, 42));
        assertEquals(42, map.get("key1"));
    }

    @Test
    void removeAndRemoveAtShrinkTheMap() {
        ArrayMap<String, Integer> map = mapOf(16);
        assertEquals(0, map.remove("key0"));
        assertNull(map.remove("key0"));
        assertEquals(15, map.size());

        int index = map.indexOfKey("key9");
        assertEquals(9, map.removeAt(index));
        assertFalse(map.containsKey("key9"));

        // Removing most entries triggers the array shrinking path.
        for (int i = 1; i < 16; i++) {
            map.remove("key" + i);
        }
        assertTrue(map.isEmpty());
    }

    @Test
    void removeAtOfLastEntryReleasesStorage() {
        ArrayMap<String, Integer> map = mapOf(1);
        assertEquals(0, map.removeAt(0));
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        // The map must still be usable after all storage was released.
        map.put("again", 5);
        assertEquals(5, map.get("again"));
    }

    @Test
    void clearReleasesStorageWhileEraseKeepsCapacity() {
        ArrayMap<String, Integer> map = mapOf(8);
        map.clear();
        assertEquals(0, map.size());
        map.put("a", 1);
        assertEquals(1, map.size());

        ArrayMap<String, Integer> erased = mapOf(8);
        erased.erase();
        assertEquals(0, erased.size());
        assertNull(erased.get("key0"));
    }

    @Test
    void copyConstructorAndPutAllCopyEntries() {
        ArrayMap<String, Integer> source = mapOf(5);
        assertEquals(source, new ArrayMap<>(source));
        assertEquals(0, new ArrayMap<String, Integer>(null).size());

        ArrayMap<String, Integer> target = new ArrayMap<>();
        target.putAll(source);
        assertEquals(source, target);

        // putAll on a non empty map goes through the slower per entry path
        ArrayMap<String, Integer> nonEmpty = new ArrayMap<>();
        nonEmpty.put("extra", -1);
        nonEmpty.putAll(source);
        assertEquals(6, nonEmpty.size());
        assertEquals(-1, nonEmpty.get("extra"));

        Map<String, Integer> jdkMap = new LinkedHashMap<>();
        jdkMap.put("x", 10);
        jdkMap.put("y", 11);
        ArrayMap<String, Integer> fromJdk = new ArrayMap<>();
        fromJdk.putAll(jdkMap);
        assertEquals(jdkMap, fromJdk);
    }

    @Test
    void ensureCapacityKeepsExistingEntries() {
        ArrayMap<String, Integer> map = mapOf(3);
        map.ensureCapacity(64);
        assertEquals(3, map.size());
        assertEquals(2, map.get("key2"));
    }

    @Test
    void appendAddsToTheEndAndValidateDetectsDuplicates() {
        ArrayMap<Integer, String> map = new ArrayMap<>(8);
        // Integer hash codes equal their value, so appending in order stays sorted.
        map.append(1, "one");
        map.append(2, "two");
        assertEquals(2, map.size());
        assertEquals("two", map.get(2));
        map.validate();

        map.append(2, "duplicate");
        assertThrows(IllegalArgumentException.class, map::validate);
    }

    @Test
    void appendFallsBackToPutWhenOutOfOrder() {
        ArrayMap<Integer, String> map = new ArrayMap<>(8);
        map.append(5, "five");
        map.append(1, "one");
        assertEquals(2, map.size());
        assertEquals("one", map.get(1));
        assertEquals("five", map.get(5));
        map.validate();
    }

    @Test
    void appendThrowsWhenBackingArrayIsFull() {
        ArrayMap<Integer, String> map = new ArrayMap<>(1);
        map.append(1, "one");
        assertThrows(IllegalStateException.class, () -> map.append(2, "two"));
    }

    @Test
    void immutableEmptyMapCannotGrow() {
        assertThrows(UnsupportedOperationException.class, () -> ArrayMap.EMPTY.put("a", "b"));
        assertTrue(ArrayMap.EMPTY.isEmpty());
    }

    @Test
    void equalsAndHashCodeMatchJdkMapSemantics() {
        ArrayMap<String, Integer> map = mapOf(3);
        Map<String, Integer> jdkMap = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            jdkMap.put("key" + i, i);
        }
        assertEquals(map, map);
        assertEquals(map, jdkMap);
        assertEquals(jdkMap.hashCode(), map.hashCode());

        assertNotEquals(map, "not a map");
        assertNotEquals(map, mapOf(2));

        ArrayMap<String, Integer> differentValue = mapOf(3);
        differentValue.put("key1", 99);
        assertNotEquals(map, differentValue);

        ArrayMap<String, Integer> withNullValue = mapOf(3);
        withNullValue.put("key1", null);
        assertNotEquals(map, withNullValue);
        assertNotEquals(withNullValue, map);
    }

    @Test
    void toStringRendersEntriesAndSelfReferences() {
        ArrayMap<Integer, String> map = new ArrayMap<>();
        map.put(1, "one");
        assertEquals("{1=one}", map.toString());

        ArrayMap<Object, Object> selfReferencing = new ArrayMap<>();
        selfReferencing.put(selfReferencing, selfReferencing);
        assertEquals("{(this Map)=(this Map)}", selfReferencing.toString());
    }

    @Test
    void collectionHelpersOperateOnKeys() {
        ArrayMap<String, Integer> map = mapOf(4);
        assertTrue(map.containsAll(Arrays.asList("key0", "key1")));
        assertFalse(map.containsAll(Arrays.asList("key0", "absent")));

        assertTrue(map.removeAll(Arrays.asList("key0", "absent")));
        assertFalse(map.removeAll(Arrays.asList("absent")));
        assertEquals(3, map.size());

        assertTrue(map.retainAll(Arrays.asList("key1")));
        assertFalse(map.retainAll(Arrays.asList("key1")));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key1"));
    }
}
