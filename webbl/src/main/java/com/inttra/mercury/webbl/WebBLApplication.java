package com.inttra.mercury.webbl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.condition.Condition;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.webbl.config.WebBLDynamoModule;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.webbl.common.listener.InttraDBListener;
import com.inttra.mercury.webbl.common.listener.NetworkDBListener;
import com.inttra.mercury.webbl.common.listener.SQSListener;
import com.inttra.mercury.webbl.common.listener.support.ListenerManager;
import com.inttra.mercury.webbl.config.AppianWayConfig;
import com.inttra.mercury.webbl.config.InboundServiceModule;
import com.inttra.mercury.webbl.config.OutboundServiceModule;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.config.WebBLInjector;
import com.inttra.mercury.webbl.config.WebBLLifecycleListener;
import com.inttra.mercury.webbl.config.WebBLMessagingModule;
import com.inttra.mercury.webbl.config.WebBLStorageModule;
import com.inttra.mercury.webbl.model.subscription.ConditionDeserializer;
import com.inttra.mercury.webbl.persistence.RetryRequestMapper;
import com.inttra.mercury.webbl.persistence.WebBLDao;
import com.inttra.mercury.webbl.persistence.WebBLMapper;
import com.inttra.mercury.webbl.resource.WebBLResource;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

@Slf4j
public class WebBLApplication {

    public static void main(final String[] args) throws Exception {
        log.info("Java Version : {}", Runtime.version());
        List<Class<?>> mySQLDbMappers = new ArrayList<>(List.of(RetryRequestMapper.class));
        List<Class<?>> oracleDbMappers = new ArrayList<>(List.of(WebBLMapper.class));
        List<Class<?>> oracleTransactionalServices = new ArrayList<>(List.of(WebBLDao.class));
        InttraServer<WebBLConfig> server = InttraServer.<WebBLConfig>builder()
                .moduleGenerator(WebBLInjector::generator)
                .moduleGenerator((c, e) -> new WebBLStorageModule(c))
                .moduleGenerator((c, e) -> new WebBLMessagingModule(c))
                .moduleGenerator((c, e) -> new InboundServiceModule(e))
                .moduleGenerator((c, e) -> new OutboundServiceModule(c.getAppianWayConfig(), e))
                .moduleGenerator((c, e) -> new WebBLDynamoModule(c, e))
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-webbl")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getAppianWayConfig().getNetworkDataBase())
                        .environment(e)
                        .mybatisMapperClasses(mySQLDbMappers)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-webbl")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getAppianWayConfig().getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(oracleDbMappers)
                        .transactionalServiceClasses(oracleTransactionalServices)
                        .build())
                .configurationClass(WebBLConfig.class)
                .resources(CollectionSupport.list(WebBLResource.class))
                .postSetupHook(WebBLApplication::configureLifecycle)
                .postSetupHook(WebBLApplication::startListener)
                .build();
        server.run(args);
    }

    private static void startListener(WebBLConfig config, Environment env, Injector injector) {
        AppianWayConfig appianWayConfig = config.getAppianWayConfig();
        if (appianWayConfig.isListenerEnabled()) {
            final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Key.get(SQSListener.class, Names.named("pdf"))),
                    injector.getInstance(Key.get(SQSListener.class, Names.named("zip"))), injector.getInstance(NetworkDBListener.class), injector.getInstance(InttraDBListener.class), config);
            env.lifecycle().manage(listenerManager);
            listenerManager.start();
        } else {
            log.info("Not starting Appian Way listener");
        }
    }

    private static void configureLifecycle(WebBLConfig blConfig, Environment environment, Injector injector) {
        environment.lifecycle().addEventListener(new WebBLLifecycleListener(
                environment,
                injector.getInstance(Key.get(ExecutorService.class, Names.named(OutboundServiceModule.NAME))),
                injector.getInstance(Key.get(Queue.class, Names.named(OutboundServiceModule.NAME))),
                injector.getInstance(Key.get(ExecutorService.class, Names.named(InboundServiceModule.ZIP_PROCESSOR))),
                injector.getInstance(Key.get(Queue.class, Names.named(InboundServiceModule.ZIP_PROCESSOR))),
                injector.getInstance(Key.get(ExecutorService.class, Names.named(InboundServiceModule.PDF_PROCESSOR))),
                injector.getInstance(Key.get(Queue.class, Names.named(InboundServiceModule.PDF_PROCESSOR)))));

        SimpleModule module = new SimpleModule();
        module.addDeserializer(Condition.class, new ConditionDeserializer());
        environment.getObjectMapper()
                .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
                .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE, true)
                .configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .registerModule(module);
    }
}
