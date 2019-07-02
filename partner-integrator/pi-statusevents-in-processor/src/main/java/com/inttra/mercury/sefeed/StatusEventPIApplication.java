package com.inttra.mercury.sefeed;

import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.sefeed.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.config.SEFeedApplicationInjector;
import com.inttra.mercury.sefeed.dao.SEFeedMapper;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

@Slf4j
public class StatusEventPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(StatusEventPIApplication.class);
    static List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
            DatabaseHealthCheckMapper.class,
            SEFeedMapper.class));

    public static InttraServer<SEFeedApplicationConfig> newServer() {
        return InttraServer.<SEFeedApplicationConfig>builder()
                .configurationClass(SEFeedApplicationConfig.class)
                .moduleGenerator(SEFeedApplicationInjector::generator)
                .moduleGenerators(getModuleGenerators(myBatisMapperClasses))
                .postSetupHook(StatusEventPIApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting StatusEventPIApplication...");
        InttraServer<SEFeedApplicationConfig> server = newServer();
        server.run(args);
    }

    private static List<BiFunction<? super SEFeedApplicationConfig, Environment, Module>> getModuleGenerators(List<Class<?>> myBatisMapperClasses) {
        List<BiFunction<? super SEFeedApplicationConfig, Environment, Module>> moduleGenerators = new ArrayList<>();
        moduleGenerators.add((c, e) -> (new MyBatisConfigModule<>(c, e, myBatisMapperClasses)));
        return moduleGenerators;
    }

    private static void startListener(SEFeedApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final com.inttra.mercury.common.listener.sqs.ListenerManager listenerManager = injector.getInstance(com.inttra.mercury.common.listener.sqs.ListenerManager.class);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
