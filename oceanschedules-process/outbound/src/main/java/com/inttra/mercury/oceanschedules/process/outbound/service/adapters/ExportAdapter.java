package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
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
import lombok.Getter;
import org.apache.spark.api.java.JavaRDD;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    protected final IntegrationProfileServiceImpl integrationProfileServiceImpl;
    protected final IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl;
    protected final InformationLogger informationLogger;
    protected final OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    protected final S3WorkspaceService s3WorkspaceService;
    protected final SQSClient sqsClient;


    public ExportAdapter(IntegrationProfileServiceImpl integrationProfileServiceImpl,
                         IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl,
                         InformationLogger informationLogger,
                         OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         S3WorkspaceService s3WorkspaceService,
                         SQSClient sqsClient) {
        this.integrationProfileServiceImpl = integrationProfileServiceImpl;
        this.integrationProfileFormatServiceImpl = integrationProfileFormatServiceImpl;
        this.informationLogger = informationLogger;
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.s3WorkspaceService = s3WorkspaceService;
        this.sqsClient = sqsClient;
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

    //TODO: Change to correctly derive interchange control id
    protected String getInterchangeControlId() {
        return UUID.randomUUID().toString().substring(0,14);
    }

}
