package com.inttra.mercury.visibility.matcher;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.interceptor.AuroraDBLoadBalancingInterceptor;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.messaging.config.SNSModule;
import com.inttra.mercury.messaging.config.SQSModule;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandler;
import com.inttra.mercury.visibility.common.processor.sqs.SqsMessageHandlerManager;
import com.inttra.mercury.visibility.matcher.config.VisibilityMatcherApplicationConfig;
import com.inttra.mercury.visibility.matcher.config.VisibilityMatcherApplicationInjector;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Slf4j
public class VisibilityMatcherApplication {
	public static void main(final String[] args) throws Exception {
	    log.info("Starting visibility matcher application ...");

        List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
                DatabaseHealthCheckMapper.class,
                ContainerEventOutboundThresholdMapper.class));
        Collection myBatisInterceptorCollection = List.of(AuroraDBLoadBalancingInterceptor.class);

        InttraServer<VisibilityMatcherApplicationConfig> server = InttraServer.<VisibilityMatcherApplicationConfig>builder()
                .moduleGenerator(VisibilityMatcherApplicationInjector::generator)
                .configurationClass(VisibilityMatcherApplicationConfig.class)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-containerEvent")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClasses)
                        .interceptors(myBatisInterceptorCollection)
                        .build())
                .moduleGenerator((c, e) -> MetricsInstrumentationModule.builder().withMetricRegistry(e.metrics()).build())
                .postSetupHook(VisibilityMatcherApplication::startListeners)
                .build();
        server.run(args);
	}

	private static void startListeners(VisibilityMatcherApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final TypeLiteral<Set<StatusEventProcessor>> lit = new TypeLiteral<Set<StatusEventProcessor>>() {};
        final Key<Set<StatusEventProcessor>> key = Key.get(lit);
        final Set<StatusEventProcessor> processors = injector.getInstance(key);

        if (processors != null) {
            for (StatusEventProcessor processor : processors) {
                if (processor.isEnabled()) {
                    startListener(env, processor.getSqsMessageHandler());
                }
            }
        }
    }

    private static void startListener(Environment env, SqsMessageHandler handler) throws Exception {
        SqsMessageHandlerManager listener = new SqsMessageHandlerManager(handler);
        env.lifecycle().manage(listener);
        listener.start();
    }
}
