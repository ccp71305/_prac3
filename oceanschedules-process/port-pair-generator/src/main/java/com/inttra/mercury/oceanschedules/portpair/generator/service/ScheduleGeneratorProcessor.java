package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.sqs.model.Message;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.InttraSchedulesMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import io.searchbox.strings.StringUtils;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ProcessingException;
import org.slf4j.MDC;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Singleton
public class ScheduleGeneratorProcessor {
    private final S3WorkspaceService s3WorkspaceService;
    private final PortPairGeneratorConfig config;
    private final Map<String, InttraSchedulesMapper> inttraSchedulesMappers;

    private final LocalDateTime interChangeDateTime;

    PreFetchElasticIndexer elasticPreFetchElasticIndexer;

    private DynamoService dynamoService;

    @Inject
    public ScheduleGeneratorProcessor(Set<InttraSchedulesMapper> inttraMappers, S3WorkspaceService s3WorkspaceService,
                                      PortPairGeneratorConfig config, PreFetchElasticIndexer elasticPreFetchElasticIndexer,DynamoService dynamoService) {
        this.inttraSchedulesMappers = new HashMap<>();
        inttraMappers.forEach(inttraMapper -> {
            inttraMapper.getScacCodes().forEach(scac -> inttraSchedulesMappers.put(scac.toUpperCase(), inttraMapper));
        });
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
        LocalDateTime utcDateTime=LocalDateTime.now(ZoneId.of("UTC"));
        this.interChangeDateTime= LocalDateTime.of(utcDateTime.toLocalDate(), LocalTime.MAX);
        this.elasticPreFetchElasticIndexer = elasticPreFetchElasticIndexer;
        this.dynamoService = dynamoService;
    }

    public void process(Message sqsMessage) throws ProcessingException {
        ExternalAPIResponse externalAPIResponse = null;
        log.info("PortPairGenerator process Start. SQS ID: {} ",sqsMessage.getMessageId());
        try {
            Set<InttraSchedule> inttraSchedules =null;
            externalAPIResponse = ObjectMapperUtil.fromJsonString(sqsMessage.getBody(), ExternalAPIResponse.class);
            MDC.put("ID",getId(externalAPIResponse));
            InttraSchedulesMapper inttraSchedulesMapper = inttraSchedulesMappers.get(externalAPIResponse.getScac());
            if(inttraSchedulesMapper !=null ){
                inttraSchedules=inttraSchedulesMapper.createInttraSchedules(externalAPIResponse);

            }else{
                log.warn("No mapper defined for scac  {} ",externalAPIResponse.getScac() );
            }
            log.info("Processing SQS ID: {}, Schedule [ scac:{} ]",sqsMessage.getMessageId(),externalAPIResponse.getScac());
            if(inttraSchedules !=null && inttraSchedules.size()>0) {
                log.info("InttraSchedules size for portpair id : {} , SCAC:  {} ,originUnloc : {} ,destinationUnloc : {}, dateIndicator: {},  Size : {}  ",
                        externalAPIResponse.getPortPairId(),externalAPIResponse.getScac(),externalAPIResponse.getOriginUnLoc(),externalAPIResponse.getDestinationUnLoc(),externalAPIResponse.getDateIndicator(),inttraSchedules.size());
                validateAndRemoveInvalidSchedules(inttraSchedules, externalAPIResponse);
                log.info("InttraSchedules size after validations for portpair id : {} , SCAC:  {} ,originUnloc : {} ,destinationUnloc : {}, dateIndicator: {},  Size : {}  ",
                        externalAPIResponse.getPortPairId(),externalAPIResponse.getScac(),externalAPIResponse.getOriginUnLoc(),externalAPIResponse.getDestinationUnLoc(),externalAPIResponse.getDateIndicator(),inttraSchedules.size());
                if(!inttraSchedules.isEmpty()) {
                     dynamoService.sendToDynamoDatastore(inttraSchedules, externalAPIResponse);
                 }
            }else{
                log.info("No InttraSchedules generated  for portpair id : {} , SCAC:  {} ,originUnloc : {} ,destinationUnloc : {}, dateIndicator: {}   ",
                        externalAPIResponse.getPortPairId(),externalAPIResponse.getScac(),externalAPIResponse.getOriginUnLoc(),externalAPIResponse.getDestinationUnLoc(),externalAPIResponse.getDateIndicator());
                //TBD remove existing API schedules in dynamo if no InttaSchedules in current run
            }
            log.info("Processing Completed SQS ID: {},  scac:{}",sqsMessage.getMessageId(),externalAPIResponse.getScac());
        } catch (Exception e) {
            log.error("Failed to process INTTRA Schedule {}, cause {}", sqsMessage.getBody(), e.getMessage(),e);
            throw new ProcessingException(e);
        }finally {
            log.info("PortPairGenerator process Complete. SQS ID: {} ",sqsMessage.getMessageId());
            MDC.clear();
        }
    }

    private void validateAndRemoveInvalidSchedules(Set<InttraSchedule> inttraSchedules, ExternalAPIResponse externalAPIResponse) {
        inttraSchedules.removeIf(schedule ->
                (schedule.getOriginDepartureDate() == null)
                        || (schedule.getDestinationArrivalDate() == null)
                        || (schedule.getOriginUnloc() == null || StringUtils.isBlank(schedule.getOriginUnloc()))
                        || (schedule.getDestinationUnloc() == null || StringUtils.isBlank(schedule.getDestinationUnloc()))
                        || (schedule.getCarrierId() == null || schedule.getCarrierId() == 0)
                        || (schedule.getVoyageNumber() == null || StringUtils.isBlank(schedule.getVoyageNumber()))
                        || (schedule.getVesselName() == null || StringUtils.isBlank(schedule.getVesselName())));
    }

    private String  getId(ExternalAPIResponse externalAPIResponse){
        return externalAPIResponse.getScac() + "-" + externalAPIResponse.getOriginUnLoc() + "-" + externalAPIResponse.getDestinationUnLoc() + "-" + externalAPIResponse.getDateIndicator();
    }


}
