package com.inttra.mercury.oceanschedules.collector.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageRequest;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairReadOnlyDao;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.ServiceEnablement;
import com.inttra.mercury.oceanschedules.process.common.threading.BoundedBlockingThreadPool;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ProcessingException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class ScheduleCollectorProcessor {
    public static final int TERMINATION_WAIT_TIMEOUT_IN_SECONDS = 120;
    private final Map<String, OceanSchedulesMapper> oceanSchedulesMappers;
    private final SQSClient sqsClient;

    private final AmazonSQS extendedSqs;
    private final String outboundSqsUrl;
    private PortPairReadOnlyDao portPairReadOnlyDao;
    private OceanSchedulesCollectorConfig configuration;

    @Inject
    public ScheduleCollectorProcessor(Set<OceanSchedulesMapper> externalOceanSchedulesClients,
                                      SQSClient sqsClient, PortPairReadOnlyDao portPairReadOnlyDao,
                                      OceanSchedulesCollectorConfig configuration,AmazonSQS extendedSqs) {
        this.oceanSchedulesMappers = new HashMap<>();
        externalOceanSchedulesClients.forEach(externalOceanSchedulesClient -> {
            externalOceanSchedulesClient.getScacCodes().forEach(scac -> oceanSchedulesMappers.put(scac.toUpperCase(), externalOceanSchedulesClient));
        });
        this.sqsClient = sqsClient;
        this.extendedSqs =extendedSqs;
        this.outboundSqsUrl = configuration.getScheduleCollectorConfig().getOutboundScheduleSqs().getUrl();
        this.portPairReadOnlyDao=portPairReadOnlyDao;
        this.configuration=configuration;
    }

    public void process() throws ProcessingException {
        try {
            MDC.put("ID", configuration.getExternalServiceDefinition().getName());
            log.info("Starting process");
            ServiceEnablement serviceEnablement = portPairReadOnlyDao.getServiceEnablement(configuration.getExternalServiceDefinition().getName());
            if(serviceEnablement == null ){
                log.error("Service Enablement not found for external service :[{}]", configuration.getExternalServiceDefinition().getName());
                throw new ProcessingException("Service Enablement entry not found for external service :[" + configuration.getExternalServiceDefinition().getName() + "]");
            }
            validateServiceEnablement(serviceEnablement);
            /*Get the ExternalClient for the scac (It will be same External Carrier client  for all the scacs for a carrier )*/
            OceanSchedulesMapper oceanSchedulesMapper = oceanSchedulesMappers.get(configuration.getExternalServiceDefinition().getScacs().get(0));
            ThrottlingConfig throttlingConfig = ThrottlingConfig.builder().timeUnit(serviceEnablement.getTokenIntervalUnit()).tokenCount(serviceEnablement.getTokenCount()).interval(serviceEnablement.getTokenInterval()).build();
            TokenBucket tokenBucket =oceanSchedulesMapper.initializeTokenBucket(throttlingConfig);
            if (serviceEnablement.isEnabledFlag()) {
                BoundedBlockingThreadPool boundedBlockingThreadPool = new BoundedBlockingThreadPool(configuration.getScheduleCollectorConfig().getThreadPoolConfig());
                log.info("Collecting Portpairs");
                List<PortPair> portPairs = portPairReadOnlyDao.collectPortPairs(configuration.getExternalServiceDefinition().getScacs());
                log.info("Total port pairs fetched {} ", portPairs.size());
                processPortpairsAndWaitForCompletion(portPairs, boundedBlockingThreadPool);
                /*Error Retry Block*/
                log.info("Starting error retry");
                List<PortPair> retryPortPairs = portPairReadOnlyDao.collectRetryPortPairs(configuration.getExternalServiceDefinition().getScacs(), configuration.getRetryErrorCodes());
                log.info("Total port pairs fetched for Error Retry {} ", retryPortPairs.size());
                processPortpairsAndWaitForCompletion(retryPortPairs, boundedBlockingThreadPool);
                /*End Error Retry*/
                log.info("Error retry Completed. collector process completed for external service :[{}]", configuration.getExternalServiceDefinition().getName());
                tokenBucket.stopRefillThread();
            } else {
                log.warn("OS Collector is not enabled for external service :[{}]. Shutting down ", configuration.getExternalServiceDefinition().getName());
            }
            tokenBucket.stopRefillThread();
        } catch (Exception e) {
            log.error("{} - Failed processing", e);
            throw new ProcessingException(e);
        }

    }

    private void validateServiceEnablement(ServiceEnablement serviceEnablement) {
        if (StringUtils.isEmpty(serviceEnablement.getTokenIntervalUnit()) || serviceEnablement.getTokenInterval() == null || serviceEnablement.getTokenCount() == null) {
            log.error("Throttling configuration is not set for external service :[{}] ", configuration.getExternalServiceDefinition().getName());
            throw new ProcessingException("Throttling configuration is not set for external service :[" + configuration.getExternalServiceDefinition().getName() + "]");
        }
        try {
            TimeUnit.valueOf(serviceEnablement.getTokenIntervalUnit());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ProcessingException("Invalid token interval unit [" + serviceEnablement.getTokenIntervalUnit() + "] for external service :[" + configuration.getExternalServiceDefinition().getName() + "]");
        }


    }

    private void processPortpairsAndWaitForCompletion(List<PortPair> portPairs, BoundedBlockingThreadPool boundedBlockingThreadPool) throws InterruptedException {
        if (!portPairs.isEmpty()) {
            CountDownLatch collectorLatch = new CountDownLatch(portPairs.size());
            for (PortPair portPair : portPairs) {
                boundedBlockingThreadPool.execute(() -> {
                    try {
                        processPortPair(portPair);
                    } finally {
                        collectorLatch.countDown();
                    }
                });
            }
            collectorLatch.await(); // Blocks until all processPortPair calls are done
        }
    }

    private void processPortPair(PortPair portPair){
        try {
            MDC.put("ID",configuration.getExternalServiceDefinition().getName());
            log.info("Processing Port Pair[ id: {} scac:{}, load:{}, destination:{} ]", portPair.getId(), portPair.getScac(), portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());

            OceanSchedulesMapper mapper = oceanSchedulesMappers.get(portPair.getScac().toUpperCase());
            List<ExternalAPIResponse> carrierApiResponse = mapper.invokeExternalApi(portPair);
            if (carrierApiResponse != null && !carrierApiResponse.isEmpty()) {
                log.info("Sending SQS payload for PortPair {}", portPair.getId());
                carrierApiResponse.forEach(this::sendToOutboundSqs);
            } else {
                log.info("No SQS payload for PortPair {}", portPair.getId());
            }
            log.info("Processing Completed Port Pair[ id: {} scac:{}, load:{}, destination:{} ]", portPair.getId(), portPair.getScac(), portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode());
        }catch (Exception e){
            log.info("Processing Failed Port Pair[ id: {} scac:{}, load:{}, destination:{} ]. Exception {}", portPair.getId(), portPair.getScac(), portPair.getLoadPortUnCode(), portPair.getDestinationPortUnCode(),e);

        }
    }

    private void sendToOutboundSqs(ExternalAPIResponse externalAPIResponse) {
        String sqsMessageBody = ObjectMapperUtil.toJsonString(externalAPIResponse);
        log.info("SQS Payload {} ",sqsMessageBody);
        sqsClient.sendMessage(outboundSqsUrl,sqsMessageBody);
    }


    public void shutdownAndAwaitTermination(ExecutorService executor) {
        log.info("Executor shutdown initiated");
        executor.shutdown(); // Disable new tasks from being submitted
        try {
            // Wait a while for existing tasks to terminate
            if (!executor.awaitTermination(TERMINATION_WAIT_TIMEOUT_IN_SECONDS, TimeUnit.SECONDS)) {
                log.info("Executor force shutdown initiated");
                executor.shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!executor.awaitTermination(TERMINATION_WAIT_TIMEOUT_IN_SECONDS, TimeUnit.SECONDS)) {
                    log.error("Executor service did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            executor.shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }
    }
}
