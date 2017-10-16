package com.inttra.mercury.db.migration;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;

import java.io.File;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class DbMigrationRunner {

    private static final String METADATA_PREFIX = "migration_";
    private static final String SQL_SCRIPTS_ROOT_LOCATION = "db/migration/";
    private static final String FOLDER_COMMON = "common";
    private static final String FOLDER_FALLBACK = "fallback";

    private static ParamStore PARAM_STORE = null;

    private Flyway flyway = new Flyway();

    public void migrate(ConnectionSettings connectionSettings, MigrationOptions options) {
        flyway.setBaselineVersion(MigrationVersion.fromVersion("0"));
        flyway.setBaselineOnMigrate(true);

        MysqlDataSource mysqlDatasource = createMysqlDatasource(connectionSettings);
        flyway.setDataSource(mysqlDatasource);

        final String env = options.getEnv();
        options.getProjectNames().forEach(project -> {
            String projectRoot = SQL_SCRIPTS_ROOT_LOCATION + project;
            String projectCommonScripts = projectRoot + File.separator + FOLDER_COMMON;
            String projectEnvScripts = getEnvSpecificScriptsLocation(SQL_SCRIPTS_ROOT_LOCATION + project, env);

            flyway.setLocations(projectCommonScripts, projectEnvScripts);

            flyway.setTable(METADATA_PREFIX + project);
            flyway.repair();
            flyway.migrate();
        });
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
            PARAM_STORE = new ParamStore();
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
