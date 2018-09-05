package com.inttra.mercury.db.migration;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.db.migration.ServiceName.ALL_SERVICES;
import static com.inttra.mercury.db.migration.ServiceName.ALL_SERVICES_ALIAS;
import static com.inttra.mercury.db.migration.ServiceName.NAME_MAPPINGS;
import static com.inttra.mercury.db.migration.ServiceName.NETWORK_SERVICES;
import static com.inttra.mercury.db.migration.ServiceName.NETWORK_SERVICES_ALIAS;
import static java.util.Arrays.asList;

public class Cli {

    private static final String ENV_OPT = "env";
    private static final String PROJECTS_OPT = "projects";
    private static final String LOCAL = "local";


    private Options options = new Options()
            .addOption(Option.builder().longOpt(ENV_OPT).hasArg().desc("Environment").required().build())
            .addOption(Option.builder().longOpt(PROJECTS_OPT).hasArg().desc("Projects to migrate: (all|network|service1,service2...)").required().build())
            .addOption(Option.builder().longOpt(LOCAL).hasArg().desc("Allows to run env scripts in local/custom databases via local property file").build());

    public MigrationOptions parseCliArguments(String[] args) throws ParseException {
        CommandLineParser parser = new DefaultParser();

        CommandLine commandLine = parser.parse(options, args);

        String projectsArg = commandLine.getOptionValue(PROJECTS_OPT);
        String env = commandLine.getOptionValue(ENV_OPT);
        String local = commandLine.getOptionValue(LOCAL);

        Set<String> projectsToMigrate = getProjectNames(projectsArg);

        return new MigrationOptions(env, local, projectsToMigrate);
    }

    private Set<String> getProjectNames(String projectsArg) throws ParseException {
        List<String> inputProjectNames = parseProjectNames(asList(projectsArg.split(",")));

        Set<String> projectsToMigrate = new LinkedHashSet<>();
        Set<String> unknownProjects = new LinkedHashSet<>();

        for (String project: inputProjectNames) {
            if (ALL_SERVICES_ALIAS.equalsIgnoreCase(project)) {
                projectsToMigrate.addAll(ALL_SERVICES);
            } else if (NETWORK_SERVICES_ALIAS.equalsIgnoreCase(project)) {
                projectsToMigrate.addAll(NETWORK_SERVICES);
            } else {
                if (ALL_SERVICES.contains(project)) {
                    projectsToMigrate.add(project);
                } else {
                    unknownProjects.add(project);
                }
            }
        }

        if (!unknownProjects.isEmpty()) {
            throw new ParseException("Unknown project name(s): " + unknownProjects);
        }
        return projectsToMigrate;
    }

    private List<String> parseProjectNames(List<String> projectNames) {
        return projectNames.stream()
                .map(String::trim)
                .map(it -> NAME_MAPPINGS.getOrDefault(it, it))
                .collect(Collectors.toList());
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
