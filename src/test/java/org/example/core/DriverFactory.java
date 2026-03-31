package org.example.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URI;
import java.net.URL;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver create() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        String remoteUrl = System.getenv("SELENIUM_REMOTE_URL");

        return switch (browser) {
            case "firefox" -> createFirefox(remoteUrl, headless);
            case "chrome" -> createChrome(remoteUrl, headless);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static WebDriver createChrome(String remoteUrl, boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }

        if (isRemote(remoteUrl)) {
            return createRemote(remoteUrl, options);
        }

        return new ChromeDriver(options);
    }

    private static WebDriver createFirefox(String remoteUrl, boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }

        if (isRemote(remoteUrl)) {
            return createRemote(remoteUrl, options);
        }

        return new FirefoxDriver(options);
    }

    private static boolean isRemote(String remoteUrl) {
        return remoteUrl != null && !remoteUrl.isBlank();
    }

    private static RemoteWebDriver createRemote(String remoteUrl, org.openqa.selenium.Capabilities options) {
        try {
            URL gridUrl = URI.create(remoteUrl).toURL();
            return new RemoteWebDriver(gridUrl, options);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid SELENIUM_REMOTE_URL: " + remoteUrl, exception);
        }
    }
}


