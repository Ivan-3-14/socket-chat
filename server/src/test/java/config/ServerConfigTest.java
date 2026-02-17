package config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ServerConfigTest {

    @TempDir
    File tempDir;

    @Test
    void testDefaultPort() {
        ServerConfig config = new ServerConfig();
        assertEquals(12345, config.getPort());
    }

    @Test
    void testCustomPort() throws IOException {
        File propertiesFile = new File(tempDir, "server.properties");
        Properties props = new Properties();
        props.setProperty("server.port", "9999");
        try (FileOutputStream out = new FileOutputStream(propertiesFile)) {
            props.store(out, null);
        }
    }
}