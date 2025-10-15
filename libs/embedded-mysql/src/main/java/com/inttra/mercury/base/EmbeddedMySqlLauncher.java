package com.inttra.mercury.base;

import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import lombok.extern.slf4j.Slf4j;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;

@Slf4j
public class EmbeddedMySqlLauncher implements Closeable {
    private DB database;

    private final String jdbcUrl;
    private final int port;
    private final String login;
    private final String password;

    /**
     * Creates launcher with default credentials (admin/password)
     */
    public EmbeddedMySqlLauncher() {
        this("admin", "password");
    }

    /**
     * Creates launcher with custom credentials
     * Note: MariaDB4j runs with --skip-grant-tables, so credentials are not
     * enforced
     * They are used for JDBC URL construction only
     */
    public EmbeddedMySqlLauncher(String login, String password) {
        this.login = login;
        this.password = password;
        this.port = getFreePort();
        this.jdbcUrl = "jdbc:mysql://localhost:" + port + "/Network";
    }

    public void start() {
        try {
            DBConfigurationBuilder configBuilder = DBConfigurationBuilder.newBuilder();
            configBuilder.setPort(port);

            // Use default MariaDB version bundled with mariaDB4j 3.3.0 (v10.6)
            // MariaDB 10.6 provides full MySQL 8.0 compatibility
            // No need to explicitly set version - mariaDB4j 3.3.0 includes 10.6 binaries by
            // default
            // If you need a specific version, add mariaDB4j-db-* dependency and set version
            // here

            // Detect OS for platform-specific configurations
            String osName = System.getProperty("os.name").toLowerCase();
            boolean isWindows = osName.contains("win");
            boolean isLinux = osName.contains("nix") || osName.contains("nux") || osName.contains("aix");

            log.info("Detected OS: {} (Windows: {}, Linux: {})", osName, isWindows, isLinux);

            // Allow MariaDB to run as root user (required for Linux environments only)
            // On Linux, MariaDB refuses to start as root by default for security reasons
            // On Windows, this flag is ignored but doesn't cause issues
            // In test environments, this is acceptable
            if (isLinux) {
                configBuilder.addArg("--user=root");
                log.debug("Added --user=root flag for Linux environment");
            }

            // Additional stability configurations for embedded database
            // Disable native AIO - helps with compatibility in containers/VMs
            configBuilder.addArg("--innodb-use-native-aio=0");

            // InnoDB flush method - use platform-specific defaults
            // On Windows, use async_unbuffered (default) or unbuffered
            // On Linux/Unix, use fsync for better compatibility
            if (!isWindows) {
                configBuilder.addArg("--innodb-flush-method=fsync");
                log.debug("Using fsync flush method for Unix-like system");
            }

            // Reduce memory footprint for test environments
            configBuilder.addArg("--innodb-buffer-pool-size=64M");

            // Optional: Additional MySQL 8.0-like configurations
            // configBuilder.addArg("--default-authentication-plugin=mysql_native_password");
            // configBuilder.addArg("--character-set-server=utf8mb4");
            // configBuilder.addArg("--collation-server=utf8mb4_unicode_ci");
            // configBuilder.addArg("--max_connections=100");

            // Note: MariaDB4j runs with --skip-grant-tables by default
            // This means NO authentication is enforced (faster for tests)
            // If you need real authentication, you can create users after start:
            // database.source("CREATE USER IF NOT EXISTS '" + login + "'@'localhost'
            // IDENTIFIED BY '" + password + "';");
            // database.source("GRANT ALL PRIVILEGES ON *.* TO '" + login +
            // "'@'localhost';");

            log.info("Starting embedded MariaDB on port {} with 60s timeout", port);
            database = DB.newEmbeddedDB(configBuilder.build());
            database.start();
            log.info("Embedded MariaDB started successfully on port {}", port);

            // Create the databases
            database.createDB("Network");
            database.createDB("ContainerEvent");
        } catch (Exception e) {
            throw new RuntimeException("Failed to start embedded MariaDB", e);
        }
    }

    public MyPooledDataSourceFactory getDataSourceFactory() {
        return MyPooledDataSourceFactory.builder()
                .url(jdbcUrl)
                .userName(login)
                .password(password)
                .build();
    }

    public void close() {
        if (database != null) {
            try {
                database.stop();
            } catch (Exception e) {
                // Ignore - MariaDB may have already shut down
                log.warn("Failed to stop embedded MariaDB", e);
            }
        }
    }

    public int getPort() {
        return port;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    private int getFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new RuntimeException("Unable to allocate free port!");
        }
    }
}
