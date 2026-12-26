package com.lrcortizo.springframework.boot.mock;

import com.lrcortizo.springframework.boot.annotations.ServiceTest;
import com.lrcortizo.springframework.boot.configuration.properties.ExtendedTestProperties;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ServiceTest
class MockServiceTest {

    private static final User ANA = new User("Ana", LocalDate.of(1995, 3, 14), List.of("USER"));
    private static final User ADMIN = new User("Admin", LocalDate.of(1990, 1, 1), List.of("USER", "ADMIN"));

    @Nested
    class Load {

        private final MockService mockService = new MockService();

        @Test
        void should_load_class_from_json() {
            assertThat(this.mockService.mockClassFromJson(User.class)).isEqualTo(ANA);
        }

        @Test
        void should_load_class_from_json_with_label() {
            assertThat(this.mockService.mockClassFromJson(User.class, "admin")).isEqualTo(ADMIN);
        }

        @Test
        void should_load_class_from_yaml() {
            assertThat(this.mockService.mockClassFromYaml(User.class)).isEqualTo(ANA);
        }

        @Test
        void should_load_class_from_yaml_with_label() {
            assertThat(this.mockService.mockClassFromYaml(User.class, "admin")).isEqualTo(ADMIN);
        }

        @Test
        void should_load_collection_from_json() {
            assertThat(this.mockService.mockCollectionFromJson(User.class)).containsExactly(ANA, ADMIN);
        }

        @Test
        void should_load_collection_from_yaml() {
            assertThat(this.mockService.mockCollectionFromYaml(User.class)).containsExactly(ANA, ADMIN);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "  "})
        void given_empty_label_should_load_file_without_label(final String label) {
            assertThat(this.mockService.mockClassFromJson(User.class, label)).isEqualTo(ANA);
        }

        @Test
        void given_missing_file_should_fail_with_its_path() {
            assertThatThrownBy(() -> this.mockService.mockClassFromJson(User.class, "missing"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining(Path.of("mocks", "User_missing.json").toString());
        }

        @Test
        void given_missing_collection_file_should_fail_with_its_path() {
            assertThatThrownBy(() -> this.mockService.mockCollectionFromYaml(User.class, "missing"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining(Path.of("mocks", "Users_missing.yaml").toString());
        }

        @Test
        void given_unknown_property_should_fail() {
            assertThatThrownBy(() -> this.mockService.mockClassFromJson(User.class, "typo"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("nmae")
                    .hasCauseInstanceOf(Exception.class);
        }

        @Test
        void given_object_file_when_load_collection_should_fail() {
            assertThatThrownBy(() -> this.mockService.mockCollectionFromJson(User.class, "invalid"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("Error reading User");
        }
    }

    @Nested
    class Save {

        @TempDir
        private Path tempDir;

        @Test
        void should_save_class_and_load_it_again() {
            // Given
            final MockService mockService = this.createService(this.tempDir.resolve("new/folder"));

            // When
            mockService.saveJsonFileObject(ANA, User.class);
            mockService.saveYamlFileObject(ADMIN, User.class, "admin");

            // Then
            assertThat(this.tempDir.resolve("new/folder/User.json")).exists();
            assertThat(this.tempDir.resolve("new/folder/User-admin.yaml")).content().startsWith("name:");
            assertThat(mockService.mockClassFromJson(User.class)).isEqualTo(ANA);
            assertThat(mockService.mockClassFromYaml(User.class, "admin")).isEqualTo(ADMIN);
        }

        @Test
        void should_save_collection_and_load_it_again() {
            // Given
            final MockService mockService = this.createService(this.tempDir);

            // When
            mockService.saveJsonFileObject(List.of(ANA, ADMIN), User.class, "all");
            mockService.saveYamlFileObject(List.of(ANA), User.class);

            // Then
            assertThat(this.tempDir.resolve("UserList-all.json")).exists();
            assertThat(mockService.mockCollectionFromJson(User.class, "all")).containsExactly(ANA, ADMIN);
            assertThat(mockService.mockCollectionFromYaml(User.class)).containsExactly(ANA);
        }

        @Test
        void given_invalid_folder_when_save_should_fail() throws IOException {
            // Given
            final Path file = Files.createFile(this.tempDir.resolve("file"));
            final MockService mockService = this.createService(file);

            // Then
            assertThatThrownBy(() -> mockService.saveJsonFileObject(ANA, User.class))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("Error saving mock file");
        }

        private MockService createService(final Path path) {
            return new MockService(new ExtendedTestProperties(path.toString(), "-", "List"));
        }
    }
}
