package io.github.logeshlodi.extentreports.logs;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A small static wrapper around Log4j 2, so page objects and listeners can write
 * {@code LogUtils.info("...")} without declaring a logger each time.
 *
 * <p>Trade-off: every message shows the same logger name, "LogUtils". In a bigger framework,
 * prefer one {@code LogManager.getLogger(MyClass.class)} per class so you can tell where a
 * line came from and tune levels per package. Settings live in src/test/resources/log4j2.properties.
 */
public final class LogUtils {

    private static final Logger LOGGER = LogManager.getLogger(LogUtils.class);

    private LogUtils() {
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warn(String message) {
        LOGGER.warn(message);
    }

    public static void error(String message) {
        LOGGER.error(message);
    }

    public static void error(String message, Throwable cause) {
        LOGGER.error(message, cause);
    }

    public static void fatal(String message) {
        LOGGER.fatal(message);
    }

    public static void debug(String message) {
        LOGGER.debug(message);
    }
}
