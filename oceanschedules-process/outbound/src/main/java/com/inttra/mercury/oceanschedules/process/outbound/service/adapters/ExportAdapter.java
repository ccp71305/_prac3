package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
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
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import lombok.Getter;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.spark.api.java.JavaRDD;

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
    protected final static String EDI_ID_ATTRIBUTE = "ediId";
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


    protected final IntegrationProfileServiceImpl integrationProfileServiceImpl;
    protected final IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl;
    protected final InformationLogger informationLogger;
    protected final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    protected final S3WorkspaceService s3WorkspaceService;
    protected final SQSClient sqsClient;
    protected final EdifactControlNumGenerator edifactControlNumGenerator;


    public ExportAdapter(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                         IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                         InformationLogger informationLogger,
                         OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         S3WorkspaceService s3WorkspaceService,
                         SQSClient sqsClient,
                         EdifactControlNumGenerator edifactControlNumGenerator) {
        this.integrationProfileServiceImpl = integrationProfileServiceImpl;
        this.integrationProfileFormatServiceImpl = integrationProfileFormatServiceImpl;
        this.informationLogger = informationLogger;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.s3WorkspaceService = s3WorkspaceService;
        this.sqsClient = sqsClient;
        this.edifactControlNumGenerator = edifactControlNumGenerator;
    }

    public abstract void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                                  ScheduleExportSummary scheduleExportSummary,
                                  String outboundProcessingDate);

    protected String getEdiId(String inttraCompanyId, IntegrationProfile integrationProfile) throws Exception {
        List<IntegrationProfileAttribute> ipAttributes = integrationProfile.getIntegrationProfileAttributes();
        if (ipAttributes != null && ipAttributes.size() > 0) {
            for (IntegrationProfileAttribute ipAttribute : ipAttributes) {
                if (EDI_ID_ATTRIBUTE.equalsIgnoreCase(ipAttribute.getCode()) && !Strings.isNullOrEmpty(ipAttribute.getValue())) {
                    return ipAttribute.getValue();
                }
            }
        }
        throw new Exception(String.format("%s - EDI ID Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, integrationProfile.getIntegrationProfileId()));
    }

    public IntegrationProfileFormat getIntegrationProfileFormatById(String inttraCompanyId, String integrationProfileFormatId) throws Exception {
        IntegrationProfileFormat ipf = integrationProfileFormatServiceImpl.getIntegrationProfileFormat(integrationProfileFormatId);
        if (ipf == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile Format Id %s", inttraCompanyId, integrationProfileFormatId) );
        }
        return ipf;
    }

    public IntegrationProfile getIntegrationProfileById(String inttraCompanyId, String integrationProfileId) throws Exception {
        IntegrationProfile ip = integrationProfileServiceImpl.getIntegrationProfileById(integrationProfileId);
        if (ip == null) {
            throw new Exception(String.format("%s - has an invalid Integration Profile %s", inttraCompanyId, integrationProfileId) );
        }
        return ip;
    }

    public String generateControlNumber() {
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

    public String getMftId(String inttraCompanyId, IntegrationProfile ip) throws Exception {
        List<IntegrationProfileAttribute> ipAttributes = ip.getIntegrationProfileAttributes();
        if (ipAttributes == null || ipAttributes.size() == 0) {
            throw new Exception(String.format("%s - MFT ID Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, ip.getIntegrationProfileId()));
        }
        for (IntegrationProfileAttribute ipAttribute : ipAttributes) {
            if (MFT_ID_ATTRIBUTE.equalsIgnoreCase(ipAttribute.getCode()) && !org.apache.parquet.Strings.isNullOrEmpty(ipAttribute.getValue())) {
                return ipAttribute.getValue();
            }
        }
        throw new Exception(String.format("%s - MFT ID Attribute cannot be found for Integration Profile ID %s", inttraCompanyId, ip.getIntegrationProfileId()));
    }

    public String getIntegrationProfileFormatAttribute(String inttraCompanyId, IntegrationProfileFormat ipf, String attribute) throws Exception {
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

    public String replacePattern(String value, String pattern, String replacement) {
        String token = "[" + pattern + "]";
        return value.replace(token, replacement);
    }

    public String generateRandomNumber() {
        return RandomStringUtils.randomNumeric(10);
    }

    public int getCount(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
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

    public ObjectMetadata createMetaData(String rootworkflowId, ScheduleExportSummary scheduleExportSummary) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.addUserMetadata("parentworkflowid", rootworkflowId);
        metadata.addUserMetadata("rootworkflowid", rootworkflowId);
        metadata.addUserMetadata("workflowid", UUID.randomUUID().toString());
        metadata.addUserMetadata("outboundintegrationprofileformatid", scheduleExportSummary.getIntegrationProfileFormatId());
        return metadata;
    }

    public String generateDate(String DATE_FORMAT) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String date = DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime);
        return date;
    }

}
