package com.lrcortizo.springframework.boot.configuration;

import com.lrcortizo.springframework.boot.configuration.properties.ExtendedTestProperties;
import com.lrcortizo.springframework.boot.mock.MockService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(ExtendedTestProperties.class)
public class ExtendedTestAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MockService mockService(final ExtendedTestProperties properties) {
        return new MockService(properties);
    }
}
