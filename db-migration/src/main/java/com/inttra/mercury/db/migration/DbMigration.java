package com.inttra.mercury.db.migration;

import lombok.extern.java.Log;
import org.flywaydb.core.api.FlywayException;

@Log
public class DbMigration {

    private static ConnectionSettingsReader DB_SETTINGS_READER = new ConnectionSettingsReader();

    /**
     * @param args --db.url jdbc:mysql://localhost:3306/network --db.user username --db.password password --projects all
     */
    public static void main(String[] args) {
        Cli cli = new Cli();
        MigrationOptions options = null;
        ConnectionSettings connectionSettings = null;

        try {
            options = cli.parseCliArguments(args);
            connectionSettings = DB_SETTINGS_READER.getForEnv(options.getEnv());
        } catch (Exception e) {
            log.severe(e.getMessage());
            cli.printHelp();
            System.exit(1);
        }

        DbMigrationRunner migrationRunner = new DbMigrationRunner();

        try {
            migrationRunner.migrate(connectionSettings, options);
        } catch (FlywayException e) {
            log.severe(e.getMessage());
            System.exit(1);
        }

        System.exit(0);
    }

}