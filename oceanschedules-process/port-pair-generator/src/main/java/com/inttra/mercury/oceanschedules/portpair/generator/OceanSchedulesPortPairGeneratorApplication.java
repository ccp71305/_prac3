package com.inttra.mercury.oceanschedules.portpair.generator;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.oceanschedules.portpair.generator.config.OceanSchedulesPortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.module.OceanSchedulesPortPairGeneratorModule;
import com.inttra.mercury.oceanschedules.portpair.generator.service.PrefetchElasticService;
import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import com.inttra.mercury.oceanschedules.portpair.generator.service.S3MergeService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Represents a DropWizard web service that operates on {@link OceanSchedulesPortPairGeneratorApplication} resources.
 */
@Slf4j
public class OceanSchedulesPortPairGeneratorApplication {
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        log.info("Starting OS Port-Pair application ...");

        InttraServer<OceanSchedulesPortPairGeneratorConfig> server = InttraServer.<OceanSchedulesPortPairGeneratorConfig>builder()
                .configurationClass(OceanSchedulesPortPairGeneratorConfig.class)
                .moduleGenerator(OceanSchedulesPortPairGeneratorModule::new)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .build();

        server.run(args);
        startListeners(server);
        deleteOldPrefetchIndexes(server);
        try {
             mergeS3Files(server);
        }catch (Exception e){
            log.error("Exception in merging files ", e);
        }
        System.exit(0);
    }

    private static void deleteOldPrefetchIndexes(InttraServer<OceanSchedulesPortPairGeneratorConfig> server) {
        try {
            Injector injector = server.getInjector();
            PrefetchElasticService prefetchService = injector.getInstance(PrefetchElasticService.class);
            prefetchService.deleteOldPrefetchIndexes();

        } catch (Exception e) {
            log.error("Exception in deleting prefetch indexes", e);
        }
    }

    private static void mergeS3Files(InttraServer<OceanSchedulesPortPairGeneratorConfig> server) {
        Injector injector = server.getInjector();
        S3MergeService s3MergeService= injector.getInstance(S3MergeService.class);
        s3MergeService.mergeFiles();

    }

    private static void startListeners(InttraServer<OceanSchedulesPortPairGeneratorConfig> server) throws Exception {
        Injector injector = server.getInjector();
        List<SqsThreadPoolListener> listeners = List.of(
                injector.getInstance(Key.get(SqsThreadPoolListener.class, Names.named("portPairGeneratorHandler")))
        );
        ListenerExecutor listenerExecutor = new ListenerExecutor(listeners);
        listenerExecutor.startListening();
        listenerExecutor.waitForCompletion();
    }

}
