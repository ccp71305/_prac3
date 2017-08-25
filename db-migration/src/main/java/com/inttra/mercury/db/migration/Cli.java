package com.inttra.mercury.db.migration;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.db.migration.ServiceName.ALL_SERVICES;
import static com.inttra.mercury.db.migration.ServiceName.ALL_SERVICES_ALIAS;
import static com.inttra.mercury.db.migration.ServiceName.NETWORK_SERVICES;
import static com.inttra.mercury.db.migration.ServiceName.NETWORK_SERVICES_ALIAS;

public class Cli {

    private static final String ENV_OPT = "env";
    private static final String PROJECTS_OPT = "projects";

    private Options options = new Options()
            .addOption(Option.builder().longOpt(ENV_OPT).hasArg().desc("Environment").required().build())
            .addOption(Option.builder().longOpt(PROJECTS_OPT).hasArg().desc("Projects to migrate: (all|network|service1,service2...)").required().build());

    public MigrationOptions parseCliArguments(String[] args) throws ParseException {
        CommandLineParser parser = new DefaultParser();

        CommandLine commandLine = parser.parse(options, args);

        String projectsArg = commandLine.getOptionValue(PROJECTS_OPT);
        String env = commandLine.getOptionValue(ENV_OPT);

        List<String> projects = new ArrayList<>();

        if (ALL_SERVICES_ALIAS.equalsIgnoreCase(projectsArg)) {
            projects.addAll(ALL_SERVICES);
        } else if (NETWORK_SERVICES_ALIAS.equalsIgnoreCase(projectsArg)) {
            projects.addAll(NETWORK_SERVICES);
        } else {
            projects = Stream.of(projectsArg.split(",")).map(String::trim).collect(Collectors.toList());
            String unknownServices = projects.stream().filter(it -> !ALL_SERVICES.contains(it)).collect(Collectors.joining(","));
            if (!unknownServices.isEmpty()) {
                throw new ParseException("Unknown project name(s): " + unknownServices);
            }
        }

        return new MigrationOptions(env, projects);
    }

    public void printHelp() {
        HelpFormatter formatter = new HelpFormatter();
        formatter.setOptionComparator(null);
        String aliasAll = "Alias '" + ALL_SERVICES_ALIAS + "': " + ALL_SERVICES.stream().collect(Collectors.joining(","));
        String aliasNetwork = "Alias '" + NETWORK_SERVICES_ALIAS + "': " + NETWORK_SERVICES.stream().collect(Collectors.joining(","));
        formatter.printHelp(500, DbMigration.class.getSimpleName(), "Database migration tool options:", options, "\n" + aliasAll + "\n" + aliasNetwork, true);
        System.exit(1);
    }
}
