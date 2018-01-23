package com.inttra.mercury.booking.networkservices.integrationprofileformat;

import com.inttra.mercury.booking.networkservices.NetworkServicesException;

import java.util.List;

public interface IntegrationProfileFormatService {
    String PATH_KEY = "integrationProfileFormatServicePath";

    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException;

    IntegrationProfileFormat getIntegrationProfileFormat(String id);
}
