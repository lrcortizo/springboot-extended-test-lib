package com.lrcortizo.springframework.boot.mock;

import com.lrcortizo.springframework.boot.configuration.properties.ExtendedTestProperties;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.fail;

/**
 * Creates test objects from JSON and YAML files, and saves objects to those files.
 * <p>
 * The file name is built from the class name, the collection suffix and an optional label: {@code User.json},
 * {@code User_admin.json}, {@code Users.json}, {@code Users_admin.json}. The test fails if a file can't be read or
 * written.
 */
@Slf4j
public class MockService {

    private static final String NO_LABEL = "";

    private final ExtendedTestProperties properties;

    /**
     * Uses the default configuration, for tests without a Spring context.
     */
    public MockService() {
        this(ExtendedTestProperties.defaults());
    }

    public MockService(final ExtendedTestProperties properties) {
        this.properties = Objects.requireNonNull(properties);
    }

    public <T> T mockClassFromJson(final Class<T> type) {
        return this.mockClassFromJson(type, NO_LABEL);
    }

    public <T> T mockClassFromJson(final Class<T> type, final String label) {
        return this.load(MockFormat.JSON, type, label);
    }

    public <T> T mockClassFromYaml(final Class<T> type) {
        return this.mockClassFromYaml(type, NO_LABEL);
    }

    public <T> T mockClassFromYaml(final Class<T> type, final String label) {
        return this.load(MockFormat.YAML, type, label);
    }

    public <T> List<T> mockCollectionFromJson(final Class<T> type) {
        return this.mockCollectionFromJson(type, NO_LABEL);
    }

    public <T> List<T> mockCollectionFromJson(final Class<T> type, final String label) {
        return this.loadCollection(MockFormat.JSON, type, label);
    }

    public <T> List<T> mockCollectionFromYaml(final Class<T> type) {
        return this.mockCollectionFromYaml(type, NO_LABEL);
    }

    public <T> List<T> mockCollectionFromYaml(final Class<T> type, final String label) {
        return this.loadCollection(MockFormat.YAML, type, label);
    }

    /**
     * Saves an object, or a collection of them, so it can be loaded later.
     *
     * @param object object or collection to save
     * @param type   class of the object, or of the elements of the collection
     */
    public void saveJsonFileObject(final Object object, final Class<?> type) {
        this.saveJsonFileObject(object, type, NO_LABEL);
    }

    public void saveJsonFileObject(final Object object, final Class<?> type, final String label) {
        this.save(MockFormat.JSON, object, type, label);
    }

    /**
     * Saves an object, or a collection of them, so it can be loaded later.
     *
     * @param object object or collection to save
     * @param type   class of the object, or of the elements of the collection
     */
    public void saveYamlFileObject(final Object object, final Class<?> type) {
        this.saveYamlFileObject(object, type, NO_LABEL);
    }

    public void saveYamlFileObject(final Object object, final Class<?> type, final String label) {
        this.save(MockFormat.YAML, object, type, label);
    }

    private <T> T load(final MockFormat format, final Class<T> type, final String label) {
        final Path file = this.findFile(format, type, label, false);
        try {
            return format.getObjectMapper().readValue(file, type);
        } catch (final JacksonException exception) {
            return failOnRead(file, type, exception);
        }
    }

    private <T> List<T> loadCollection(final MockFormat format, final Class<T> type, final String label) {
        final Path file = this.findFile(format, type, label, true);
        final ObjectMapper objectMapper = format.getObjectMapper();
        try {
            return objectMapper.readValue(file,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, type));
        } catch (final JacksonException exception) {
            return failOnRead(file, type, exception);
        }
    }

    private void save(final MockFormat format, final Object object, final Class<?> type, final String label) {
        Objects.requireNonNull(object);
        final Path file = this.resolveFile(format, type, label, object instanceof Collection<?>);
        try {
            Files.createDirectories(file.getParent());
            format.getObjectMapper().writeValue(file, object);
            log.debug("Saved mock file {}", file);
        } catch (final IOException | JacksonException exception) {
            fail("Error saving mock file %s: %s".formatted(file, exception.getMessage()), exception);
        }
    }

    private Path findFile(final MockFormat format, final Class<?> type, final String label,
                          final boolean isCollection) {
        final Path file = this.resolveFile(format, type, label, isCollection);
        if (!Files.isRegularFile(file)) {
            fail("Mock file not found: %s".formatted(file));
        }
        log.debug("Loading mock file {}", file);
        return file;
    }

    private Path resolveFile(final MockFormat format, final Class<?> type, final String label,
                             final boolean isCollection) {
        final String fileName = type.getSimpleName()
                + (isCollection ? this.properties.collectionsLabel() : "")
                + (label == null || label.isBlank() ? "" : this.properties.wordsJoiner() + label.strip())
                + format.getExtension();
        return Path.of(this.properties.mocksPath(), fileName).toAbsolutePath();
    }

    private static <R> R failOnRead(final Path file, final Class<?> type, final Exception exception) {
        return fail("Error reading %s from mock file %s: %s"
                .formatted(type.getSimpleName(), file, exception.getMessage()), exception);
    }
}
