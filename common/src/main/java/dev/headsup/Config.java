package dev.headsup;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/headsup_alerts.properties。ゲーム内の設定画面から書き換える。 */
final class Config {
    static final int MIN_PERCENT = 1;
    static final int MAX_PERCENT = 50;
    private static final int DEFAULT_PERCENT = 10;

    boolean durabilityWarning = true;
    int thresholdPercent = DEFAULT_PERCENT;
    boolean sound = true;
    boolean deathLocation = true;

    static Config load() {
        Config config = new Config();
        Path file = file();
        if (!Files.exists(file)) {
            config.save();
            return config;
        }
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            LoggerFactory.getLogger("HeadsUp Alerts").warn("Could not read {}, using defaults", file, e);
        }
        config.durabilityWarning = bool(p, "durabilityWarning");
        config.thresholdPercent = percent(p.getProperty("thresholdPercent"));
        config.sound = bool(p, "sound");
        config.deathLocation = bool(p, "deathLocation");
        return config;
    }

    void save() {
        Properties p = new Properties();
        p.setProperty("durabilityWarning", Boolean.toString(durabilityWarning));
        p.setProperty("thresholdPercent", Integer.toString(thresholdPercent));
        p.setProperty("sound", Boolean.toString(sound));
        p.setProperty("deathLocation", Boolean.toString(deathLocation));
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                p.store(out, "HeadsUp Alerts (in-game: /headsup)");
            }
        } catch (IOException e) {
            LoggerFactory.getLogger("HeadsUp Alerts").warn("Could not save {}", file, e);
        }
    }

    void reset() {
        durabilityWarning = true;
        thresholdPercent = DEFAULT_PERCENT;
        sound = true;
        deathLocation = true;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("headsup_alerts.properties");
    }

    private static boolean bool(Properties p, String key) {
        return !"false".equalsIgnoreCase(p.getProperty(key, "true").trim());
    }

    private static int percent(String value) {
        if (value == null) return DEFAULT_PERCENT;
        try {
            return Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, Integer.parseInt(value.trim())));
        } catch (NumberFormatException e) {
            return DEFAULT_PERCENT;
        }
    }
}
