package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.model.S3UploadObject;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.spark.api.java.JavaRDD;

import java.io.File;
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public abstract class ExportAdapter implements Serializable {
    protected final static String BACK_SLASH = "/";
    protected final static int SPARK_PORT_PAIR_GROUP = 999;
    protected final static String EDI_DATE_TIME_FORMAT = "yyyyMMddHHmm";
    protected final static DateTimeFormatter EDI_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(EDI_DATE_TIME_FORMAT);
    protected final static String DEPARTURE_DATE_TYPE = "departureDate";
    protected final static String ARRIVAL_DATE_TYPE = "arrivalDate";
    protected final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    protected final static String TARGET_ID = "targetId";
    protected final static String CONTEXT_CODE = "contextCode";
    protected final static String PUBLISH_SCHEDULE = "publishSchedule";
    protected final static String TARGET_TYPE = "targetType";
    protected final static String INTEGRATION_PROFILE_FORMAT = "IntegrationProfileFormat";
    protected final static String SCAC = "fileNameToken.scac";
    protected final static String KEY_DELIMITER = "_";
    protected final static String MFT_ID_ATTRIBUTE = "mftId";
    protected final static String RECEIVER_ID_ATTRIBUTE = "receiverEDIId";
    protected final static String FILE_DELIVERY_PATH_ATTRIBUTE = "fileDeliveryPath";
    protected final static String FILE_ARCHIVE_PATH_ATTRIBUTE = "fileArchivePath";
    protected final static String FILE_NAME_PATTERN_ATTRIBUTE = "fileNamePattern";
    protected final static String SENDER_ID_ATTRIBUTE = "senderEDIId";
    protected final static String FILE_SUFFIX = "fileNameSuffix";
    protected final static String ZIP_COMPRESSION = "zipCompression";
    protected final static String TP_CODE_ATTRIBUTE = "inttraTPId";

    protected final IntegrationProfileServiceImpl integrationProfileServiceImpl;
    protected final IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl;
    protected final InformationLogger informationLogger;
    protected final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    protected final S3WorkspaceService s3WorkspaceService;
    protected final SQSClient sqsClient;
    protected final EdifactControlNumGenerator edifactControlNumGenerator;
    private final TokenResolver tokenResolver;

    public ExportAdapter(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                         IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                         InformationLogger informationLogger,
                         OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         S3WorkspaceService s3WorkspaceService,
                         SQSClient sqsClient,
                         EdifactControlNumGenerator edifactControlNumGenerator,
                         TokenResolver tokenResolver) {
        this.integrationProfileServiceImpl = integrationProfileServiceImpl;
        this.integrationProfileFormatServiceImpl = integrationProfileFormatServiceImpl;
        this.informationLogger = informationLogger;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.s3WorkspaceService = s3WorkspaceService;
        this.sqsClient = sqsClient;
        this.edifactControlNumGenerator = edifactControlNumGenerator;
        this.tokenResolver = tokenResolver;
    }

    public abstract void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                                  ScheduleExportSummary scheduleExportSummary,
                                  String outboundProcessingDate);

    protected String getEdiId(String inttraCompanyId, IntegrationProfileFormat integrationProfileFormat) throws Exception {
        return getIntegrationProfileFormatAttribute(inttraCompanyId, integrationProfileFormat, RECEIVER_ID_ATTRIBUTE);
    }

    protected IntegrationProfileFormat getIntegrationProfileFormatById(String inttraCompanyId, String integrationProfileFormatId) throws Exception {
        IntegrationProfileFormat ipf = integrationProfileFormatServiceImpl.getIntegrationProfileFormat(integrationProfileFormatId);
        if (ipf == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile Format Id %s", inttraCompanyId, integrationProfileFormatId) );
        }
        return ipf;
    }

    protected IntegrationProfile getIntegrationProfileById(String inttraCompanyId, String integrationProfileId) throws Exception {
        IntegrationProfile ip = integrationProfileServiceImpl.getIntegrationProfileById(integrationProfileId);
        if (ip == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile %s", inttraCompanyId, integrationProfileId) );
        }
        return ip;
    }

    protected String generateControlNumber() {
        return edifactControlNumGenerator.getUniqueId();
    }

    protected int groupScheduleToMap(DeltaPortPairSchedule deltaPortPairSchedule,
                                   String key,
                                   int count,
                                   Map<String, List<DeltaPortPairSchedule>> listMap) {
        if (listMap.containsKey(key)) {
            List<DeltaPortPairSchedule> deltaPortPairScheduleList = listMap.get(key);
            deltaPortPairScheduleList.add(deltaPortPairSchedule);
            listMap.put(key, deltaPortPairScheduleList);
        } else {
            listMap.put(key, Lists.newArrayList(deltaPortPairSchedule));
        }
        count++;
        return count;
    }

    protected void addToScheduleGroupList(Map<String, List<DeltaPortPairSchedule>> listMap,
                                        List<List<DeltaPortPairSchedule>> sparkPortPairScheduleList,
                                        List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        Set<String> keys = listMap.keySet();
        for (String uniqueKey : keys) {
            sparkPortPairScheduleList.add(listMap.get(uniqueKey));
        }
        sparkPortPairScheduleGroupList.add(sparkPortPairScheduleList);
    }

    protected String getMftId(String inttraCompanyId, IntegrationProfile ip) throws Exception {
        return getIntegrationProfileAttribute(inttraCompanyId, ip, MFT_ID_ATTRIBUTE);
    }

    protected String getIntegrationProfileAttribute(String inttraCompanyId, IntegrationProfile ip, String attribute) throws Exception {
        List<IntegrationProfileAttribute> ipAttributes = ip.getIntegrationProfileAttributes();
        if (ipAttributes != null && ipAttributes.size() > 0) {
            for (IntegrationProfileAttribute ipAttribute : ipAttributes) {
                if (attribute.equalsIgnoreCase(ipAttribute.getCode()) && !org.apache.parquet.Strings.isNullOrEmpty(ipAttribute.getValue())) {
                    return ipAttribute.getValue();
                }
            }
        }
        throw new Exception(String.format("%s - %s Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, attribute, ip.getIntegrationProfileId()));
    }

    protected String getIntegrationProfileFormatAttribute(String inttraCompanyId, IntegrationProfileFormat ipf, String attribute) throws Exception {
        List<IntegrationProfileFormatAttribute> ipfAttributes = ipf.getIntegrationProfileFormatAttributes();
        if (ipfAttributes == null || ipfAttributes.size() == 0) {
            throw new Exception(String.format("%s - %s Attribute cannot be found for Integration Profile Format ID %s", inttraCompanyId, attribute, ipf.getIntegrationProfileFormatId()));
        }
        for (IntegrationProfileFormatAttribute ipfAttribute : ipfAttributes) {
            if (attribute.equalsIgnoreCase(ipfAttribute.getCode()) && !org.apache.parquet.Strings.isNullOrEmpty(ipfAttribute.getValue())) {
                return ipfAttribute.getValue();
            }
        }
        throw new Exception(String.format("%s - %s Attribute cannot be found for Integration Profile Format ID %s", inttraCompanyId, attribute, ipf.getIntegrationProfileFormatId()));
    }

    protected String replacePattern(String value, String pattern, String replacement) {
        String token = "[" + pattern + "]";
        return value.replace(token, replacement);
    }

    protected String generateRandomNumber() {
        return RandomStringUtils.randomNumeric(10);
    }

    protected int getCount(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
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

    protected String generateDate(String DATE_FORMAT) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String date = DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime);
        return date;
    }

    protected ObjectMetadata createMetaData(ScheduleExportSummary scheduleExportSummary ) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.addUserMetadata("parentworkflowid", scheduleExportSummary.getLogContext().getRootWorkflowId());
        metadata.addUserMetadata("rootworkflowid", scheduleExportSummary.getLogContext().getRootWorkflowId());
        metadata.addUserMetadata("workflowid", UUID.randomUUID().toString());
        metadata.addUserMetadata("outboundintegrationprofileformatid", scheduleExportSummary.getIntegrationProfileFormatId());
        return metadata;
    }

    protected String validatePath(String path) {
        if (!Strings.isNullOrEmpty(path) && !path.endsWith(BACK_SLASH)) {
            path = path + BACK_SLASH;
        }
        return path;
    }

    @Inject
    private FormatServiceImpl formatService;
    private String getFormatName(Integer formatId) {
        Format format = formatService.findFormat(String.valueOf(formatId)).orElseGet(null);
        if (format == null) {
            throw new NullPointerException(String.format("Could not find format if %s", formatId));
        }
        return format.getFormat();
    }

    /**
     * A pattern may contain one or more tokens in it.
     * Each if statement will check for a known token
     * If the token is found, then replace it with a value
     *
     * The final result will be a string where the tokens were replaced with values.
     */
    protected String patternResolver(String pattern, String inttraCompanyId, String scacOrAlias, IntegrationProfileFormat integrationProfileFormat, IntegrationProfile integrationProfile) throws Exception {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        if (tokenResolver.hasScacToken(pattern)) {
            pattern = tokenResolver.resolveScacToken(pattern, scacOrAlias);
        }
        if (tokenResolver.hasRandomSeqToken(pattern)) {
            pattern = tokenResolver.resolveRandomSeqToken(pattern);
        }
        if (tokenResolver.hasRandomSeq1Token(pattern)) {
            pattern = tokenResolver.resolveRandomSeq1Token(pattern);
        }
        if (tokenResolver.hasGmtDateToken(pattern)) {
            pattern = tokenResolver.resolveGmtDateToken(pattern, now);
        }
        if (tokenResolver.hasDateToken(pattern)) {
            pattern = tokenResolver.resolveDateToken(pattern, now);
        }
        if (tokenResolver.hasFormatToken(pattern)) {
            String format = getFormatName(integrationProfileFormat.getFormatId());
            pattern = tokenResolver.resolveFormatToken(pattern, format);
        }
        if (tokenResolver.hasMftIdToken(pattern)) {
            String mftId = getMftId(inttraCompanyId, integrationProfile);
            pattern = tokenResolver.resolveMftIdToken(pattern, mftId);
        }
        if (tokenResolver.hasIpNameToken(pattern)) {
            String ipName = integrationProfile.getName();
            pattern = tokenResolver.resolveIpNameToken(pattern, ipName);
        }
        if (tokenResolver.hasTpCodeToken(pattern)) {
            String tpCode = integrationProfile.getName();
            pattern = tokenResolver.resolveTpCodeToken(pattern, tpCode);
        }
        return pattern;
    }

    /**
     * Upload all local files to s3 as a single transactions.
     * Either all files will be uploaded or no files will be uploaded
     * Any failure will need remove incomplete files
     */
    protected boolean uploadToS3(List<S3UploadObject> s3UploadObjects, String inttraCompanyId, String scac) {
        int uploadCount = 0;

        // Upload all files as a single "transaction"
        for (S3UploadObject s3UploadObject : s3UploadObjects) {
            try {
                File sourceFile = new File(s3UploadObject.getLocalFile());
                if (s3UploadObject.getMetadata() != null) {
                    s3WorkspaceService.putObject(s3UploadObject.getDestinationBucket(),
                            s3UploadObject.getDestinationKey(),
                            sourceFile,
                            s3UploadObject.getMetadata());
                } else {
                   s3WorkspaceService.putObject(s3UploadObject.getDestinationBucket(),
                           s3UploadObject.getDestinationKey(),
                           sourceFile);
                }
                uploadCount++;
            } catch (Exception e) {
                informationLogger.addErrorLog(String.format("%s-%s Error while uploading S3 File %s - %s", scac, inttraCompanyId, s3UploadObject.getLocalFile(), ExceptionUtils.getStackTrace(e)));
                break;
            }
        }

        // if actual uploaded file count does not match requested upload file count, then remove upload files
        // otherwise remove local files
        if (uploadCount != s3UploadObjects.size()) {
            for (S3UploadObject s3UploadObject : s3UploadObjects) {
                try {
                    s3WorkspaceService.deleteObject(s3UploadObject.getDestinationBucket(), s3UploadObject.getDestinationKey());
                } catch (Exception e) {
                    informationLogger.addErrorLog(String.format("%s-%s Error while removing S3 File %s - %s", scac, inttraCompanyId, s3UploadObject.getLocalFile(), ExceptionUtils.getStackTrace(e)));
                }
            }
            return false;
        } else {
            for (S3UploadObject s3UploadObject : s3UploadObjects) {
                try {
                    File sourceFile = new File(s3UploadObject.getLocalFile());
                    sourceFile.delete();
                } catch (Exception e) {
                    informationLogger.addErrorLog(String.format("%s-%s Error while removing Local File %s - %s", scac, inttraCompanyId, s3UploadObject.getLocalFile(), ExceptionUtils.getStackTrace(e)));
                }
            }
        }
        return true;
    }
}
