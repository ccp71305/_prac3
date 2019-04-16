package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.common.base.Strings;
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
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import com.inttra.mercury.oceanschedules.process.outbound.service.QualifierMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.spark.api.java.JavaRDD;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class ExportAdapterForAgility extends ExportAdapter implements Serializable {
    private final static int ZIP_BUFFER = 4096;

    @Inject
    public ExportAdapterForAgility(IntegrationProfileServiceImpl integrationProfileServiceImpl,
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
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String aliasOrScac = scheduleExportSummary.getLogContext().getAliasOrScac();
        String integrationProfileFormatId = scheduleExportSummary.getIntegrationProfileFormatId();
        String now = ZonedDateTime.now(ZoneId.of("UTC")).format(EDI_DATE_TIME_FORMATTER);
        if (now.endsWith("0000")) {
            now = now.replaceAll("0$","1");
        }
        AtomicInteger segmentCount = new AtomicInteger(0);
        AtomicInteger messageCount = new AtomicInteger(0);
        int unhCount = 0;
        int tdtCount = 0;
        Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
        try {
            IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, integrationProfileFormatId);
            IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());

            String tempFilename = createTempFileName(inttraCompanyId, aliasOrScac, ipf, ip);
            informationLogger.addInfoLog(String.format("%s - Writing to temp file: %s", inttraCompanyId, tempFilename));
            String interchangeControlRefNum = edifactControlNumGenerator.getUniqueId();
            try (BufferedWriter bw = createFile(tempFilename, inttraCompanyId, ipf, now, interchangeControlRefNum)) {
                informationLogger.addInfoLog(String.format("%s - Opened file  %s", inttraCompanyId, tempFilename));
                startMessage(bw, now, ++unhCount, segmentCount);
                while (iterator.hasNext()) {
                    addTDT(bw, iterator.next(), segmentCount);
                    if (++tdtCount == SPARK_PORT_PAIR_GROUP) {
                        endMessage(bw, aliasOrScac, unhCount, segmentCount, messageCount);
                        informationLogger.addInfoLog(String.format("%s - Writing new UNH to file  %s", inttraCompanyId, tempFilename));
                        tdtCount = 0;
                        segmentCount.set(0);
                        startMessage(bw, now, ++unhCount, segmentCount);
                    }
                }
                endMessage(bw, aliasOrScac, unhCount, segmentCount, messageCount);
                endInterchange(bw, interchangeControlRefNum, messageCount);
            }
            informationLogger.addInfoLog(String.format("%s - Closed file  %s", inttraCompanyId, tempFilename));
            File tempFile = new File(tempFilename);
            writeToS3(tempFile, inttraCompanyId, aliasOrScac, ip, ipf, scheduleExportSummary);
            if (tempFile.exists()) {
                tempFile.delete();
                informationLogger.addInfoLog(String.format("%s - Successfully deleted temp file: %s", inttraCompanyId, tempFile.getAbsolutePath()));
            }

        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("%s - Failed to create Agility file due to %s",inttraCompanyId, ExceptionUtils.getStackTrace(e)));
        }
    }

    private String createTempFileName(String inttraCompanyId, String aliasOrScac, IntegrationProfileFormat integrationProfileFormat, IntegrationProfile integrationProfile) throws Exception {
        String filePattern = getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, FILE_NAME_PATTERN_ATTRIBUTE);
        String fileName = patternResolver(filePattern, inttraCompanyId, aliasOrScac, integrationProfileFormat, integrationProfile);
        String fileExtension =  getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, FILE_SUFFIX);
        if (Strings.isNullOrEmpty(fileExtension)) {
            return fileName;
        }
        return "/tmp/" + fileName + "." + fileExtension;
    }

    private BufferedWriter createFile(String tempFilename, String inttraCompanyId,  IntegrationProfileFormat integrationProfileFormat, String now, String interchangeControlRefNum) throws Exception  {
        BufferedWriter bw = new BufferedWriter(new FileWriter(tempFilename));
        String customerEdiId = getEdiId(inttraCompanyId, integrationProfileFormat);
        String inttraEdiId = getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, SENDER_ID_ATTRIBUTE);
        String nowDate = now.substring(2,8);
        String nowTime = now.substring(8);
        bw.write(String.format("UNB+UNOC:2+%s:ZZZ+%s:ZZZ+%s:%s+%s'", inttraEdiId, customerEdiId, nowDate, nowTime, interchangeControlRefNum));
        return bw;
    }

    private String escapeEDICharacters(String input) {
        if (input == null ) {
            return "";
        } else {
            return input.replaceAll("'", "\\?'")
                    .replaceAll("\\+", "\\?\\+")
                    .replaceAll(":", "\\?:");
        }
    }

    private void startMessage(BufferedWriter bw, String now, int unhCount, AtomicInteger segmentCount) throws IOException {
        bw.write(String.format("UNH+%s+IFTSAI:D:99B:UN:2.0'", unhCount));
        bw.write("BGM+TS2++18'");
        bw.write(String.format("DTM+137:%s:203'", now));
        segmentCount.addAndGet(3);
    }

    private void addTDT(BufferedWriter bw, DeltaPortPairSchedule deltaPortPairSchedule, AtomicInteger segmentCount) throws IOException {
        String lloydsCodeStatus = "IV";
        if (deltaPortPairSchedule.getValidLloydsCode()) {
            lloydsCodeStatus = "VD";
        }
        bw.write(String.format("TDT+20+%s+++%s:172++%s+%s:146:11:%s'",
                escapeEDICharacters(deltaPortPairSchedule.getVoyageNumber()),
                escapeEDICharacters(deltaPortPairSchedule.getScacCode()),
                lloydsCodeStatus,
                escapeEDICharacters(deltaPortPairSchedule.getLloydsNumber()),
                escapeEDICharacters(deltaPortPairSchedule.getVesselName())));
        bw.write(String.format("RFF+VON:%s'", escapeEDICharacters(deltaPortPairSchedule.getHashString())));
        bw.write(String.format("FTX+AAI+++%s'", escapeEDICharacters(deltaPortPairSchedule.getServiceName())));
        addLocation(bw, deltaPortPairSchedule.getLoadPortType(), deltaPortPairSchedule.getLoadPortUnLocCode());
        addLocationDate(bw, DEPARTURE_DATE_TYPE, deltaPortPairSchedule.getLoadPortActualDepartureIndicator(), deltaPortPairSchedule.getLoadPortDepartureDate());
        addLocation(bw, deltaPortPairSchedule.getDestinationPortType(), deltaPortPairSchedule.getDestinationPortUnLocCode());
        addLocationDate(bw, ARRIVAL_DATE_TYPE, deltaPortPairSchedule.getDestinationPortActualArrivalIndicator(), deltaPortPairSchedule.getDestinationPortArrivalDate());
        segmentCount.addAndGet(7);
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

    private void endMessage(BufferedWriter bw, String scac, Integer unhCount, AtomicInteger segmentCount, AtomicInteger messageCount) throws IOException {
        bw.write(String.format("NAD+CA+%s:160:86'",scac));
        bw.write(String.format("UNT+%s+%s'",segmentCount.addAndGet(2), unhCount));
        messageCount.incrementAndGet();
    }

    private void endInterchange(BufferedWriter bw, String interchangeControlRefNum, AtomicInteger messageCount) throws IOException {
        bw.write(String.format("UNZ+%s+%s'", messageCount.get(), interchangeControlRefNum));
    }

    private void writeToS3(File tempFile,
                           String inttraCompanyId,
                           String aliasOrScac,
                           IntegrationProfile ip,
                           IntegrationProfileFormat ipf,
                           ScheduleExportSummary scheduleExportSummary) throws Exception {
        File sourceFile;
        String zipFlag = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, ZIP_COMPRESSION);
        if ("true".equalsIgnoreCase(zipFlag)) {
            sourceFile = createZipFile(inttraCompanyId, tempFile);
            if (sourceFile == null) {
                informationLogger.addErrorLog(String.format("%s - ZIP File was not created", inttraCompanyId));
                return;
            }
        } else {
            sourceFile = tempFile;
        }

        ObjectMetadata metadata = createMetaData(scheduleExportSummary);
        String fileDeliveryPathPattern = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_DELIVERY_PATH_ATTRIBUTE);
        String fileArchivePathPattern = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_ARCHIVE_PATH_ATTRIBUTE);

        String deliveryPath = patternResolver(fileDeliveryPathPattern, inttraCompanyId, aliasOrScac, ipf, ip);
        deliveryPath = validatePath(deliveryPath);
        String archivePath = patternResolver(fileArchivePathPattern, inttraCompanyId, aliasOrScac, ipf, ip);
        archivePath = validatePath(archivePath);

        String bridgeBucket = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3BridgeBucket();
        String bridgeTarget = deliveryPath + sourceFile.getName();
        s3WorkspaceService.multiPartUpload(bridgeBucket, bridgeTarget, sourceFile, metadata);
        informationLogger.addInfoLog(String.format("%s - Upload file to s3: %s", inttraCompanyId, bridgeTarget));

        String archiveBridgeTarget = archivePath + sourceFile.getName();
        s3WorkspaceService.copyObject(bridgeBucket, bridgeTarget, bridgeBucket, archiveBridgeTarget);
        informationLogger.addInfoLog(String.format("%s - Copied file to s3: %s", inttraCompanyId, archiveBridgeTarget));

        sourceFile.delete();
        informationLogger.addInfoLog(String.format("%s - Successfully deleted temp file: %s", inttraCompanyId, sourceFile.getAbsolutePath()));
    }

    private File createZipFile(String inttraCompanyId, File inputFile) throws Exception {
        String inputFilename = inputFile.getName();
        if (!inputFile.exists()) {
            informationLogger.addErrorLog(String.format("%s - temporary file '%s' could not be found!", inttraCompanyId, inputFile.getAbsolutePath()));
            return null;
        }

        byte[] buffer = new byte[ZIP_BUFFER];
        String zipFileName =  FilenameUtils.removeExtension(inputFilename) + ".zip";
        informationLogger.addInfoLog(String.format("%s - Creating zip file %s", inttraCompanyId, zipFileName));
        try (FileOutputStream outputStream = new FileOutputStream(zipFileName);
             ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream);
             FileInputStream inputStream = new FileInputStream(inputFile)) {
            ZipEntry ze = new ZipEntry(inputFilename);
            zipOutputStream.putNextEntry(ze);
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                zipOutputStream.write(buffer, 0, len);
            }
        } catch(IOException ex){
            informationLogger.addErrorLog(String.format("%s - Could not create zip file %s duw to %s", inttraCompanyId, zipFileName, ex));
            throw ex;
        }
        return new File(zipFileName);
    }

}
