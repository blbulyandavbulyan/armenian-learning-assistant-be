package com.blbulyandavbulyan.larm;

import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.test.json.JsonAssert;
import org.springframework.test.json.JsonComparator;

public final class JsonComparators {

    /**
     * Every property of the expected JSON must be present in the actual one, and arrays must have the same order.
     * Properties which are present only in the actual JSON are ignored, so generated values (e.g. ids)
     * can be left out of the expected JSON and asserted separately.
     * See {@link JSONCompareMode#STRICT_ORDER}
     */
    public static final JsonComparator STRICT_ORDER = JsonAssert.comparator(JSONCompareMode.STRICT_ORDER);

    private JsonComparators() {
    }
}
