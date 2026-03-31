package org.example.tests;

import org.example.core.BaseUiTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ExampleDotComTest extends BaseUiTest {

    @Test
    void browserSessionStarts() {
        driver.get("about:blank");
        Assertions.assertEquals("about:blank", driver.getCurrentUrl());
    }
}

