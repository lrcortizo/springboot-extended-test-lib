package com.lrcortizo.springframework.boot.annotations;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.platform.commons.support.AnnotationSupport;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@UtilityTest
class TestAnnotationsTest {

    @ParameterizedTest
    @MethodSource("annotatedClasses")
    void should_tag_annotated_class(final Class<?> annotatedClass, final String expectedTag) {
        assertThat(AnnotationSupport.findRepeatableAnnotations(annotatedClass, Tag.class))
                .extracting(Tag::value)
                .containsExactly(expectedTag);
    }

    private static Stream<Arguments> annotatedClasses() {
        return Stream.of(
                Arguments.of(Controller.class, "controller_test"),
                Arguments.of(Service.class, "service_test"),
                Arguments.of(Repository.class, "repository_test"),
                Arguments.of(Exceptions.class, "exception_test"),
                Arguments.of(Utility.class, "utility_test"));
    }

    @ControllerTest
    private static class Controller {
    }

    @ServiceTest
    private static class Service {
    }

    @RepositoryTest
    private static class Repository {
    }

    @ExceptionTest
    private static class Exceptions {
    }

    @UtilityTest
    private static class Utility {
    }
}
