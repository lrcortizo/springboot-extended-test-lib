package com.lrcortizo.springframework.boot.mock;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.MapperBuilder;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;
import tools.jackson.dataformat.yaml.YAMLWriteFeature;

@Getter
@RequiredArgsConstructor
enum MockFormat {

    JSON(".json", build(JsonMapper.builder())),
    YAML(".yaml", build(YAMLMapper.builder().disable(YAMLWriteFeature.WRITE_DOC_START_MARKER)));

    private final String extension;

    private final ObjectMapper objectMapper;

    /**
     * Unknown properties fail, so a typo in a mock file is detected instead of leaving a field empty.
     */
    private static ObjectMapper build(final MapperBuilder<?, ?> builder) {
        return builder
                .findAndAddModules()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }
}
