package com.inttra.mercury.db.migration;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import lombok.extern.java.Log;
import org.apache.commons.cli.ParseException;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationVersion;

import java.util.Map;
import java.util.function.Supplier;

@Log
public class DbMigration {

    private static final String METADATA_PREFIX = "migration_";
    private static final String SQL_SCRIPTS_ROOT_LOCATION = "db/migration/";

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

        String dbUser;
        String dbPassword;

        if (options.isUseAwsCredentials()) {
            Map<String, String> parameters = PARAM_STORE.getParameters(options.getDbUser(), options.getDbPassword());
            dbUser = parameters.get(options.getDbUser());
            dbPassword = parameters.get(options.getDbPassword());
        } else {
            dbUser = options.getDbUser();
            dbPassword = options.getDbPassword();
        }

        MysqlDataSource mysqlDatasource = createMysqlDatasource(dbUrl, dbUser, dbPassword);
        flyway.setDataSource(mysqlDatasource);

        try {
            options.getProjectNames().forEach(project -> {
                flyway.setLocations(SQL_SCRIPTS_ROOT_LOCATION + project);
                flyway.setTable(METADATA_PREFIX + project);
                flyway.migrate();
            });
        } catch (FlywayException e) {
            log.severe(e.getMessage());
            System.exit(1);
        }

        System.exit(0);
    }

    private static MysqlDataSource createMysqlDatasource(String dbUrl, String dbUser, String dbPassword) {
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setUrl(dbUrl);
        dataSource.setUser(dbUser);
        dataSource.setPassword(dbPassword);
        return dataSource;
    }
}