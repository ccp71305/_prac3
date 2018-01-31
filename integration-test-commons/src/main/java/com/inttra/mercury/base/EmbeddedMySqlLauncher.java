package com.inttra.mercury.base;

import com.wix.mysql.EmbeddedMysql;
import com.wix.mysql.config.MysqldConfig;
import io.dropwizard.db.DataSourceFactory;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import static com.wix.mysql.EmbeddedMysql.anEmbeddedMysql;
import static com.wix.mysql.config.MysqldConfig.aMysqldConfig;
import static com.wix.mysql.distribution.Version.v5_7_latest;

public class EmbeddedMySqlLauncher implements Closeable {
    private EmbeddedMysql mysqld;

    private final String jdbcUrl;
    private final int port;
    private final String login = "admin";
    private final String password = "password";

    public EmbeddedMySqlLauncher() {
        port = getFreePort();
        jdbcUrl = "jdbc:mysql://localhost:" + port + "/Network";
    }

    public void start() {
            MysqldConfig config = aMysqldConfig(v5_7_latest)
                    .withPort(port)
                    .withUser(login, password)
                    .withTimeout(1, TimeUnit.MINUTES)
                    .build();

            mysqld = anEmbeddedMysql(config)
                    .addSchema("Network")
                    .start();
    }

    public DataSourceFactory getDataSourceFactory() {
        DataSourceFactory factory = new DataSourceFactory();
        factory.setDriverClass("com.mysql.jdbc.Driver");
        factory.setUrl(jdbcUrl);
        factory.setUser(login);
        factory.setPassword(password);
        return factory;
    }

    public void close() {
        if (mysqld != null) {
            mysqld.stop();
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
