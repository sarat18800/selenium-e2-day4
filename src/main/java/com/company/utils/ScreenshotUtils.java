package com.company.utils;

import com.company.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** screenshots (used by TestListener on failure). */
public final class ScreenshotUtils {
    private ScreenshotUtils() {}

    /** Saves a PNG under screenshots/ and returns its absolute path. */
    public static String capture(String name) {
        File src = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.FILE);
        Path dest = Paths.get("screenshots", name + "_" + System.currentTimeMillis() + ".png").toAbsolutePath();
        try {
            Files.createDirectories(dest.getParent());
            Files.copy(src.toPath(), dest);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return dest.toString();
    }

    public static byte[] asBytes() {
        return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
    }
}
