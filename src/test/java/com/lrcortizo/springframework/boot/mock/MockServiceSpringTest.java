package com.lrcortizo.springframework.boot.mock;

import com.lrcortizo.springframework.boot.configuration.ExtendedTestAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig
@ImportAutoConfiguration(ExtendedTestAutoConfiguration.class)
class MockServiceSpringTest {

    @Autowired
    private MockService mockService;

    @Test
    void should_inject_mockService() {
        assertThat(this.mockService.mockClassFromJson(User.class).name()).isEqualTo("Ana");
    }
}
