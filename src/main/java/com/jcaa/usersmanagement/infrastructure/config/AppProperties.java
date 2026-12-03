
package com.jcaa.usersmanagement.infrastructure.config;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  private static final String ENV_FILE = ".env";

  private final Properties properties;

  public AppProperties() {
    this(loadClasspathProperties());
  }

  private static InputStream loadClasspathProperties() {
    final InputStream stream =
        AppProperties.class.getClassLoader()
            .getResourceAsStream(PROPERTIES_FILE);

    return stream != null
        ? stream
        : new ByteArrayInputStream(new byte[0]);
  }

  public AppProperties(final boolean loadEnvironmentFile) {
    this();

    if (loadEnvironmentFile) {
      loadEnvFile();
    }
  }

  AppProperties(final InputStream stream) {
    this.properties = doLoad(stream);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(
        stream, "File not found in classpath: " + PROPERTIES_FILE);

    final Properties props = new Properties();

    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }

    return props;
  }

  private void loadEnvFile() {
    final Path envPath = Path.of(ENV_FILE);

    if (!Files.exists(envPath)) {
      return;
    }

    try (BufferedReader reader =
        Files.newBufferedReader(envPath, StandardCharsets.UTF_8)) {

      String line;

      while ((line = reader.readLine()) != null) {
        line = line.trim();

        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }

        final int separator = line.indexOf('=');

        if (separator <= 0) {
          continue;
        }

        final String key = line.substring(0, separator).trim();
        String value = line.substring(separator + 1).trim();

        if (value.length() >= 2
            && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
          value = value.substring(1, value.length() - 1);
        }

        final String propertyKey =
            key.toLowerCase().replace('_', '.');

        properties.setProperty(propertyKey, value);
      }

    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
  }

  public String get(final String key) {
    final String environmentKey =
        key.toUpperCase().replace('.', '_');

    final String environmentValue = System.getenv(environmentKey);

    final String value =
        environmentValue != null && !environmentValue.isBlank()
            ? environmentValue
            : properties.getProperty(key);

    Objects.requireNonNull(
        value,
        "Property not found in " + PROPERTIES_FILE + ": " + key);

    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}
