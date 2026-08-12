package android.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Covers the collection views {@link ArrayMap} exposes through {@link MapCollections}. */
class MapCollectionsTest {
    private static ArrayMap<String, Integer> mapOf(int count) {
        ArrayMap<String, Integer> map = new ArrayMap<>();
        for (int i = 0; i < count; i++) {
            map.put("key" + i, i);
        }
        return map;
    }

    @Test
    void viewsAreCachedAndReflectTheMap() {
        ArrayMap<String, Integer> map = mapOf(3);
        assertTrue(map.keySet() == map.keySet());
        assertTrue(map.values() == map.values());
        assertTrue(map.entrySet() == map.entrySet());

        assertEquals(3, map.keySet().size());
        assertEquals(3, map.values().size());
        assertEquals(3, map.entrySet().size());

        map.clear();
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    void keySetIteratesInIndexOrderAndSupportsRemoval() {
        ArrayMap<String, Integer> map = mapOf(4);
        List<String> keys = new ArrayList<>();
        for (String key : map.keySet()) {
            keys.add(key);
        }
        assertEquals(4, keys.size());
        assertEquals(map.keyAt(0), keys.get(0));

        Iterator<String> it = map.keySet().iterator();
        assertThrows(IllegalStateException.class, it::remove);
        String removed = it.next();
        it.remove();
        assertFalse(map.containsKey(removed));
        assertEquals(3, map.size());
    }

    @Test
    void keySetMutatorsThatWouldAddEntriesAreUnsupported() {
        Set<String> keys = mapOf(2).keySet();
        assertThrows(UnsupportedOperationException.class, () -> keys.add("nope"));
        assertThrows(UnsupportedOperationException.class, () -> keys.addAll(Arrays.asList("nope")));
    }

    @Test
    void keySetRemoveAndBulkOperationsMutateTheMap() {
        ArrayMap<String, Integer> map = mapOf(4);
        Set<String> keys = map.keySet();

        assertTrue(keys.contains("key1"));
        assertFalse(keys.contains("absent"));
        assertTrue(keys.containsAll(Arrays.asList("key1", "key2")));
        assertFalse(keys.containsAll(Arrays.asList("key1", "absent")));

        assertTrue(keys.remove("key1"));
        assertFalse(keys.remove("key1"));
        assertEquals(3, map.size());

        assertTrue(keys.removeAll(Arrays.asList("key2", "absent")));
        assertFalse(keys.removeAll(Arrays.asList("absent")));

        assertTrue(keys.retainAll(Arrays.asList("key0")));
        assertFalse(keys.retainAll(Arrays.asList("key0")));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key0"));

        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void keySetEqualsAndHashCodeMatchJdkSets() {
        ArrayMap<String, Integer> map = mapOf(3);
        Set<String> expected = new HashSet<>(Arrays.asList("key0", "key1", "key2"));
        assertEquals(expected.hashCode(), map.keySet().hashCode());
        assertTrue(map.keySet().equals(expected));
        assertTrue(map.keySet().equals(map.keySet()));
        assertFalse(map.keySet().equals(Collections.singleton("key0")));
        assertFalse(map.keySet().equals("not a set"));
    }

    @Test
    void keySetToArrayCopiesKeys() {
        ArrayMap<String, Integer> map = mapOf(2);
        Object[] untyped = map.keySet().toArray();
        assertEquals(2, untyped.length);
        assertEquals(map.keyAt(0), untyped[0]);

        String[] tooSmall = map.keySet().toArray(new String[0]);
        assertEquals(2, tooSmall.length);
        assertEquals(map.keyAt(1), tooSmall[1]);

        String[] tooLarge = map.keySet().toArray(new String[4]);
        assertEquals(4, tooLarge.length);
        assertNull(tooLarge[2]);
    }

    @Test
    void valuesCollectionSupportsLookupIterationAndRemoval() {
        ArrayMap<String, Integer> map = mapOf(4);
        Collection<Integer> values = map.values();

        assertTrue(values.contains(2));
        assertFalse(values.contains(99));
        assertTrue(values.containsAll(Arrays.asList(1, 2)));
        assertFalse(values.containsAll(Arrays.asList(1, 99)));

        List<Integer> iterated = new ArrayList<>();
        for (Integer value : values) {
            iterated.add(value);
        }
        assertEquals(4, iterated.size());

        assertTrue(values.remove(1));
        assertFalse(values.remove(1));
        assertEquals(3, map.size());

        assertTrue(values.removeAll(Arrays.asList(2, 99)));
        assertFalse(values.removeAll(Arrays.asList(99)));

        assertTrue(values.retainAll(Arrays.asList(0)));
        assertFalse(values.retainAll(Arrays.asList(0)));
        assertEquals(1, map.size());
        assertEquals(0, map.get("key0"));

        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void valuesCollectionMutatorsThatWouldAddEntriesAreUnsupported() {
        Collection<Integer> values = mapOf(2).values();
        assertThrows(UnsupportedOperationException.class, () -> values.add(5));
        assertThrows(UnsupportedOperationException.class, () -> values.addAll(Arrays.asList(5)));
    }

    @Test
    void valuesToArrayCopiesValues() {
        ArrayMap<String, Integer> map = mapOf(2);
        assertEquals(2, map.values().toArray().length);
        Integer[] typed = map.values().toArray(new Integer[0]);
        assertEquals(2, typed.length);
        assertTrue(Arrays.asList(typed).containsAll(Arrays.asList(0, 1)));
    }

    @Test
    void entrySetIteratorExposesASingleReusedEntry() {
        ArrayMap<String, Integer> map = mapOf(2);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        Map.Entry<String, Integer> first = it.next();
        Map.Entry<String, Integer> second = it.next();
        assertTrue(first == second);
        assertFalse(it.hasNext());
    }

    @Test
    void entrySetEntrySupportsGetSetAndValueSemantics() {
        ArrayMap<String, Integer> map = mapOf(1);
        Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertEquals("key0", entry.getKey());
        assertEquals(0, entry.getValue());
        assertEquals("key0=0", entry.toString());
        assertEquals("key0".hashCode() ^ Integer.valueOf(0).hashCode(), entry.hashCode());
        assertEquals(0, entry.setValue(7));
        assertEquals(7, map.get("key0"));

        Map<String, Integer> expected = new LinkedHashMap<>();
        expected.put("key0", 7);
        assertTrue(entry.equals(expected.entrySet().iterator().next()));
        assertFalse(entry.equals("not an entry"));
    }

    @Test
    void invalidEntryAccessIsRejected() {
        ArrayMap<String, Integer> map = mapOf(1);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        Map.Entry<String, Integer> entry = it.next();
        it.remove();
        assertThrows(IllegalStateException.class, entry::getKey);
        assertThrows(IllegalStateException.class, entry::getValue);
        assertThrows(IllegalStateException.class, () -> entry.setValue(1));
        assertThrows(IllegalStateException.class, () -> entry.hashCode());
        assertThrows(IllegalStateException.class, it::remove);
        assertTrue(map.isEmpty());
    }

    @Test
    void entrySetContainsAddAllAndClearOperateOnTheMap() {
        ArrayMap<String, Integer> map = mapOf(2);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        Map<String, Integer> other = new HashMap<>();
        other.put("key0", 0);
        assertTrue(entries.containsAll(other.entrySet()));

        other.put("key0", 42);
        assertFalse(entries.containsAll(other.entrySet()));
        assertFalse(entries.contains("not an entry"));

        Map<String, Integer> added = new LinkedHashMap<>();
        added.put("key9", 9);
        assertTrue(entries.addAll(added.entrySet()));
        assertEquals(9, map.get("key9"));
        assertFalse(entries.addAll(added.entrySet()));

        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void entrySetEqualsAndHashCodeMatchJdkMaps() {
        ArrayMap<String, Integer> map = mapOf(3);
        Map<String, Integer> jdkMap = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            jdkMap.put("key" + i, i);
        }
        assertEquals(jdkMap.entrySet().hashCode(), map.entrySet().hashCode());
        assertTrue(map.entrySet().equals(map.entrySet()));
        assertNotEquals(map.entrySet(), Collections.emptySet());
    }

    @Test
    void unsupportedEntrySetMutatorsThrow() {
        ArrayMap<String, Integer> map = mapOf(2);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        Map.Entry<String, Integer> entry = new HashMap<>(Collections.singletonMap("key0", 0))
                .entrySet().iterator().next();
        assertThrows(UnsupportedOperationException.class, () -> entries.add(entry));
        assertThrows(UnsupportedOperationException.class, () -> entries.remove(entry));
        assertThrows(UnsupportedOperationException.class,
                () -> entries.removeAll(Collections.singletonList(entry)));
        assertThrows(UnsupportedOperationException.class,
                () -> entries.retainAll(Collections.singletonList(entry)));
        assertThrows(UnsupportedOperationException.class, entries::toArray);
        assertThrows(UnsupportedOperationException.class,
                () -> entries.toArray(new Map.Entry[0]));
    }
}
