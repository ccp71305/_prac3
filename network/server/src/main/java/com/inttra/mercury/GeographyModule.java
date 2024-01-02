package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.mercury.manage.geography.model.Constants.GEO_MANAGEMENT_FILE_STORAGE;

@Slf4j
public class GeographyModule extends AbstractModule {

    private NetworkServicesConfig networkServicesConfig;
    private Environment environment;

    public GeographyModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(String.class).annotatedWith(Names.named(GEO_MANAGEMENT_FILE_STORAGE)).toInstance(networkServicesConfig.getGeographyManagementConfig().getBucketName());
    }
}
