package com.benson.dbbatchsqlrunner.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ConfigStore {
    private static final String DIR_NAME = ".dbbatchsqlrunner";
    private static final String FILE_NAME = "config.properties";

    public Properties load() {
        Properties props = new Properties();
        Path path = getConfigPath();
        if (!Files.exists(path)) {
            return props;
        }
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
            return props;
        } catch (IOException ex) {
            return props;
        }
    }

    public void save(Properties props) {
        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
        } catch (IOException ex) {
            return;
        }
        try (OutputStream out = Files.newOutputStream(path)) {
            props.store(out, "DB Batch SQL Runner");
        } catch (IOException ex) {
            // ignore save failure
        }
    }

    public Path getConfigPath() {
        String home = System.getProperty("user.home");
        return Paths.get(home, DIR_NAME, FILE_NAME);
    }
}
