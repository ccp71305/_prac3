package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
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

    private final static String RECEIVER_ID_ATTRIBUTE = "receiverEDIId";
    private final static String FILE_DELIVERY_PATH_ATTRIBUTE = "fileDeliveryPath";
    private final static String FILE_ARCHIVE_PATH_ATTRIBUTE = "fileArchivePath";
    private final static String DATE_PATTERN = "YYYYMMDD";
    private final static String MFT_ID_ATTRIBUTE = "mftId";

    private CSVWrite csvWrite;
    private String inttraCompanyId;
    private String fileName;
    private String mftId;
    private String receiverId;
    private String fileDeliveryPath;
    private String fileArchivePath;
    private ScheduleExportSummary scheduleExportSummary;

    @Inject
    public ExportAdapterForCng(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                               IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                               InformationLogger informationLogger,
                               OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                               S3WorkspaceService s3WorkspaceService,
                               SQSClient sqsClient,
                               CSVWrite csvWrite,
                               EdifactControlNumGenerator edifactControlNumGenerator) {
        super(integrationProfileServiceImpl, integrationProfileFormatServiceImpl,
                informationLogger, oceanSchedulesOutboundProcessorConfiguration, s3WorkspaceService,
                sqsClient, edifactControlNumGenerator);
        this.csvWrite = csvWrite;
    }

    @Override
    public void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                         ScheduleExportSummary scheduleExportSummary,
                         String outboundProcessingDate) {
        try {
            this.scheduleExportSummary = scheduleExportSummary;
            this.inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            String rootWorkflowId = scheduleExportSummary.getLogContext().getWorkflowId();
            setFileDetails();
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
                            fileName = generateFileName();
                            int countOfSchedules = getCount(sparkPortPairScheduleGroupList);
                            String controlNumber = generateControlNumber();
                            csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary, receiverId, fileDeliveryPath, fileArchivePath, fileName, countOfSchedules, controlNumber, rootWorkflowId);
                            sparkPortPairScheduleGroupList.clear();
                        }
                    }
                }
                if (count != 0) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    fileName = generateFileName();
                    int countOfSchedules = getCount(sparkPortPairScheduleGroupList);
                    String controlNumber = generateControlNumber();
                    csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary, receiverId, fileDeliveryPath, fileArchivePath, fileName, countOfSchedules, controlNumber, rootWorkflowId);
                }
            } else {
                informationLogger.addErrorLog(String.format("%s - Transactions per file cannot be null", inttraCompanyId));
            }
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Failure due to %s", inttraCompanyId, ex));
        }
    }

    private void setFileDetails() throws Exception {
        IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, scheduleExportSummary.getIntegrationProfileFormatId());
        receiverId = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, RECEIVER_ID_ATTRIBUTE);
        fileDeliveryPath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_DELIVERY_PATH_ATTRIBUTE);
        fileArchivePath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_ARCHIVE_PATH_ATTRIBUTE);
        IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());
        mftId = getMftId(inttraCompanyId, ip);
        fileDeliveryPath = replacePattern(fileDeliveryPath, MFT_ID_ATTRIBUTE, mftId);
        fileArchivePath = replacePattern(fileArchivePath, MFT_ID_ATTRIBUTE, mftId);
        fileArchivePath = replacePattern(fileArchivePath, DATE_PATTERN, generateDate(DATE_PATTERN));
    }

    private String generateFileName() {
        String randomNumberFirst = generateRandomNumber();
        String randomNumberSecond = generateRandomNumber();
        String DATE_FORMAT = "yyyyMMddHHmmss";
        String date = generateDate(DATE_FORMAT);
        String fileName = randomNumberFirst + "_" + randomNumberSecond + "_" + date + ".csv";
        return fileName;
    }
}
