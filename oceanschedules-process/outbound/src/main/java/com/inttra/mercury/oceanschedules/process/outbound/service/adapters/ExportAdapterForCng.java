package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.CSVWrite;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.api.java.JavaRDD;

import java.io.Serializable;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.Iterator;

@Slf4j
public class ExportAdapterForCng extends ExportAdapter implements Serializable {

    private CSVWrite csvWrite;

    @Inject
    public ExportAdapterForCng(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                               IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                               InformationLogger informationLogger,
                               OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                               S3WorkspaceService s3WorkspaceService,
                               SQSClient sqsClient,
                               CSVWrite csvWrite,
                               EdifactControlNumGenerator edifactControlNumGenerator,
                               TokenResolver tokenResolver) {
        super(integrationProfileServiceImpl, integrationProfileFormatServiceImpl,
                informationLogger, oceanSchedulesOutboundProcessorConfiguration, s3WorkspaceService,
                sqsClient, edifactControlNumGenerator, tokenResolver);
        this.csvWrite = csvWrite;
    }

    @Override
    public void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                         ScheduleExportSummary scheduleExportSummary,
                         String outboundProcessingDate) {
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        try {
            IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, scheduleExportSummary.getIntegrationProfileFormatId());
            IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());

            List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList = new ArrayList<>();
            List<List<DeltaPortPairSchedule>> sparkPortPairScheduleList = new ArrayList<>();
            Map<String, List<DeltaPortPairSchedule>> listMap = new HashMap<>();
            Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
            int count = 0;
            if (scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile() != null) {
                int transactionsPerFile = scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile();
                while (iterator.hasNext()) {
                    DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                    String key = deltaPortPairSchedule.getVesselName() + KEY_DELIMITER + deltaPortPairSchedule.getLloydsNumber()
                            + KEY_DELIMITER + deltaPortPairSchedule.getVoyageNumber() + KEY_DELIMITER + deltaPortPairSchedule.getServiceName();
                    count = groupScheduleToMap(deltaPortPairSchedule, key, count, listMap);
                    if (count == SPARK_PORT_PAIR_GROUP) {
                        addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                        sparkPortPairScheduleList = new ArrayList<>();
                        listMap = new HashMap<>();
                        count = 0;
                        if (sparkPortPairScheduleGroupList.size() == transactionsPerFile) {
                            writeFile(inttraCompanyId, ip, ipf, scheduleExportSummary, sparkPortPairScheduleGroupList);
                            sparkPortPairScheduleGroupList.clear();
                        }
                    }
                }
                if (count != 0) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    writeFile(inttraCompanyId, ip, ipf, scheduleExportSummary, sparkPortPairScheduleGroupList);
                }
            } else {
                informationLogger.addErrorLog(String.format("%s - Transactions per file cannot be null", inttraCompanyId));
            }
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Failure due to %s", inttraCompanyId, ex));
        }
    }

    private void writeFile(String inttraCompanyId,
                           IntegrationProfile ip,
                           IntegrationProfileFormat ipf,
                           ScheduleExportSummary scheduleExportSummary,
                           List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) throws Exception {
        String rootWorkflowId = scheduleExportSummary.getLogContext().getRootWorkflowId();
        String scacOrAlias = scheduleExportSummary.getLogContext().getAliasOrScac();
        String receiverId = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, RECEIVER_ID_ATTRIBUTE);

        String fileDeliveryPath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_DELIVERY_PATH_ATTRIBUTE);
        fileDeliveryPath = validatePath(fileDeliveryPath);
        fileDeliveryPath = patternResolver(fileDeliveryPath, inttraCompanyId, scacOrAlias, ipf, ip);

        String fileArchivePath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_ARCHIVE_PATH_ATTRIBUTE);
        fileArchivePath = validatePath(fileArchivePath);
        fileArchivePath = patternResolver(fileArchivePath, inttraCompanyId, scacOrAlias, ipf, ip);

        String fileName = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_NAME_PATTERN_ATTRIBUTE);
        fileName = patternResolver(fileName, inttraCompanyId, scacOrAlias, ipf, ip);

        int countOfSchedules = getCount(sparkPortPairScheduleGroupList);
        String controlNumber = generateControlNumber();
        csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary, receiverId, fileDeliveryPath, fileArchivePath, fileName, countOfSchedules, controlNumber, rootWorkflowId);
    }

}
