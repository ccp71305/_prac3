package com.inttra.mercury.db.migration;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import lombok.extern.java.Log;
import org.apache.commons.cli.ParseException;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationVersion;

import java.io.File;
import java.net.URL;
import java.util.Map;

@Log
public class DbMigration {

    private static final String METADATA_PREFIX = "migration_";
    private static final String SQL_SCRIPTS_ROOT_LOCATION = "db/migration/";
    private static final String FOLDER_COMMON = "common";
    private static final String FOLDER_FALLBACK = "fallback";

    private static ParamStore PARAM_STORE = new ParamStore();
    private static ConnectionSettingsReader DB_SETTINGS_READER = new ConnectionSettingsReader();

    /**
     * @param args --db.url jdbc:mysql://localhost:3306/network --db.user username --db.password password --projects all
     */
    public static void main(String[] args) {
        Cli cli = new Cli();
        MigrationOptions options = null;
        ConnectionSettings connectionSettings = null;

        Flyway flyway = new Flyway();

        try {
            options = cli.parseCliArguments(args);
            connectionSettings = DB_SETTINGS_READER.getForEnv(options.getEnv());
        } catch (Exception e) {
            log.severe(e.getMessage());
            cli.printHelp();
            System.exit(1);
        }

        flyway.setBaselineVersion(MigrationVersion.fromVersion("0"));
        flyway.setBaselineOnMigrate(true);

        MysqlDataSource mysqlDatasource = createMysqlDatasource(connectionSettings);
        flyway.setDataSource(mysqlDatasource);

        final String env = options.getEnv();
        try {
            options.getProjectNames().forEach(project -> {
                String projectRoot = SQL_SCRIPTS_ROOT_LOCATION + project;
                String projectCommonScripts = projectRoot + File.separator + FOLDER_COMMON;
                String projectEnvScripts = getEnvSpecificScriptsLocation(SQL_SCRIPTS_ROOT_LOCATION + project, env);
                flyway.setLocations(projectCommonScripts, projectEnvScripts);
                flyway.setTable(METADATA_PREFIX + project);
                flyway.migrate();
            });
        } catch (FlywayException e) {
            log.severe(e.getMessage());
            System.exit(1);
        }

        System.exit(0);
    }

    private static String getEnvSpecificScriptsLocation(String projectRoot, String env) {
        String envSpecificFolder = projectRoot + "/" + env;
        String fallbackFolder = projectRoot + "/" + FOLDER_FALLBACK;

        URL envFolderResource = DbMigration.class.getClassLoader().getResource(envSpecificFolder);

        if (envFolderResource == null) {
            return fallbackFolder;
        }

        return envSpecificFolder;
    }

    private static MysqlDataSource createMysqlDatasource(ConnectionSettings connectionSettings) {
        String user;
        String password;

        if (connectionSettings.isUseAwsParamStore()) {
            Map<String, String> parameters = PARAM_STORE.getParameters(connectionSettings.getUser(), connectionSettings.getPassword());
            user = parameters.get(connectionSettings.getUser());
            password = parameters.get(connectionSettings.getPassword());
        } else {
            user = connectionSettings.getUser();
            password = connectionSettings.getPassword();
        }

        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setUrl(connectionSettings.getUrl());
        dataSource.setUser(user);
        dataSource.setPassword(password);
        return dataSource;
    }
}