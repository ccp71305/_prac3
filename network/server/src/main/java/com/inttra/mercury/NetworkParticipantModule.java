package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.connections.paymentproviders.PaymentProvider;
import com.inttra.mercury.connections.paymentproviders.paycargo.PaycargoPaymentProvider;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NetworkParticipantModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;


    public NetworkParticipantModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }
    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        Multibinder<PaymentProvider> paymentProviderMultibinder = Multibinder.newSetBinder(binder(), PaymentProvider.class);
        paymentProviderMultibinder.addBinding().to(PaycargoPaymentProvider.class);
    }
}
