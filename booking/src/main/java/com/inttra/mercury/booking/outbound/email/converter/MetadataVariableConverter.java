package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.util.MetaData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.charset.Charset;
import java.time.Clock;
import java.util.Map;

/**
 *
 */
@Slf4j
public class MetadataVariableConverter {
	
	private Clock clock;
    private S3WorkspaceService s3WorkspaceService;

    private static final Charset CHARSET_ISO88591 = Charset.forName("ISO-8859-1");
	
	@Inject
	public MetadataVariableConverter(Clock clock, S3WorkspaceService s3WorkspaceService) {
		this.clock = clock;
		this.s3WorkspaceService = s3WorkspaceService;
	}

    public Map<String, Object> convert(MetaData metaData, Format format, IntegrationProfile profile, Map<String, Object> vars) {

        if (metaData != null) {
            vars.put("workflowId", metaData.getWorkflowId());
            vars.put("ediId", metaData.getProjections().get(MetaData.Projection.EDIID));
            vars.put("ftpId", metaData.getProjections().get(MetaData.Projection.MFT_ID));
            vars.put("interchangeControlNumber", metaData.getProjections().get(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER));
            vars.put("documentControlNumber", metaData.getProjections().get(MetaData.Projection.DOCUMENT_CONTROL_NUMBER));
            vars.put("fileName", metaData.getProjections().get(MetaData.Projection.PICKUP_FILENAME));

            setOriginalFile(metaData, vars);
        }
        
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));

        if (format != null) {
            vars.put("format", format.getDescription());
        }

        if (profile != null) {
            vars.put("ediName", profile.getName());
        }
        return vars;
    }

    private void setOriginalFile(MetaData metaData, Map<String, Object> vars) {
        String originalFileName = metaData.getProjections().get(MetaData.Projection.ORIGINAL_IB_WORKSPACE_FILE);
        if (StringUtils.isNotBlank(originalFileName)) {
            try {
                String originalFile = s3WorkspaceService.getContent(metaData.getBucket(), originalFileName, CHARSET_ISO88591);
                if(StringUtils.isNotBlank(originalFile)) {
                    vars.put("originalFile", originalFile);
                }
            } catch (IOException e) {
                log.error("Error in Reading original input file", e);
            }
        }
    }
}
