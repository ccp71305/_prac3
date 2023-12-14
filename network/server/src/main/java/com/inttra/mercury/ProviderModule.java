package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.common.utils.Constants;
import com.inttra.mercury.providers.ebl.wavebl.connection.service.WaveBLProviderConnectionService;
import com.inttra.mercury.providers.ebl.wavebl.registration.service.WaveBLProviderRegistrationService;
import io.dropwizard.core.setup.Environment;

public class ProviderModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;

    public ProviderModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }
    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        MapBinder<String, ProviderInvocationService> providerInvocationServiceMapBinder = MapBinder.newMapBinder(binder(), String.class, ProviderInvocationService.class);
        providerInvocationServiceMapBinder.addBinding(Constants.EBL_WAVE_BL_REGISTER_SERVICE).to(WaveBLProviderRegistrationService.class);
        providerInvocationServiceMapBinder.addBinding(Constants.EBL_WAVE_BL_CONNECTION_SERVICE).to(WaveBLProviderConnectionService.class);
    }
}
