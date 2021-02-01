package com.inttra.mercury.visibility;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.messaging.config.SNSModule;
import com.inttra.mercury.messaging.config.SQSModule;
import com.inttra.mercury.visibility.config.DynamoContainerEventsTableCommand;
import com.inttra.mercury.visibility.config.VisibilityApplicationConfig;
import com.inttra.mercury.visibility.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.processor.sqs.SqsMessageHandlerManager;
import com.inttra.mercury.visibility.resource.ContainerTrackingResource;
import com.inttra.mercury.visibility.resource.VisibilityResource;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class VisibilityApplication {

	private static final Logger logger = LoggerFactory.getLogger(VisibilityApplication.class);

	public static void main(final String[] args) throws Exception {
	    logger.info("Starting visibility application ...");
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(VisibilityResource.class);
        resourceList.add(ContainerTrackingResource.class);
        InttraServer<VisibilityApplicationConfig> server = InttraServer.<VisibilityApplicationConfig>builder()
                .moduleGenerator(VisibilityApplicationInjector::generator)
                .configurationClass(VisibilityApplicationConfig.class)
                .resources(resourceList)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .moduleGenerator((c, e) -> MetricsInstrumentationModule.builder().withMetricRegistry(e.metrics()).build())
                .command(new DynamoContainerEventsTableCommand())
                .postSetupHook(VisibilityApplication::startEdiListener)
                .build();
        server.run(args);
	}

	private static void startEdiListener(VisibilityApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        // Start multiple SQS listeners at startup
        Set<SqsMessageHandler> handlers = injector.getInstance(Key.get(new TypeLiteral<Set<SqsMessageHandler>>() {}));
        for(SqsMessageHandler handler : handlers) {
            SqsMessageHandlerManager listener = new SqsMessageHandlerManager(handler);
            env.lifecycle().manage(listener);
            listener.start();
        }
    }
}
