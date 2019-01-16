package com.inttra.mercury.oceanschedules.process.outbound.service;


import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapter;
import com.opencsv.CSVWriter;
import org.apache.parquet.Strings;

import java.io.File;
import java.io.FileWriter;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Singleton
public class CSVWrite implements Serializable {

    private final static String RECEIVER_ID_ATTRIBUTE = "receiverEDIId";
    private final static String FILE_DELIVERY_PATH_ATTRIBUTE = "fileDeliveryPath";
    private final static String FILE_ARCHIVE_PATH_ATTRIBUTE = "fileArchivePath";
    private final static String DATE_PATTERN = "YYYYMMDD";
    private final static String MFT_ID_ATTRIBUTE = "mftId";
    private final static String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};


    private S3WorkspaceService s3WorkspaceService;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private InformationLogger informationLogger;
    private String rootworkflowId;
    private ScheduleExportSummary scheduleExportSummary;
    private String inttraCompanyId;
    private String bucketName;
    private String fileName;
    private String mftId;
    private String receiverId;
    private String fileDeliveryPath;
    private String fileArchivePath;
    private ExportAdapter exportAdapter;


    @Inject
    public CSVWrite(S3WorkspaceService s3WorkspaceService,
                    OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                    InformationLogger informationLogger,
                    ExportAdapter exportAdapter) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.informationLogger = informationLogger;
        this.exportAdapter = exportAdapter;
    }

    public void writeCSVFiles(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, ScheduleExportSummary scheduleExportSummary) {
        try {
            rootworkflowId = UUID.randomUUID().toString();
            this.scheduleExportSummary = scheduleExportSummary;
            this.inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            bucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3BridgeBucket();
            fileName = generateFileName();
            setFileDetails();
            generateFirstCSVFile(sparkPortPairScheduleGroupList);
            generateSecondCSVFile(sparkPortPairScheduleGroupList);
            generateThirdCSVFile(sparkPortPairScheduleGroupList);
            generateFourthCSVFile(sparkPortPairScheduleGroupList);
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - CSV Write Failure due to %s", inttraCompanyId, ex));
        }
    }

    private void generateFirstCSVFile(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        try {
            String filepath = "/tmp/" + UUID.randomUUID().toString() + ".csv";
            FileWriter sw = new FileWriter(new File(filepath));
            CSVWriter writer = new CSVWriter(sw);
            String DATE_FORMAT = "yyyyMMddHH:mm";
            String date = exportAdapter.generateDate(DATE_FORMAT);
            String[] headers = new String[]{"Sender_ID", "Receiver_ID", "Message_Version", "Message_Function_Type", "Message_ID", "Message_Date", "Total_Number_Of_Records"};
            writer.writeNext(headers);
            writer.writeNext(sqlCommand);
            String deltaFlag = sparkPortPairScheduleGroupList.get(0).get(0).get(0).getDeltaFlag();
            String messageFunctionType = !Strings.isNullOrEmpty(deltaFlag) ? "DELTA" : "REISSUE";
            int count = exportAdapter.getCount(sparkPortPairScheduleGroupList);
            String[] dataRow = new String[]{"INTTRA", receiverId, "1.0", messageFunctionType, exportAdapter.generateControlNumber(), date, String.valueOf(count)};
            writer.writeNext(dataRow);
            writer.close();
            writeToS3(filepath, "1");
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - CSV Write Failure for file index 1 due to %s", inttraCompanyId, ex));
        }

    }

    private void generateSecondCSVFile(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        try {
            String filepath = "/tmp/" + UUID.randomUUID().toString() + ".csv";
            FileWriter sw = new FileWriter(new File(filepath));
            CSVWriter writer = new CSVWriter(sw);
            writer.writeNext(new String[]{"VESSEL"});
            String[] headers = new String[]{"VESSEL_GID", "VESSEL_XID", "Message_Version", "VESSEL_NAME", "IMO_NUMBER", "IS_IN_SERVICE", "DOMAIN_NAME"};
            writer.writeNext(headers);
            writer.writeNext(sqlCommand);
            List<String[]> dataRows = new ArrayList<>();
            for (List<List<DeltaPortPairSchedule>> deltaPortPairScheduleList : sparkPortPairScheduleGroupList) {
                for (List<DeltaPortPairSchedule> deltaPortPairSchedules : deltaPortPairScheduleList) {
                    for (DeltaPortPairSchedule deltaPortPairSchedule : deltaPortPairSchedules) {
                        String lloydsNumber = deltaPortPairSchedule.getLloydsNumber();
                        dataRows.add(new String[]{"OTME." + lloydsNumber, lloydsNumber, deltaPortPairSchedule.getVesselName(), lloydsNumber, "Y", "OTME"});
                    }
                }
            }
            writer.writeAll(dataRows);
            writer.close();
            writeToS3(filepath, "2");
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - CSV Write Failure for file index 2 due to %s", inttraCompanyId, ex));
        }
    }

    private void generateThirdCSVFile(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        try {
            String filepath = "/tmp/" + UUID.randomUUID().toString() + ".csv";
            FileWriter sw = new FileWriter(new File(filepath));
            CSVWriter writer = new CSVWriter(sw);
            writer.writeNext(new String[]{"VOYAGE"});
            String[] headers = new String[]{"VOYAGE_GID", "VOYAGE_XID", "SERVPROV_GID", "VOYAGE_SERVICE_TYPE_GID", "VESSEL_GID", "VOYAGE_NAME", "DEP_DATE", "DATA_SOURCE_PARTITION_KEY", "DOMAIN_NAME"};
            writer.writeNext(headers);
            writer.writeNext(sqlCommand);
            String DATE_FORMAT = "yyyyMMddHHmmss";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DATE_FORMAT);
            List<String[]> dataRows = new ArrayList<>();
            for (List<List<DeltaPortPairSchedule>> deltaPortPairScheduleList : sparkPortPairScheduleGroupList) {
                for (List<DeltaPortPairSchedule> deltaPortPairSchedules : deltaPortPairScheduleList) {
                    for (DeltaPortPairSchedule deltaPortPairSchedule : deltaPortPairSchedules) {
                        Date loadPortDeparutureDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(deltaPortPairSchedule.getLoadPortDepartureDate());
                        String date = simpleDateFormat.format(loadPortDeparutureDate);
                        dataRows.add(new String[]{"OTME." + String.valueOf(deltaPortPairSchedule.getShortenedScheduleId()), String.valueOf(deltaPortPairSchedule.getShortenedScheduleId()),
                                "OTME." + deltaPortPairSchedule.getScacCode(), "OTME.OCEAN_CONTAINER", "OTME." + deltaPortPairSchedule.getLloydsNumber(),
                                deltaPortPairSchedule.getVoyageNumber(), date, "1", "OTME"});
                    }
                }
            }
            writer.writeAll(dataRows);
            writer.close();
            writeToS3(filepath, "3");
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - CSV Write Failure for file index 3 due to %s", inttraCompanyId, ex));
        }
    }

    private void generateFourthCSVFile(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        try {
            String filepath = "/tmp/" + UUID.randomUUID().toString() + ".csv";
            FileWriter sw = new FileWriter(new File(filepath));
            CSVWriter writer = new CSVWriter(sw);
            writer.writeNext(new String[]{"VOYLOC"});
            String[] headers = new String[]{"VOYAGE_GID", "SEQ_NO", "LOCATION_GID", "D_OR_A", "D_OR_A_DATE", "DATA_SOURCE_PARTITION_KEY", "DOMAIN_NAME"};
            writer.writeNext(headers);
            writer.writeNext(sqlCommand);
            String DATE_FORMAT = "yyyyMMddHHmmss";
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DATE_FORMAT);
            List<String[]> dataRows = new ArrayList<>();
            for (List<List<DeltaPortPairSchedule>> deltaPortPairScheduleList : sparkPortPairScheduleGroupList) {
                for (List<DeltaPortPairSchedule> deltaPortPairSchedules : deltaPortPairScheduleList) {
                    for (DeltaPortPairSchedule deltaPortPairSchedule : deltaPortPairSchedules) {
                        Date loadPortDepartureDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(deltaPortPairSchedule.getLoadPortDepartureDate());
                        Date destinationPortArrivalDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(deltaPortPairSchedule.getDestinationPortArrivalDate());
                        String loadPortDate = simpleDateFormat.format(loadPortDepartureDate);
                        String destinationPortDate = simpleDateFormat.format(destinationPortArrivalDate);
                        dataRows.add(new String[]{"OTME." + String.valueOf(deltaPortPairSchedule.getShortenedScheduleId()), "1", "OTME." + deltaPortPairSchedule.getLoadPortUnLocCode(),
                                "D", loadPortDate, "1", "OTME"});
                        dataRows.add(new String[]{"OTME." + String.valueOf(deltaPortPairSchedule.getShortenedScheduleId()), "2", "OTME." + deltaPortPairSchedule.getDestinationPortUnLocCode(),
                                "A", destinationPortDate, "1", "OTME"});
                    }
                }
            }
            writer.writeAll(dataRows);
            writer.close();
            writeToS3(filepath, "4");
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - CSV Write Failure for file index 4 due to %s", inttraCompanyId, ex));
        }
    }

    private String generateFileName() {
        String randomNumberFirst = exportAdapter.generateRandomNumber();
        String randomNumberSecond = exportAdapter.generateRandomNumber();
        String DATE_FORMAT = "yyyyMMddHHmmss";
        String date = exportAdapter.generateDate(DATE_FORMAT);
        String fileName = randomNumberFirst + "_" + randomNumberSecond + "_" + date + ".csv";
        return fileName;
    }

    private void writeToS3(String filepath, String fileIndex) {
        File file = new File(filepath);
        ObjectMetadata metadata = exportAdapter.createMetaData(rootworkflowId, scheduleExportSummary);
        String sourceFileName = fileDeliveryPath + fileIndex + "." + fileName;
        String targetFileName = fileArchivePath + fileIndex + "." + fileName;
        s3WorkspaceService.putObject(bucketName, sourceFileName, file, metadata);
        s3WorkspaceService.copyObject(bucketName, sourceFileName, bucketName, targetFileName);
        informationLogger.addInfoLog(String.format("%s - File Written to S3 with file index %s", inttraCompanyId, fileIndex));
        if (file.delete()) {
            informationLogger.addInfoLog(String.format("%s - Successfully deleted temp file for file index %s", inttraCompanyId, fileIndex));
        } else {
            informationLogger.addWarnLog(String.format("%s - Failed to delete temp file for file index %s", inttraCompanyId, fileIndex));
        }
    }

    private void setFileDetails() throws Exception {
        IntegrationProfileFormat ipf = exportAdapter.getIntegrationProfileFormatById(inttraCompanyId, scheduleExportSummary.getIntegrationProfileFormatId());
        receiverId = exportAdapter.getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, RECEIVER_ID_ATTRIBUTE);
        fileDeliveryPath = exportAdapter.getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_DELIVERY_PATH_ATTRIBUTE);
        fileArchivePath = exportAdapter.getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_ARCHIVE_PATH_ATTRIBUTE);
        IntegrationProfile ip = exportAdapter.getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());
        mftId = exportAdapter.getMftId(inttraCompanyId, ip);
        fileDeliveryPath = exportAdapter.replacePattern(fileDeliveryPath, MFT_ID_ATTRIBUTE, mftId);
        fileArchivePath = exportAdapter.replacePattern(fileArchivePath, MFT_ID_ATTRIBUTE, mftId);
        fileArchivePath = exportAdapter.replacePattern(fileArchivePath, DATE_PATTERN, exportAdapter.generateDate(DATE_PATTERN));
    }
}
