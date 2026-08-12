package android.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ContainerHelpersTest {
    @Test
    void intBinarySearchFindsExistingValues() {
        int[] array = {1, 3, 5, 7, 9};
        for (int i = 0; i < array.length; i++) {
            assertEquals(i, ContainerHelpers.binarySearch(array, array.length, array[i]));
        }
    }

    @Test
    void intBinarySearchReturnsInsertionPointForMissingValues() {
        int[] array = {1, 3, 5, 7, 9};
        assertEquals(~0, ContainerHelpers.binarySearch(array, array.length, 0));
        assertEquals(~1, ContainerHelpers.binarySearch(array, array.length, 2));
        assertEquals(~5, ContainerHelpers.binarySearch(array, array.length, 10));
    }

    @Test
    void intBinarySearchOnlyLooksAtTheGivenSize() {
        int[] array = {1, 3, 5, 0, 0};
        assertEquals(~2, ContainerHelpers.binarySearch(array, 2, 4));
        assertEquals(~0, ContainerHelpers.binarySearch(array, 0, 1));
    }

    @Test
    void longBinarySearchFindsExistingValues() {
        long[] array = {-8L, 0L, 4L, Long.MAX_VALUE};
        for (int i = 0; i < array.length; i++) {
            assertEquals(i, ContainerHelpers.binarySearch(array, array.length, array[i]));
        }
    }

    @Test
    void longBinarySearchReturnsInsertionPointForMissingValues() {
        long[] array = {-8L, 0L, 4L, Long.MAX_VALUE};
        assertEquals(~0, ContainerHelpers.binarySearch(array, array.length, Long.MIN_VALUE));
        assertEquals(~2, ContainerHelpers.binarySearch(array, array.length, 1L));
        assertEquals(~3, ContainerHelpers.binarySearch(array, array.length, Long.MAX_VALUE - 1));
    }
}
