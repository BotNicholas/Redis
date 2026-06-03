package org.botnicholas.projects.config;

import lombok.SneakyThrows;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Properties;

public class EnvProps {
    private final Properties properties = new Properties();

    public EnvProps() {
        this(".env");
    }

    public EnvProps(final String pathToEnv) {
        loadPropertiesFromEnv(pathToEnv);
    }

    private void loadPropertiesFromEnv(final String path) {
        try {
            try (FileInputStream fis = new FileInputStream(path)) {
                properties.load(fis);
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Couldn't read .env file");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Object get(final String prop) {
        return properties.get(prop);
    }
}
