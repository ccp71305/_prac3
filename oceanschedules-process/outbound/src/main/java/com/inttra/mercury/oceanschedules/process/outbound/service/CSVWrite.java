package com.inttra.mercury.oceanschedules.process.outbound.service;


import com.amazonaws.services.s3.model.ObjectMetadata;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatAttribute;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.opencsv.CSVWriter;
import org.apache.commons.lang3.RandomStringUtils;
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

    private S3WorkspaceService s3WorkspaceService;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private InformationLogger informationLogger;
    private String rootworkflowId;
    private ScheduleExportSummary scheduleExportSummary;
    private String inttraCompanyId;
    private String bucketName;
    private String fileName;
    private EdifactControlNumGenerator edifactControlNumGenerator;
    private final static String MFT_ID_ATTRIBUTE = "mftId";
    private String mftId;
    private IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl;
    private IntegrationProfileServiceImpl integrationProfileServiceImpl;
    private String receiverId;
    private final static String RECEIVER_ID_ATTRIBUTE = "receiverEDIId";
    private final static String FILE_DELIVERY_PATH_ATTRIBUTE = "fileDeliveryPath";
    private final static String FILE_ARCHIVE_PATH_ATTRIBUTE = "fileArchivePath";
    private String fileDeliveryPath;
    private String fileArchivePath;
    private final static String DATE_PATTERN = "YYYYMMDD";


    @Inject
    public CSVWrite(S3WorkspaceService s3WorkspaceService,
                    OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                    InformationLogger informationLogger,
                    EdifactControlNumGenerator edifactControlNumGenerator,
                    IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                    IntegrationProfileServiceImpl integrationProfileServiceImpl) {
        this.s3WorkspaceService = s3WorkspaceService;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.informationLogger = informationLogger;
        this.edifactControlNumGenerator = edifactControlNumGenerator;
        this.integrationProfileFormatServiceImpl = integrationProfileFormatServiceImpl;
        this.integrationProfileServiceImpl = integrationProfileServiceImpl;


    }

    public void writeCSVFiles(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, ScheduleExportSummary scheduleExportSummary) {
        try {
            rootworkflowId = UUID.randomUUID().toString();
            this.scheduleExportSummary = scheduleExportSummary;
            this.inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            bucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3BridgeBucket();
            fileName = generateFileName();
            IntegrationProfileFormat ipf = getIntegrationProfileFormatById(inttraCompanyId, scheduleExportSummary.getIntegrationProfileFormatId());
            receiverId = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, RECEIVER_ID_ATTRIBUTE);
            fileDeliveryPath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_DELIVERY_PATH_ATTRIBUTE);
            fileArchivePath = getIntegrationProfileFormatAttribute(inttraCompanyId, ipf, FILE_ARCHIVE_PATH_ATTRIBUTE);
            IntegrationProfile ip = getIntegrationProfileById(inttraCompanyId, ipf.getIntegrationProfileId().toString());
            mftId = getMftId(inttraCompanyId, ip);
            fileDeliveryPath = replacePattern(fileDeliveryPath, MFT_ID_ATTRIBUTE, mftId);
            fileArchivePath = replacePattern(fileArchivePath, MFT_ID_ATTRIBUTE, mftId);
            fileArchivePath = replacePattern(fileArchivePath, DATE_PATTERN, generateDate(DATE_PATTERN));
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
            ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
            String date = DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime);
            String[] headers = new String[]{"Sender_ID", "Receiver_ID", "Message_Version", "Message_Function_Type", "Message_ID", "Message_Date", "Total_Number_Of_Records"};
            writer.writeNext(headers);
            String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};
            writer.writeNext(sqlCommand);
            String deltaFlag = sparkPortPairScheduleGroupList.get(0).get(0).get(0).getDeltaFlag();
            String messageFunctionType = !Strings.isNullOrEmpty(deltaFlag) ? "DELTA" : "REISSUE";
            int count = getCount(sparkPortPairScheduleGroupList);
            String[] dataRow = new String[]{"INTTRA", receiverId, "1.0", messageFunctionType, generateControlNumber(), date, String.valueOf(count)};
            writer.writeNext(dataRow);
            writer.close();
            writeToS3(filepath, "1");
        } catch (Exception ex) {
            ex.printStackTrace();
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
            String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};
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
            ex.printStackTrace();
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
            String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};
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
            ex.printStackTrace();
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
            String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};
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
            ex.printStackTrace();
        }
    }

    private ObjectMetadata createMetaData() {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.addUserMetadata("parentworkflowid", rootworkflowId);
        metadata.addUserMetadata("rootworkflowid", rootworkflowId);
        metadata.addUserMetadata("workflowid", UUID.randomUUID().toString());
        metadata.addUserMetadata("outboundintegrationprofileformatid", scheduleExportSummary.getIntegrationProfileFormatId());
        return metadata;
    }

    private String generateControlNumber() {
        return edifactControlNumGenerator.getUniqueId();
    }

    private String generateRandomNumber() {
        return RandomStringUtils.randomNumeric(10);
    }

    private String generateDate(String DATE_FORMAT) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String date = DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime);
        return date;
    }

    private String generateFileName() {
        String randomNumberFirst = generateRandomNumber();
        String randomNumberSecond = generateRandomNumber();
        String DATE_FORMAT = "yyyyMMddHHmmss";
        String date = generateDate(DATE_FORMAT);
        String fileName = randomNumberFirst + "_" + randomNumberSecond + "_" + date + ".csv";
        return fileName;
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

    private int getCount(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        int count = 0;
        int size = sparkPortPairScheduleGroupList.size();
        if (size > 1) {
            count = (size - 1) * 999;
        }
        List<List<DeltaPortPairSchedule>> deltaList = sparkPortPairScheduleGroupList.get(size - 1);
        for (List<DeltaPortPairSchedule> deltaPortPairScheduleList : deltaList) {
            count += deltaPortPairScheduleList.size();
        }
        return count;
    }

    private IntegrationProfileFormat getIntegrationProfileFormatById(String inttraCompanyId, String integrationProfileFormatId) throws Exception {
        IntegrationProfileFormat ipf = integrationProfileFormatServiceImpl.getIntegrationProfileFormat(integrationProfileFormatId);
        if (ipf == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile Format Id %s", inttraCompanyId, integrationProfileFormatId));
        }
        return ipf;
    }

    private IntegrationProfile getIntegrationProfileById(String inttraCompanyId, String integrationProfileId) throws Exception {
        IntegrationProfile ip = integrationProfileServiceImpl.getIntegrationProfileById(integrationProfileId);
        if (ip == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile %s", inttraCompanyId, integrationProfileId));
        }
        return ip;
    }

    private String getMftId(String inttraCompanyId, IntegrationProfile ip) throws Exception {
        List<IntegrationProfileAttribute> ipAttributes = ip.getIntegrationProfileAttributes();
        if (ipAttributes == null || ipAttributes.size() == 0) {
            throw new Exception(String.format("%s - MFT ID Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, ip.getIntegrationProfileId()));
        }
        for (IntegrationProfileAttribute ipAttribute : ipAttributes) {
            if (MFT_ID_ATTRIBUTE.equalsIgnoreCase(ipAttribute.getCode()) && !Strings.isNullOrEmpty(ipAttribute.getValue())) {
                return ipAttribute.getValue();
            }
        }
        throw new Exception(String.format("%s - MFT ID Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, ip.getIntegrationProfileId()));
    }

    private String getIntegrationProfileFormatAttribute(String inttraCompanyId, IntegrationProfileFormat ipf, String attribute) throws Exception {
        List<IntegrationProfileFormatAttribute> ipfAttributes = ipf.getIntegrationProfileFormatAttributes();
        if (ipfAttributes == null || ipfAttributes.size() == 0) {
            throw new Exception(String.format("%s - %s Attribute cannot be found for Integration Profile Format ID %s", inttraCompanyId, attribute, ipf.getIntegrationProfileFormatId()));
        }
        for (IntegrationProfileFormatAttribute ipfAttribute : ipfAttributes) {
            if (attribute.equalsIgnoreCase(ipfAttribute.getCode()) && !Strings.isNullOrEmpty(ipfAttribute.getValue())) {
                return ipfAttribute.getValue();
            }
        }
        throw new Exception(String.format("%s - %s Attribute cannot be found for Integration Profile Format ID %s", inttraCompanyId, attribute, ipf.getIntegrationProfileFormatId()));
    }

    private String replacePattern(String value, String pattern, String replacement) {
        String token = "[" + pattern + "]";
        return value.replace(token, replacement);
    }
}
