package com.inttra.mercury.visibility.pending;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.messaging.config.SNSModule;
import com.inttra.mercury.messaging.config.SQSModule;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessorManagedHandler;
import com.inttra.mercury.visibility.pending.config.VisibilityPendingApplicationConfig;
import com.inttra.mercury.visibility.pending.config.VisibilityPendingApplicationInjector;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class VisibilityPendingApplication {
	public static void main(final String[] args) throws Exception {
	    log.info("Starting visibility matcher application ...");

        InttraServer<VisibilityPendingApplicationConfig> server = InttraServer.<VisibilityPendingApplicationConfig>builder()
                .moduleGenerator(VisibilityPendingApplicationInjector::generator)
                .configurationClass(VisibilityPendingApplicationConfig.class)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .moduleGenerator((c, e) -> MetricsInstrumentationModule.builder().withMetricRegistry(e.metrics()).build())
                .postSetupHook(VisibilityPendingApplication::startListeners)
                .build();
        server.run(args);
	}

	private static void startListeners(VisibilityPendingApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final TypeLiteral<Set<StatusEventProcessor>> lit = new TypeLiteral<Set<StatusEventProcessor>>() {};
        final Key<Set<StatusEventProcessor>> key = Key.get(lit);
        final Set<StatusEventProcessor> processors = injector.getInstance(key);

        if (processors != null) {
            for (StatusEventProcessor processor : processors) {
                if (processor.isEnabled()) {
                    StatusEventProcessorManagedHandler handler = new StatusEventProcessorManagedHandler(processor);
                    env.lifecycle().manage(handler);
                }
            }
        }
    }
}
