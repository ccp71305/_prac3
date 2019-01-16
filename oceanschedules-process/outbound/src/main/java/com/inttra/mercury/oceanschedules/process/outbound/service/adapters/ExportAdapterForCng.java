package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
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
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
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
                        csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary);
                        sparkPortPairScheduleGroupList.clear();
                    }
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary);
            }
        } else {
            informationLogger.addErrorLog(String.format("%s - Transactions per file cannot be null", inttraCompanyId));
        }
    }
}
