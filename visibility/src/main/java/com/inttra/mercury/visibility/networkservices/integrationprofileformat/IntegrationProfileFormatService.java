package com.inttra.mercury.visibility.networkservices.integrationprofileformat;

import com.inttra.mercury.visibility.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;

import java.util.List;

public interface IntegrationProfileFormatService {
    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params);
    IntegrationProfileFormat getIntegrationProfileFormat(String id);
}
