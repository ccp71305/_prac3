package com.inttra.mercury.db.migration;

import lombok.extern.java.Log;
import org.flywaydb.core.api.FlywayException;

@Log
public class DbMigration {

    private static ConnectionSettingsReader DB_SETTINGS_READER = new ConnectionSettingsReader();

    public static void main(String[] args) {
        Cli cli = new Cli();
        MigrationOptions options = null;
        ConnectionSettings connectionSettings = null;

        try {
            options = cli.parseCliArguments(args);

            if (options.getLocal() != null && !options.getLocal().isEmpty()) {
                connectionSettings = DB_SETTINGS_READER.getForEnv(options.getLocal());
            } else {
                connectionSettings = DB_SETTINGS_READER.getForEnv(options.getEnv());
            }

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