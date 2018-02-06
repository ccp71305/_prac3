package com.inttra.mercury.oceanschedules.process.commons.networkservices.integrationprofileformat;

import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServicesException;

import java.util.List;

public interface IntegrationProfileFormatService {
    String PATH_KEY = "integrationProfileFormatServicePath";

    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException;

    IntegrationProfileFormat getIntegrationProfileFormat(String id);
}
