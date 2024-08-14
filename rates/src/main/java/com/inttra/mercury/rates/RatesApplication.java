package com.inttra.mercury.rates;

import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.module.RatesModule;
import com.inttra.mercury.rates.contract.resource.ContractRateResource;
import com.inttra.mercury.rates.spot.module.SpotRatesModule;
import com.inttra.mercury.rates.spot.resource.SpotRatesResource;
import io.dropwizard.core.setup.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Represents a DropWizard web service that operates on {@link RatesApplication} resources.
 */
public class RatesApplication {
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ContractRateResource.class);
        resourceList.add(SpotRatesResource.class);

        InttraServer<RatesConfig> server = InttraServer.<RatesConfig>builder()
                .configurationClass(RatesConfig.class)
                .resources(resourceList)
                .moduleGenerators(getModuleGenerators())
                .build();

        server.run(args);
    }

    private static List<BiFunction<? super RatesConfig, Environment, Module>> getModuleGenerators() {
        List<BiFunction<? super RatesConfig, Environment, Module>> moduleGenerators = new ArrayList<>();
        moduleGenerators.add(RatesModule::new);
        moduleGenerators.add(SpotRatesModule::new);
        return moduleGenerators;
    }

}
