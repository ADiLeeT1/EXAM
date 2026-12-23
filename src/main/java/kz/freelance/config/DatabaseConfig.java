package kz.freelance.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Настройки подключения из файла src/main/resources/db.properties. */
public class DatabaseConfig {
    private static final String FILE = "/db.properties";

    private final Properties properties = new Properties();
    private final boolean fileFound;

    private DatabaseConfig(boolean fileFound) {
        this.fileFound = fileFound;
    }

    public static DatabaseConfig load() {
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(FILE)) {
            if (input == null) {
                return new DatabaseConfig(false);
            }
            DatabaseConfig config = new DatabaseConfig(true);
            config.properties.load(input);
            return config;
        } catch (IOException e) {
            return new DatabaseConfig(false);
        }
    }

    public boolean isLocalOnly() {
        return !fileFound || "local".equalsIgnoreCase(get("db.mode", "auto"));
    }

    public String getRemoteUrl() {
        return get("db.url", "");
    }

    public String getRemoteUser() {
        return get("db.user", "");
    }

    public String getRemotePassword() {
        return get("db.password", "");
    }

    public String getLocalFile() {
        return get("db.local.file", "freelance-local.db");
    }

    private String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }
}
