package com.inttra.mercury.oceanschedules.collector.server;

import com.inttra.mercury.config.ParameterStoreConfigTransform;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.TrimConfigCommentsTransform;
import io.dropwizard.configuration.ConfigurationSourceProvider;
import io.dropwizard.core.Application;
import io.dropwizard.core.Configuration;
import io.dropwizard.core.cli.ServerCommand;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Extends default ServerCommand to perform config transformation before actual parse.
 */
public class CollectorServerCommand<T extends Configuration> extends ServerCommand<T> {
    public static final String ADDITIONALCONFIGS = "additionalconfigs";

    public CollectorServerCommand(Application<T> application) {
        super(application);
    }

    @Override
    public void run(Bootstrap<?> bootstrap, Namespace namespace) throws Exception {
        final List<String> additionalConfigs = requireNonNull(namespace.getList(ADDITIONALCONFIGS), "Additional file parameter is required");
        ConfigurationSourceProvider configProvider = bootstrap.getConfigurationSourceProvider();
        ConfigurationSourceProvider configTransformer = getConfigTransformer(configProvider,additionalConfigs);
        bootstrap.setConfigurationSourceProvider(configTransformer);
        super.run(bootstrap, namespace);
    }

    private ConfigurationSourceProvider getConfigTransformer(ConfigurationSourceProvider configProvider, List<String> additionalConfigs) {
        final ParameterStoreConfigTransform parameterStoreConfigTransform = new ParameterStoreConfigTransform(new ParameterStoreLookup());
        final TrimConfigCommentsTransform trimConfigCommentsTransform = new TrimConfigCommentsTransform();
        return new CollectorConfigTransformer(configProvider, trimConfigCommentsTransform.andThen(parameterStoreConfigTransform),additionalConfigs);
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
        subparser.addArgument(ADDITIONALCONFIGS)
                .nargs("*")
                .help("additional configuration file");
    }

}