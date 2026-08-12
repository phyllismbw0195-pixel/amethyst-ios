package net.kdt.pojavlaunch.utils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JSONUtilsTest {
    @Test
    void singleValueSubstitutesEveryPlaceholder() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("auth_player_name", "Steve");
        values.put("version_name", "1.20.1");
        assertEquals("Steve plays 1.20.1 as Steve", JSONUtils.insertSingleJSONValue(
                "${auth_player_name} plays ${version_name} as ${auth_player_name}", values));
    }

    @Test
    void unknownPlaceholdersAreLeftUntouched() {
        Map<String, String> values = new HashMap<>();
        values.put("known", "yes");
        assertEquals("yes ${unknown}", JSONUtils.insertSingleJSONValue("${known} ${unknown}", values));
    }

    @Test
    void nullValuesAreReplacedWithAnEmptyStringInTheMapAndTheOutput() {
        Map<String, String> values = new HashMap<>();
        values.put("xuid", null);
        assertEquals("--xuid ", JSONUtils.insertSingleJSONValue("--xuid ${xuid}", values));
        assertEquals("", values.get("xuid"));
    }

    @Test
    void emptyMapAndEmptyValueAreNoOps() {
        assertEquals("${a}", JSONUtils.insertSingleJSONValue("${a}", new HashMap<>()));
        assertEquals("", JSONUtils.insertSingleJSONValue("", new HashMap<>()));
    }

    @Test
    void listSubstitutionReplacesInPlaceAndReturnsTheSameArray() {
        Map<String, String> values = new HashMap<>();
        values.put("auth_player_name", "Alex");
        values.put("auth_uuid", "0123");
        String[] args = {"--username", "${auth_player_name}", "--uuid", "${auth_uuid}", "--demo"};
        String[] result = JSONUtils.insertJSONValueList(args, values);
        assertSame(args, result);
        assertArrayEquals(new String[]{"--username", "Alex", "--uuid", "0123", "--demo"}, result);
    }

    @Test
    void emptyArgumentListStaysEmpty() {
        assertArrayEquals(new String[0], JSONUtils.insertJSONValueList(new String[0], new HashMap<>()));
    }
}
