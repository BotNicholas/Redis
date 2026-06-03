package org.botnicholas.projects.config;

import lombok.SneakyThrows;

import java.io.FileInputStream;
import java.util.Objects;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApplicationProps {
    private final Properties properties = new Properties();
    private final ClassLoader loader = Thread.currentThread().getContextClassLoader();
    private final EnvProps env = new EnvProps();

    private static final Pattern VALUE_INSERT_PATTERN = Pattern.compile("\\$\\{([^}:]+):?([^}]+)?}");

    public ApplicationProps() {
        loadPropertiesFromEnv(Objects.requireNonNull(loader.getResource("app.properties")).getPath());
    }

    @SneakyThrows
    private void loadPropertiesFromEnv(final String path) {
        try (FileInputStream fis = new FileInputStream(path)) {
            properties.load(fis);
        }
    }

    public Object get(final String prop) {
        String value = (String) properties.get(prop);
        if (value == null) {
            return null;
        }

        Matcher matched = VALUE_INSERT_PATTERN.matcher(value);

        if (!matched.find()) {
            return value;
        }

        String resolvedValue = (String) env.get(matched.group(1));
        if (resolvedValue == null) {
            resolvedValue = matched.group(2);
        }

        return resolvedValue;
    }

    public String getAsString(final String prop) {
        Object property = get(prop);
        if (property == null) {
            return "";
        }
        return property.toString();
    }
}
