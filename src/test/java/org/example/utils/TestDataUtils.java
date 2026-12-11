package org.example.utils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates test data.
 * DemoBlaze stores accounts permanently in a database shared by everyone who
 * uses the demo, so a fixed username would only sign up successfully once.
 */
public final class TestDataUtils {

    public static final String DEFAULT_PASSWORD = "Test@12345";

    private TestDataUtils() {
        // utility class: no instances
    }

    /** For example "qa_1796884031977_4821": unique for every call. */
    public static String uniqueUsername() {
        return "qa_" + System.currentTimeMillis() + "_" + ThreadLocalRandom.current().nextInt(1000, 10000);
    }
}
