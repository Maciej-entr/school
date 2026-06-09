package org.example;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;

import java.io.File;
import java.io.InputStream;

public class AppConfig {
    private Configuration config;

    public AppConfig() {
        wczytajKonfiguracje();
    }

    private void wczytajKonfiguracje() {
        try {
            Configurations configs = new Configurations();
            File configFile = null;

            // First, try to load from filesystem (for Docker)
            String filesystemPath = "/app/resources/appsettings.properties";
            File fsConfig = new File(filesystemPath);
            if (fsConfig.exists() && fsConfig.isFile()) {
                configFile = fsConfig;
            } else {
                // Fall back to classpath
                InputStream inputStream = getClass().getClassLoader().getResourceAsStream("appsettings.properties");
                if (inputStream != null) {
                    File tempFile = File.createTempFile("appsettings", ".properties");
                    tempFile.deleteOnExit();
                    java.nio.file.Files.copy(inputStream, tempFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    inputStream.close();
                    configFile = tempFile;
                }
            }

            if (configFile != null) {
                config = configs.properties(configFile);
            } else {
                throw new ConfigurationException("Nie znaleziono pliku konfiguracyjnego");
            }
        } catch (ConfigurationException | java.io.IOException e) {
            System.err.println("Błąd wczytywania konfiguracji!");
            e.printStackTrace();
        }
    }

    public String getOrdersRequestDirectory() {
        if (config == null) {
            System.err.println("Błąd: Konfiguracja nie została załadowana!");
            System.exit(1);
            return null;
        }
        return config.getString("orders.request.directory");
    }
}