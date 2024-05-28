package com.inttra.mercury.visibility.wm;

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
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationConfig;
import com.inttra.mercury.visibility.wm.config.VisibilityWMEventApplicationInjector;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class VisibilityWMEventApplication {

	public static void main(final String[] args) throws Exception {
        log.info("Starting wm visibility inbound application ...");

        InttraServer<VisibilityWMEventApplicationConfig> server = InttraServer.<VisibilityWMEventApplicationConfig>builder()
                .moduleGenerator(VisibilityWMEventApplicationInjector::generator)
                .configurationClass(VisibilityWMEventApplicationConfig.class)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .postSetupHook(VisibilityWMEventApplication::startListeners)
                .build();
        server.run(args);

	}

	private static void startListeners(VisibilityWMEventApplicationConfig config, Environment env, Injector injector) {
        final TypeLiteral<Set<StatusEventProcessor>> lit = new TypeLiteral<>() {
        };
        final Set<StatusEventProcessor> processors = injector.getInstance(Key.get(lit));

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
