package org.example.core;

import java.util.Arrays;

public enum Browser {
    CHROME,
    FIREFOX,
    EDGE;

    public static Browser fromString(String value) {
        if (value == null || value.isBlank()) {
            return CHROME;
        }
        String normalized = value.trim();
        return Arrays.stream(values())
                .filter(browser -> browser.name().equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported browser: '" + value + "'. Supported values are: " + Arrays.toString(values())));
    }
}
