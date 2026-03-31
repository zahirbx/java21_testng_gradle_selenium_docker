package org.example.tests;

import org.example.core.BaseUiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ExampleDotComTest extends BaseUiTest {

    @Test
    public void browserSessionStarts() {
        driver.get("about:blank");
        Assert.assertEquals(driver.getCurrentUrl(), "about:blank");
    }
}

