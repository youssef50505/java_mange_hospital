package hospital.config;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppConfigTest {

    @Test
    void fallsBackToDefaults() {
        AppConfig config = AppConfig.from(Map.of());
        assertTrue(config.demoData());
        assertEquals("pass", config.defaultPassword());
        assertEquals(1020, config.windowWidth());
        assertEquals(660, config.windowHeight());
    }

    @Test
    void readsEveryValueFromTheEnvironment() {
        Map<String, String> env = new HashMap<>();
        env.put(AppConfig.ENV_DEMO_DATA, "false");
        env.put(AppConfig.ENV_DEFAULT_PASSWORD, "welcome1");
        env.put(AppConfig.ENV_WINDOW_WIDTH, "1280");
        env.put(AppConfig.ENV_WINDOW_HEIGHT, "800");

        AppConfig config = AppConfig.from(env);

        assertFalse(config.demoData());
        assertEquals("welcome1", config.defaultPassword());
        assertEquals(1280, config.windowWidth());
        assertEquals(800, config.windowHeight());
    }

    @Test
    void acceptsTheUsualSpellingsOfABoolean() {
        assertTrue(AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "YES")).demoData());
        assertTrue(AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "1")).demoData());
        assertFalse(AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "off")).demoData());
        assertFalse(AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "0")).demoData());
    }

    @Test
    void rejectsABooleanItCannotRead() {
        assertThrows(IllegalArgumentException.class,
                () -> AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "maybe")));
    }

    @Test
    void rejectsAWidthThatIsNotANumberOrIsOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> AppConfig.from(Map.of(AppConfig.ENV_WINDOW_WIDTH, "wide")));
        assertThrows(IllegalArgumentException.class,
                () -> AppConfig.from(Map.of(AppConfig.ENV_WINDOW_WIDTH, "100")));
        assertThrows(IllegalArgumentException.class,
                () -> AppConfig.from(Map.of(AppConfig.ENV_WINDOW_WIDTH, "9999")));
    }

    @Test
    void rejectsAShortDefaultPassword() {
        assertThrows(IllegalArgumentException.class,
                () -> AppConfig.from(Map.of(AppConfig.ENV_DEFAULT_PASSWORD, "abc")));
    }

    @Test
    void ignoresBlankValues() {
        AppConfig config = AppConfig.from(Map.of(AppConfig.ENV_DEMO_DATA, "  ",
                AppConfig.ENV_DEFAULT_PASSWORD, " "));
        assertTrue(config.demoData());
        assertEquals("pass", config.defaultPassword());
    }
}
