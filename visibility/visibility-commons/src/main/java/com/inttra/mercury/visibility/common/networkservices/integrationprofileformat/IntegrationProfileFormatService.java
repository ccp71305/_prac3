package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;

import java.util.List;
import java.util.Optional;

@ImplementedBy(IntegrationProfileFormatServiceImpl.class)
public interface IntegrationProfileFormatService {
    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params);
    IntegrationProfileFormat getIntegrationProfileFormat(String id);
    IntegrationProfileFormat getAndSetDefaultValues(Optional<IntegrationProfileFormat> optionalIntegrationProfileFormat);
}
