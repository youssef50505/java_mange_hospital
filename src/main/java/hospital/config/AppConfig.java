package hospital.config;

import java.util.Map;

/**
 * Runtime configuration read from the environment, so nothing is hard coded.
 *
 * <p>Every value has a default that keeps a fresh clone runnable; the environment
 * only has to set what it wants to change. See {@code .env.example}.</p>
 */
public final class AppConfig {

    public static final String ENV_DEMO_DATA = "MEDCORE_DEMO_DATA";
    public static final String ENV_DEFAULT_PASSWORD = "MEDCORE_DEFAULT_PASSWORD";
    public static final String ENV_WINDOW_WIDTH = "MEDCORE_WINDOW_WIDTH";
    public static final String ENV_WINDOW_HEIGHT = "MEDCORE_WINDOW_HEIGHT";

    public static final boolean DEFAULT_DEMO_DATA = true;
    public static final String DEFAULT_PASSWORD_VALUE = "pass";
    public static final int DEFAULT_WINDOW_WIDTH = 1020;
    public static final int DEFAULT_WINDOW_HEIGHT = 660;
    public static final int MIN_WINDOW_WIDTH = 640;
    public static final int MAX_WINDOW_WIDTH = 3840;
    public static final int MIN_WINDOW_HEIGHT = 480;
    public static final int MAX_WINDOW_HEIGHT = 2160;
    public static final int MIN_PASSWORD_LENGTH = 4;

    private final boolean demoData;
    private final String defaultPassword;
    private final int windowWidth;
    private final int windowHeight;

    private AppConfig(boolean demoData, String defaultPassword, int windowWidth, int windowHeight) {
        this.demoData = demoData;
        this.defaultPassword = defaultPassword;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
    }

    /** Reads the process environment. */
    public static AppConfig fromEnvironment() {
        return from(System.getenv());
    }

    /**
     * Reads a set of values, usually a map of environment variables.
     *
     * @throws IllegalArgumentException when a value is present but not usable
     */
    public static AppConfig from(Map<String, String> environment) {
        Map<String, String> env = environment == null ? Map.of() : environment;
        boolean demoData = readBoolean(env, ENV_DEMO_DATA, DEFAULT_DEMO_DATA);
        String password = readText(env, ENV_DEFAULT_PASSWORD, DEFAULT_PASSWORD_VALUE);
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(ENV_DEFAULT_PASSWORD
                    + " must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        int width = readInt(env, ENV_WINDOW_WIDTH, DEFAULT_WINDOW_WIDTH, MIN_WINDOW_WIDTH, MAX_WINDOW_WIDTH);
        int height = readInt(env, ENV_WINDOW_HEIGHT, DEFAULT_WINDOW_HEIGHT, MIN_WINDOW_HEIGHT, MAX_WINDOW_HEIGHT);
        return new AppConfig(demoData, password, width, height);
    }

    public boolean demoData() {
        return demoData;
    }

    public String defaultPassword() {
        return defaultPassword;
    }

    public int windowWidth() {
        return windowWidth;
    }

    public int windowHeight() {
        return windowHeight;
    }

    private static String readText(Map<String, String> env, String key, String fallback) {
        String raw = env.get(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        return raw.trim();
    }

    private static boolean readBoolean(Map<String, String> env, String key, boolean fallback) {
        String raw = readText(env, key, null);
        if (raw == null) {
            return fallback;
        }
        return switch (raw.toLowerCase()) {
            case "true", "1", "yes", "on" -> true;
            case "false", "0", "no", "off" -> false;
            default -> throw new IllegalArgumentException(
                    key + " must be true or false, but was " + raw);
        };
    }

    private static int readInt(Map<String, String> env, String key, int fallback, int min, int max) {
        String raw = readText(env, key, null);
        if (raw == null) {
            return fallback;
        }
        int value;
        try {
            value = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(key + " must be a whole number, but was " + raw);
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(key + " must be between " + min + " and " + max);
        }
        return value;
    }
}
