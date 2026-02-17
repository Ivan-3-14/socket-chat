package config;

import lombok.Getter;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Getter
public class ServerConfig {
    private final int port;

    public ServerConfig() {
        Properties properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("server.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load server.properties", e);
        }
        String portString = properties.getProperty("server.port", "12345");
        try {
            this.port = Integer.parseInt(portString);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid port number: " + portString, e);
        }
    }
}