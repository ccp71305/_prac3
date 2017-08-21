package com.inttra.mercury.db.migration;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import lombok.extern.java.Log;
import org.apache.commons.cli.ParseException;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationVersion;

import java.io.File;
import java.util.Map;
import java.util.function.Supplier;

@Log
public class DbMigration {

    private static final String METADATA_PREFIX = "migration_";
    private static final String SQL_SCRIPTS_ROOT_LOCATION = "db/migration/";
    private static final String FOLDER_COMMON = "common";
    private static final String FOLDER_FALLBACK = "fallback";

    private static ParamStore PARAM_STORE = new ParamStore();

    /**
     * @param args --db.url jdbc:mysql://localhost:3306/network --db.user username --db.password password --projects all
     */
    public static void main(String[] args) {
        Cli cli = new Cli();
        MigrationOptions options = null;

        try {
            options = cli.parseCliArguments(args);
        } catch (ParseException e) {
            log.severe(e.getMessage());
            cli.printHelp();
            System.exit(1);
        }


        Flyway flyway = new Flyway();
        flyway.setBaselineVersion(MigrationVersion.fromVersion("0"));
        flyway.setBaselineOnMigrate(true);

        String dbUrl = options.getDbUrl();

        MysqlDataSource mysqlDatasource = createMysqlDatasource(dbUrl, options.getDbUser(), options.getDbPassword(), options.isUseAwsCredentials());
        flyway.setDataSource(mysqlDatasource);

        String envFolder = defaultString(options.getEnv(), FOLDER_FALLBACK);

        try {
            options.getProjectNames().forEach(project -> {
                String projectCommonScripts = SQL_SCRIPTS_ROOT_LOCATION + project + File.separator + FOLDER_COMMON;
                String projectEnvScripts = SQL_SCRIPTS_ROOT_LOCATION + project + File.separator + envFolder;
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

    private static MysqlDataSource createMysqlDatasource(String dbUrl, String dbUser, String dbPassword, boolean useAwsParamStore) {
        String user = dbUser;
        String password = dbPassword;

        if (useAwsParamStore) {
            Map<String, String> parameters = PARAM_STORE.getParameters(dbUser, dbPassword);
            user = parameters.get(dbUser);
            password = parameters.get(dbPassword);
        }

        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setUrl(dbUrl);
        dataSource.setUser(user);
        dataSource.setPassword(password);
        return dataSource;
    }

    private static String defaultString(String str1, String str2) {
        return str1 == null || str1.trim().isEmpty() ? str2 : str1;
    }
}