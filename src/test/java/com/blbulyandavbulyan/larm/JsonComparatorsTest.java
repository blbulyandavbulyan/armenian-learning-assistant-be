package com.blbulyandavbulyan.larm;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The javadoc of {@link org.skyscreamer.jsonassert.JSONCompareMode#STRICT_ORDER} does not make it obvious
 * that a property missing in the actual JSON is a failure and is not silently skipped, so it is pinned here.
 */
class JsonComparatorsTest {

    private static final String EXPECTED_JSON =
            """
            {"id": 1, "text": "test"}
            """;

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TestController()).build();

    @Test
    void strictOrder_passesWhenAllExpectedPropertiesArePresent() throws Exception {
        mockMvc.perform(get("/with-text"))
                .andExpect(status().isOk())
                .andExpect(content().json(EXPECTED_JSON, JsonComparators.STRICT_ORDER));
    }

    @Test
    void strictOrder_failsWhenExpectedPropertyIsMissingInActualJson() throws Exception {
        ResultActions result = mockMvc.perform(get("/without-text"))
                .andExpect(status().isOk());

        ResultMatcher resultMatcher = content().json(EXPECTED_JSON, JsonComparators.STRICT_ORDER);
        assertThatThrownBy(() -> result.andExpect(resultMatcher))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Expected: text")
                .hasMessageContaining("but none found");
    }

    @RestController
    static class TestController {
        record WithText(int id, String text) {
        }

        record WithoutText(int id) {
        }

        @GetMapping("/with-text")
        WithText withText() {
            return new WithText(1, "test");
        }

        @GetMapping("/without-text")
        WithoutText withoutText() {
            return new WithoutText(1);
        }
    }

}
