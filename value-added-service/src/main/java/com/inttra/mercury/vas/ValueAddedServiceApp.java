package com.inttra.mercury.vas;

import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.vas.config.DynamoValueAddedServiceTableCommand;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.config.ValueAddedServiceModule;
import com.inttra.mercury.vas.resource.ValueAddedServiceResource;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Represents a DropWizard web service that operates on {@link ValueAddedServiceApp} resource.
 */
@Slf4j
public class ValueAddedServiceApp {
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ValueAddedServiceResource.class);

        InttraServer<ValueAddedServiceConfig> server = InttraServer.<ValueAddedServiceConfig>builder()
                .configurationClass(ValueAddedServiceConfig.class)
                .resources(resourceList)
                .moduleGenerators(getModuleGenerators())
                .command(new DynamoValueAddedServiceTableCommand())
                .build();

        server.run(args);
    }

    private static List<BiFunction<? super ValueAddedServiceConfig, Environment, Module>> getModuleGenerators() {
        List<BiFunction<? super ValueAddedServiceConfig, Environment, Module>> moduleGenerators = new ArrayList<>();
        moduleGenerators.add(ValueAddedServiceModule::new);
        return moduleGenerators;
    }

}
