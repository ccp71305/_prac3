package com.inttra.mercury.oceanschedules.process.outbound.service.adapters.glv;

import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapter;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.TokenResolver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.spark.api.java.JavaRDD;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class ExportAdapterForGLV extends ExportAdapter implements Serializable {
    private final static int ZIP_BUFFER = 4096;
    private final static int ROW_LIMIT = 100000000;
    private final static String INTTRA_COMPANY_ID_IDENTIFIER = "inttraCompanyId";
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Inject
    public ExportAdapterForGLV(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                               IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                               InformationLogger informationLogger,
                               OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                               S3WorkspaceService s3WorkspaceService,
                               SQSClient sqsClient,
                               EdifactControlNumGenerator edifactControlNumGenerator,
                               TokenResolver tokenResolver,
                               NetworkParticipantServiceImpl networkParticipantServiceImpl) {
        super(integrationProfileServiceImpl, integrationProfileFormatServiceImpl,
                informationLogger, oceanSchedulesOutboundProcessorConfiguration, s3WorkspaceService,
                sqsClient, edifactControlNumGenerator, tokenResolver);
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
    }


    @Override
    public void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                         ScheduleExportSummary scheduleExportSummary,
                         String outboundProcessingDate) {
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String aliasOrScac = scheduleExportSummary.getLogContext().getAliasOrScac();
        String integrationProfileFormatId = scheduleExportSummary.getIntegrationProfileFormatId();
        Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
        String carrierInttraCompanyId = getCarrierInttraCompanyId(scheduleExportSummary.getLogContext().getScac());
        try {
            int rowCount = 0;
            int fileCnt = 1;
            IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, integrationProfileFormatId);
            IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());
            GLVCsvFile csvFile = createCSVFile(carrierInttraCompanyId, inttraCompanyId, aliasOrScac, ipf, ip, fileCnt);
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                if (++rowCount > ROW_LIMIT) {
                    closeCSVFile(csvFile, inttraCompanyId, aliasOrScac, ipf, ip, scheduleExportSummary);
                    csvFile = createCSVFile(carrierInttraCompanyId, inttraCompanyId, aliasOrScac, ipf, ip, ++fileCnt);
                    rowCount = 1;
                }
                csvFile.write(deltaPortPairSchedule);
            }
            closeCSVFile(csvFile, inttraCompanyId, aliasOrScac, ipf, ip, scheduleExportSummary);

        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("%s - Failed to create Partner Integrator file due to %s",inttraCompanyId, ExceptionUtils.getStackTrace(e)));
        }
    }

    private String getCarrierInttraCompanyId(String scacCode) {
        Optional<NetworkParticipant> networkParticipantScacOptional = networkParticipantServiceImpl.getByScacCode(scacCode);
        if (networkParticipantScacOptional.isPresent()) {
            List<Identifier> ids = networkParticipantScacOptional.get().getIdentifier();
            return ids.stream().filter(identifier -> INTTRA_COMPANY_ID_IDENTIFIER.equalsIgnoreCase(identifier.getType())).findFirst().orElse(new Identifier()).getValue();
        }
        return null;
    }

    private GLVCsvFile createCSVFile(String carrierInttraCompanyId, String inttraCompanyId, String aliasOrScac, IntegrationProfileFormat integrationProfileFormat, IntegrationProfile integrationProfile, int fileCnt) throws Exception {
        String tempFileName = createTempFileName(inttraCompanyId, aliasOrScac, integrationProfileFormat, integrationProfile, fileCnt);
        informationLogger.addInfoLog(String.format("%s - Writing to temp CSV file: %s", inttraCompanyId, tempFileName));
        return new GLVCsvFile(tempFileName, carrierInttraCompanyId);
    }

    private String createTempFileName(String inttraCompanyId, String aliasOrScac, IntegrationProfileFormat integrationProfileFormat, IntegrationProfile integrationProfile, int fileCnt) throws Exception {
        String filePattern = getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, FILE_NAME_PATTERN_ATTRIBUTE);
        String fileName = patternResolver(filePattern, inttraCompanyId, aliasOrScac, integrationProfileFormat, integrationProfile);
        String fileExtension =  getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, FILE_SUFFIX);
        if (Strings.isNullOrEmpty(fileExtension)) {
            return fileName;
        }
        return "/tmp/" + fileName + "_" + fileCnt + "." + fileExtension;
    }

    private void closeCSVFile(GLVCsvFile csvFile,
                              String inttraCompanyId,
                              String aliasOrScac,
                              IntegrationProfileFormat ipf,
                              IntegrationProfile ip,
                              ScheduleExportSummary scheduleExportSummary) throws Exception {
        csvFile.close();
        File sourceFile;
        String zipFlag = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, ZIP_COMPRESSION);
        if ("true".equalsIgnoreCase(zipFlag)) {
            sourceFile = createZipFile(inttraCompanyId, new File(csvFile.getCsvFileName()));
            if (sourceFile == null) {
                informationLogger.addErrorLog(String.format("%s - ZIP File was not created", inttraCompanyId));
                return;
            }
        } else {
            sourceFile = new File(csvFile.getCsvFileName());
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
