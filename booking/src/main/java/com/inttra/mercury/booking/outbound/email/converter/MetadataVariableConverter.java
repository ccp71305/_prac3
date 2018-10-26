package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.util.MetaData;

import java.time.Clock;
import java.util.Map;

import javax.inject.Inject;

/**
 *
 */
public class MetadataVariableConverter {
	
	private Clock clock;
	
	@Inject
	public MetadataVariableConverter(Clock clock) {
		this.clock = clock;
	}

    public Map<String, Object> convert(MetaData metaData, Format format, IntegrationProfile profile, Map<String, Object> vars) {

        if (metaData != null) {
            vars.put("workflowId", metaData.getWorkflowId());
            vars.put("ediId", metaData.getProjections().get(MetaData.Projection.EDIID));
            vars.put("ftpId", metaData.getProjections().get(MetaData.Projection.MFT_ID));
            vars.put("interchangeControlNumber", metaData.getProjections().get(MetaData.Projection.INTERCHANGE_CONTROL_REFERENCENUMBER));
            vars.put("documentControlNumber", metaData.getProjections().get(MetaData.Projection.DOCUMENT_CONTROL_NUMBER));
            vars.put("fileName", metaData.getProjections().get(MetaData.Projection.PICKUP_FILENAME));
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

}
