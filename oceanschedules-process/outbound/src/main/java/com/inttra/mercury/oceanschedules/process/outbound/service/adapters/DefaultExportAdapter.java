package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.api.java.JavaRDD;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class DefaultExportAdapter extends  ExportAdapter implements Serializable {

    @Inject
    public DefaultExportAdapter(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                                IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                                InformationLogger informationLogger,
                                OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                                S3WorkspaceService s3WorkspaceService,
                                SQSClient sqsClient,
                                EdifactControlNumGenerator edifactControlNumGenerator,
                                TokenResolver tokenResolver) {
        super(integrationProfileServiceImpl, integrationProfileFormatServiceImpl,
                informationLogger, oceanSchedulesOutboundProcessorConfiguration, s3WorkspaceService,
                sqsClient, edifactControlNumGenerator, tokenResolver);
    }


    @Override
    public void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                         ScheduleExportSummary scheduleExportSummary,
                         String outboundProcessingDate) {
        String scacOrAlias = scheduleExportSummary.getLogContext().getAliasOrScac();
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String outputFileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputPath() + BACK_SLASH + outboundProcessingDate + BACK_SLASH +
                inttraCompanyId + BACK_SLASH + scacOrAlias + BACK_SLASH;
        String transformerBucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket();
        List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList = new ArrayList<>();
        List<List<DeltaPortPairSchedule>> sparkPortPairScheduleList = new ArrayList<>();
        Map<String, List<DeltaPortPairSchedule>> listMap = new HashMap<>();
        Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
        int count = 0;
        if (scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile() != null) {
            int transactionsPerFile = scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile();
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                String key = deltaPortPairSchedule.getVesselName() + BACK_SLASH + deltaPortPairSchedule.getLloydsNumber()
                        + BACK_SLASH + deltaPortPairSchedule.getVoyageNumber() + BACK_SLASH + deltaPortPairSchedule.getServiceName();
                count = groupScheduleToMap(deltaPortPairSchedule, key, count, listMap);
                if (count == SPARK_PORT_PAIR_GROUP) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    sparkPortPairScheduleList = new ArrayList<>();
                    listMap = new HashMap<>();
                    count = 0;
                    if (sparkPortPairScheduleGroupList.size() == transactionsPerFile) {
                        writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
                        sparkPortPairScheduleGroupList.clear();
                    }
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
            }
        } else {
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                String key = deltaPortPairSchedule.getVesselName() + BACK_SLASH + deltaPortPairSchedule.getLloydsNumber()
                        + BACK_SLASH + deltaPortPairSchedule.getVoyageNumber() + BACK_SLASH + deltaPortPairSchedule.getServiceName();
                count = groupScheduleToMap(deltaPortPairSchedule, key, count, listMap);
                if (count == SPARK_PORT_PAIR_GROUP) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    sparkPortPairScheduleList = new ArrayList<>();
                    listMap = new HashMap<>();
                    count = 0;
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                writeToS3LargeFileAndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
            }
        }
    }

    private void writeToS3AndSendSQSMessage(String transformerBucketName,
                                            List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                            ScheduleExportSummary scheduleExportSummary,
                                            String targetFileName,
                                            String inttraCompanyId) {
        try {
            String transformerOutputFileName = targetFileName + UUID.randomUUID().toString() + ".json";
            writeToS3(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList, inttraCompanyId);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName, inttraCompanyId);
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Exception due to %s", inttraCompanyId, ex));
        }
    }

    private void writeToS3LargeFileAndSendSQSMessage(String transformerBucketName,
                                                     List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                                     ScheduleExportSummary scheduleExportSummary,
                                                     String targetFileName,
                                                     String inttraCompanyId) {
        try {
            String transformerOutputFileName = targetFileName + UUID.randomUUID().toString() + ".json";
            writeToS3LargeFile(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList, inttraCompanyId);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName, inttraCompanyId);
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Exception due to %s", inttraCompanyId, ex));
        }
    }

    private void writeToS3(String bucketName, String transformerOutputFileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, String inttraCompanyId) throws Exception {
        informationLogger.addInfoLog(String.format("%s - Output Filename: %s", inttraCompanyId, transformerOutputFileName));
        String content = OBJECT_MAPPER.writeValueAsString(sparkPortPairScheduleGroupList);
        s3WorkspaceService.putObject(bucketName, transformerOutputFileName, content);
        informationLogger.addInfoLog(String.format("%s - File Written to S3", inttraCompanyId));
    }

    private void writeToS3LargeFile(String bucketName, String fileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, String inttraCompanyId) throws Exception {
        informationLogger.addInfoLog(String.format("%s - Output Filename: %s", inttraCompanyId, fileName));
        String tempFilename = String.format("/tmp/%s.txt", UUID.randomUUID().toString());
        OBJECT_MAPPER.writeValue(new File(tempFilename), sparkPortPairScheduleGroupList);
        informationLogger.addInfoLog(String.format("%s - File Written to local directory: %s", inttraCompanyId, tempFilename));
        File file = new File(tempFilename);
        s3WorkspaceService.multiPartUpload(bucketName, fileName, file);
        informationLogger.addInfoLog(String.format("%s - File Written to S3", inttraCompanyId));
        if (file.delete()) {
            informationLogger.addInfoLog(String.format("%s - Successfully deleted temp file %s", inttraCompanyId, tempFilename));
        } else {
            informationLogger.addWarnLog(String.format("%s - Failed to delete temp file %s", inttraCompanyId, tempFilename));
        }
    }
    private void createMetaDataAndSendSQSMessage(ScheduleExportSummary scheduleExportSummary, String transformerOutputFileName, String inttraCompanyId) {
        try {
            MetaData metaData = buildMetaData(scheduleExportSummary, transformerOutputFileName);
            String content = OBJECT_MAPPER.writeValueAsString(metaData);
            informationLogger.addInfoLog(String.format("%s - Metadata - %s", inttraCompanyId, content));
            sqsClient.sendMessage(oceanSchedulesOutboundProcessorConfiguration.getOutQueueUrl(), content);
            informationLogger.addInfoLog(String.format("%s - Submitted message to Transformer", inttraCompanyId));
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - SQS Message Failure due to %s", inttraCompanyId, ex));
        }
    }

    private MetaData buildMetaData(ScheduleExportSummary scheduleExportSummary, String transformerOutputFileName) {
        Map<String, String> projections = new HashMap<>();
        projections.put(TARGET_ID, scheduleExportSummary.getIntegrationProfileFormatId());
        projections.put(CONTEXT_CODE, PUBLISH_SCHEDULE);
        projections.put(TARGET_TYPE, INTEGRATION_PROFILE_FORMAT);
        projections.put(SCAC, scheduleExportSummary.getLogContext().getAliasOrScac());
        String rootWorkflowId = scheduleExportSummary.getLogContext().getRootWorkflowId();
        return new MetaData(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                rootWorkflowId,
                rootWorkflowId,
                oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket(),
                transformerOutputFileName,
                null,
                projections
        );
    }

}
