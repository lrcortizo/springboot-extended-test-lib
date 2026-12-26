package com.lrcortizo.springframework.boot.configuration;

import com.lrcortizo.springframework.boot.configuration.properties.ExtendedTestProperties;
import com.lrcortizo.springframework.boot.mock.MockService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ExtendedTestAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ExtendedTestAutoConfiguration.class));

    @Test
    void should_be_registered_as_autoConfiguration() {
        assertThat(ImportCandidates.load(AutoConfiguration.class, this.getClass().getClassLoader()))
                .contains(ExtendedTestAutoConfiguration.class.getName());
    }

    @Test
    void should_create_mockService_with_default_properties() {
        this.contextRunner.run(context -> {
            assertThat(context).hasSingleBean(MockService.class);
            assertThat(context.getBean(ExtendedTestProperties.class)).isEqualTo(ExtendedTestProperties.defaults());
        });
    }

    @Test
    void should_bind_custom_properties() {
        this.contextRunner
                .withPropertyValues(
                        "spring.custom.extended-test.mocks-path=custom/path",
                        "spring.custom.extended-test.words-joiner=-",
                        "spring.custom.extended-test.collections-label=List")
                .run(context -> assertThat(context.getBean(ExtendedTestProperties.class))
                        .isEqualTo(new ExtendedTestProperties("custom/path", "-", "List")));
    }

    @Test
    void given_custom_mockService_should_not_create_default_one() {
        final MockService customService = new MockService();

        this.contextRunner
                .withBean(MockService.class, () -> customService)
                .run(context -> assertThat(context.getBean(MockService.class)).isSameAs(customService));
    }
}
