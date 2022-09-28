package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat;

import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServicesException;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;

import java.util.List;

public interface IntegrationProfileFormatService {
    String PATH_KEY = "integrationProfileFormat";

    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException;

    IntegrationProfileFormat getIntegrationProfileFormat(String id);
}
