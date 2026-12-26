package com.lrcortizo.springframework.boot.utils;

import com.lrcortizo.springframework.boot.annotations.UtilityTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@UtilityTest
class TestOutputTest {

    @Test
    void should_build_messages() {
        assertEquals("Expected user null value.", TestOutput.msgNull("user"));
        assertEquals("user unmatched.", TestOutput.msgUnMatch("user"));
        assertEquals("Invalid user Enumeration.", TestOutput.msgEnum("user"));
        assertEquals("users is not an empty Collection", TestOutput.msgEmptyCollection("users"));
        assertEquals("user is not an empty Object", TestOutput.msgEmpty("user"));
    }
}
