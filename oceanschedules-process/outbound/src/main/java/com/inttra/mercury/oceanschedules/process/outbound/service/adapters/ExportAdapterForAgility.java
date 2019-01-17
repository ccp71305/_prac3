package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import com.inttra.mercury.oceanschedules.process.outbound.service.QualifierMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.api.java.JavaRDD;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Slf4j
public class ExportAdapterForAgility extends ExportAdapter implements Serializable {

    @Inject
    public ExportAdapterForAgility(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                                   IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                                   InformationLogger informationLogger,
                                   OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                                   S3WorkspaceService s3WorkspaceService,
                                   SQSClient sqsClient,
                                   EdifactControlNumGenerator edifactControlNumGenerator) {
        super(integrationProfileServiceImpl, integrationProfileFormatServiceImpl,
                informationLogger, oceanSchedulesOutboundProcessorConfiguration, s3WorkspaceService,
                sqsClient, edifactControlNumGenerator);
    }


    @Override
    public void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                         ScheduleExportSummary scheduleExportSummary,
                         String outboundProcessingDate) {
        String transformerBucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket();
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
        String now = ZonedDateTime.now(ZoneId.of("UTC")).format(EDI_DATE_TIME_FORMATTER);
        Integer unhCount = 0;
        Integer tdtCount = 0;
        Integer segmentCount = 0;
        Integer messageCount = 0;
        try {
            String tempFilename = String.format("/tmp/%s.txt", UUID.randomUUID().toString());
            String interchangeControlRefNum = edifactControlNumGenerator.getUniqueId();
            BufferedWriter bw = createFile(tempFilename, scheduleExportSummary, now, interchangeControlRefNum);
            openHDR(bw, unhCount, now, segmentCount);
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                if (addTDT(bw, deltaPortPairSchedule, tdtCount, segmentCount) == SPARK_PORT_PAIR_GROUP) {
                    closeHDR(bw, scheduleExportSummary.getLogContext().getScac(), unhCount, segmentCount);
                    messageCount++;
                    tdtCount = 0;
                    segmentCount = 0;
                    openHDR(bw, unhCount, now, segmentCount);
                }
            }
            closeHDR(bw, scheduleExportSummary.getLogContext().getScac(), unhCount, segmentCount);
            messageCount++;
            closeFile(bw, interchangeControlRefNum, messageCount);

        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("%s - Failed to create Agility file due to %s",inttraCompanyId, e));
        }
    }

    private BufferedWriter createFile(String tempFilename, ScheduleExportSummary scheduleExportSummary, String now, String interchangeControlRefNum) throws Exception  {
        BufferedWriter bw = new BufferedWriter(new FileWriter(tempFilename));
        String ediId = getEdiId(scheduleExportSummary.getLogContext().getInttraCompanyId(), scheduleExportSummary.getIntegrationProfileFormatId());
        String nowDate = now.substring(2,6);
        String nowTime = now.substring(8);
        bw.write(String.format("UNB+UNOC:2+INTTRA:ZZZ+%s:ZZZ+%s:%s+%s'", ediId, nowDate, nowTime, interchangeControlRefNum));
        return bw;
    }

    private String getEdiId(String inttraCompanyId, String integrationProfileFormatId) throws Exception {
        IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, integrationProfileFormatId);
        IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());
        return super.getEdiId(inttraCompanyId, ip);
    }

    private void openHDR(BufferedWriter bw, Integer unhCount, String now, Integer segmentCount) throws IOException {
        bw.write(String.format("UNH+%s+IFTSAI:D:99B:UN:2.0'",++unhCount));
        bw.write("BGM+TS2++18'");
        bw.write(String.format("DTM+137:%s:203", now));
        segmentCount += 3;
    }

    private Integer addTDT(BufferedWriter bw, DeltaPortPairSchedule deltaPortPairSchedule, Integer tdtCount, Integer segmentCount) throws IOException {
        String lloydsCodeStatus = "IV";
        if (deltaPortPairSchedule.getValidLloydsCode()) {
            lloydsCodeStatus = "VD";
        }
        bw.write(String.format("TDT+20+%s+++%s:172++%s+%s:146:11:%s'",
                deltaPortPairSchedule.getConveyanceReferenceNumber(),
                deltaPortPairSchedule.getScacCode(),
                lloydsCodeStatus,
                deltaPortPairSchedule.getLoadPortUnLocCode(),
                deltaPortPairSchedule.getVesselName()));
        bw.write(String.format("RFF+VON:%s'", deltaPortPairSchedule.getHashString()));
        bw.write(String.format("FTX+AAI+++%s'", deltaPortPairSchedule.getServiceName()));
        addLocation(bw, deltaPortPairSchedule.getLoadPortType(), deltaPortPairSchedule.getLoadPortUnLocCode());
        addLocationDate(bw, DEPARTURE_DATE_TYPE, deltaPortPairSchedule.getLoadPortActualDepartureIndicator(), deltaPortPairSchedule.getLoadPortDepartureDate());
        addLocation(bw, deltaPortPairSchedule.getDestinationPortType(), deltaPortPairSchedule.getDestinationPortUnLocCode());
        addLocationDate(bw, ARRIVAL_DATE_TYPE, deltaPortPairSchedule.getDestinationPortActualArrivalIndicator(), deltaPortPairSchedule.getDestinationPortArrivalDate());
        segmentCount += 7;
        return ++tdtCount;
    }

    private void addLocation(BufferedWriter bw, String portType, String unLocCode) throws IOException {
        String locQualifier = QualifierMap.getEdifactLocationQualifier(portType);
        bw.write(String.format("LOC+%s+%s:139:6'", locQualifier, unLocCode));
    }

    private void addLocationDate(BufferedWriter bw, String dateType, Boolean actualDateIndicator, String dateValue) throws IOException {
        String dateQualifier;
        if (DEPARTURE_DATE_TYPE.equalsIgnoreCase(dateType)) {
            dateQualifier = QualifierMap.getEdifactDepartureDateQualifier(actualDateIndicator);
        } else {
            dateQualifier = QualifierMap.getEdifactArrivalDateQualifier(actualDateIndicator);
        }
        String date = dateValue.replaceAll("[.: -]", "").substring(0, 12);
        bw.write(String.format("DTM+%s:%s:203'", dateQualifier, date));
    }

    private void closeHDR(BufferedWriter bw, String scac, Integer unhCount, Integer segmentCount) throws IOException {
        bw.write(String.format("NAD+CA+%s:160:86'",scac));
        segmentCount += 2;
        bw.write(String.format("UNT+%s+%s'",segmentCount, unhCount));
    }

    private void closeFile(BufferedWriter bw, String interchangeControlRefNum, Integer messageCount) throws IOException {
        bw.write(String.format("UNZ+%s+%s'",interchangeControlRefNum, messageCount));
        bw.close();
    }
}
