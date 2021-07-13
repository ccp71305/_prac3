package com.inttra.mercury.visibility.outbound.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class IntegrationProfileFormatServiceForOutboundImpl extends IntegrationProfileFormatServiceImpl {
    private final String IPF_SERVICE_KEY = "integrationProfileFormat";
    private final FormatService formatService;

    @Inject
    public IntegrationProfileFormatServiceForOutboundImpl(@Named(IPF_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                                          final NetworkServiceClient client,
                                                          FormatService formatService) {
        super(serviceDefinition, client);
        this.formatService = formatService;
    }

    @Override
    public IntegrationProfileFormat getAndSetDefaultValues(Optional<IntegrationProfileFormat> optionalIntegrationProfileFormat) {
        IntegrationProfileFormat integrationProfileFormat = super.getAndSetDefaultValues(optionalIntegrationProfileFormat);
        if (integrationProfileFormat != null) {
            Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
            if (format != null) {
                integrationProfileFormat.setFormat(format.getFormat());
            }
        }
        return integrationProfileFormat;
    }
}
