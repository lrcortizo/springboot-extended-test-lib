package com.lrcortizo.springframework.boot.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuration of the mock files.
 *
 * @param mocksPath        Folder of the mock files, relative to the module.
 * @param wordsJoiner      Separator between the class name and the label in the file name.
 * @param collectionsLabel Suffix added to the class name in the files with a collection.
 */
@ConfigurationProperties(prefix = "spring.custom.extended-test")
public record ExtendedTestProperties(
        @DefaultValue(DEFAULT_MOCKS_PATH) String mocksPath,
        @DefaultValue(DEFAULT_WORDS_JOINER) String wordsJoiner,
        @DefaultValue(DEFAULT_COLLECTIONS_LABEL) String collectionsLabel) {

    private static final String DEFAULT_MOCKS_PATH = "src/test/resources/mocks";
    private static final String DEFAULT_WORDS_JOINER = "_";
    private static final String DEFAULT_COLLECTIONS_LABEL = "s";

    public static ExtendedTestProperties defaults() {
        return new ExtendedTestProperties(DEFAULT_MOCKS_PATH, DEFAULT_WORDS_JOINER, DEFAULT_COLLECTIONS_LABEL);
    }
}
