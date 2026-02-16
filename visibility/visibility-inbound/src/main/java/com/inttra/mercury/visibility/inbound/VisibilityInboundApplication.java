package com.inttra.mercury.visibility.inbound;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.messaging.config.SNSModule;
import com.inttra.mercury.messaging.config.SQSModule;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdReadOnlyMapper;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessorManagedHandler;
import com.inttra.mercury.visibility.inbound.config.CreateTables;
import com.inttra.mercury.visibility.inbound.config.ElasticSearchClientModule;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationInjector;
import com.inttra.mercury.visibility.inbound.persistence.oracle.mapper.ContainerEventSubscriptionMapper;
import com.inttra.mercury.visibility.inbound.resource.CargoVisibilityResource;
import com.inttra.mercury.visibility.inbound.resource.ContainerTrackingResource;
import com.inttra.mercury.visibility.inbound.resource.SupportResource;
import com.inttra.mercury.visibility.inbound.resource.VisibilityResource;
import com.palominolabs.metrics.guice.MetricsInstrumentationModule;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Slf4j
public class VisibilityInboundApplication {

	public static void main(final String[] args) throws Exception {
        log.info("Starting visibility application ...");
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(VisibilityResource.class);
        resourceList.add(ContainerTrackingResource.class);
        resourceList.add(SupportResource.class);
        resourceList.add(CargoVisibilityResource.class);

        List<Class<?>> legacyMappers = List.of(ContainerEventSubscriptionMapper.class);

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                DatabaseHealthCheckMapper.class,
                ContainerEventOutboundThresholdMapper.class);

        List<Class<?>> myBatisMapperReadOnlyClasses = new ArrayList<>(List.of(
                ContainerEventOutboundThresholdReadOnlyMapper.class));

        InttraServer<VisibilityInboundApplicationConfig> server = InttraServer.<VisibilityInboundApplicationConfig>builder()
                .moduleGenerator(VisibilityInboundApplicationInjector::generator)
                .configurationClass(VisibilityInboundApplicationConfig.class)
                .resources(resourceList)
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-containerEvent")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDatabase())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClasses)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mysql-containerEvent-readonly")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getReadOnlyDatabase())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperReadOnlyClasses)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttra")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(legacyMappers)
                        .build())
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator((c, e) -> new SQSModule(e))
                .moduleGenerator((c, e) -> new SNSModule(e))
                .moduleGenerator((c, e) -> new ElasticSearchClientModule(c.getEsTrackingConfig()))
                .moduleGenerator((c, e) -> MetricsInstrumentationModule.builder().withMetricRegistry(e.metrics()).build())
                .command(new CreateTables())
                .postSetupHook(VisibilityInboundApplication::registerFeatures)
                .postSetupHook(VisibilityInboundApplication::startListeners)
                .build();
        server.run(args);
	}

	private static void registerFeatures(VisibilityInboundApplicationConfig config, Environment env, Injector injector) {
        log.info("Registering Jersey features for multipart support...");
        env.jersey().register(MultiPartFeature.class);
        log.info("MultiPartFeature registered successfully");
    }

	private static void startListeners(VisibilityInboundApplicationConfig config, Environment env, Injector injector)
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
