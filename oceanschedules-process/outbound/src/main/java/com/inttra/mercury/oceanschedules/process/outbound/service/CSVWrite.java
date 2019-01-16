package com.inttra.mercury.oceanschedules.process.outbound.service;


import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.opencsv.CSVWriter;
import org.apache.parquet.Strings;

import java.io.File;
import java.io.FileWriter;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Singleton
public class CSVWrite implements Serializable {

    private final static String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};


    private S3WorkspaceService s3WorkspaceService;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private InformationLogger informationLogger;
    private String rootworkflowId;
    private ScheduleExportSummary scheduleExportSummary;
    private String inttraCompanyId;
    private String bucketName;
    private String fileName;
    private String receiverId;
    private String fileDeliveryPath;
    private String fileArchivePath;
    private int count;
    private String controlNumber;


    @Inject
    public CSVWrite(S3WorkspaceService s3WorkspaceService,
                    OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                    InformationLogger informationLogger) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.informationLogger = informationLogger;
    }

    public void writeCSVFiles(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                              ScheduleExportSummary scheduleExportSummary,
                              String receiverId,
                              String fileDeliveryPath,
                              String fileArchivePath,
                              String fileName,
                              int count,
                              String controlNumber,
                              String rootworkflowId) {
        try {
            this.rootworkflowId = rootworkflowId;
            this.scheduleExportSummary = scheduleExportSummary;
            this.inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            bucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3BridgeBucket();
            this.fileName = fileName;
            this.receiverId = receiverId;
            this.fileDeliveryPath = fileDeliveryPath;
            this.fileArchivePath = fileArchivePath;
            this.count = count;
            this.controlNumber = controlNumber;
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
            String date = generateDate(DATE_FORMAT);
            String[] headers = new String[]{"Sender_ID", "Receiver_ID", "Message_Version", "Message_Function_Type", "Message_ID", "Message_Date", "Total_Number_Of_Records"};
            writer.writeNext(headers);
            writer.writeNext(sqlCommand);
            String deltaFlag = sparkPortPairScheduleGroupList.get(0).get(0).get(0).getDeltaFlag();
            String messageFunctionType = !Strings.isNullOrEmpty(deltaFlag) ? "DELTA" : "REISSUE";
            String[] dataRow = new String[]{"INTTRA", receiverId, "1.0", messageFunctionType, controlNumber, date, String.valueOf(count)};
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

    private void writeToS3(String filepath, String fileIndex) {
        File file = new File(filepath);
        ObjectMetadata metadata = createMetaData();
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

    private String generateDate(String DATE_FORMAT) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String date = DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime);
        return date;
    }

    private ObjectMetadata createMetaData() {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.addUserMetadata("parentworkflowid", rootworkflowId);
        metadata.addUserMetadata("rootworkflowid", rootworkflowId);
        metadata.addUserMetadata("workflowid", UUID.randomUUID().toString());
        metadata.addUserMetadata("outboundintegrationprofileformatid", scheduleExportSummary.getIntegrationProfileFormatId());
        return metadata;
    }
}
