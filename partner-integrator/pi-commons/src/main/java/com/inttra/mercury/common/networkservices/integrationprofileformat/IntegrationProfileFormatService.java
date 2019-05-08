package com.inttra.mercury.common.networkservices.integrationprofileformat;

import java.util.List;

public interface IntegrationProfileFormatService {
    String PATH_KEY = "integration-profile-format";

    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws com.inttra.mercury.common.networkservices.NetworkServicesException;

    IntegrationProfileFormat getIntegrationProfileFormat(String id);
}
