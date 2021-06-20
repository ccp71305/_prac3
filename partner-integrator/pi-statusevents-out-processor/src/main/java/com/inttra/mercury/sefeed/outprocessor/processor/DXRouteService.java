package com.inttra.mercury.sefeed.outprocessor.processor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.common.networkservices.Status;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileList;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileRequestParams;
import com.inttra.mercury.common.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatAttribute;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatRequestParams;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
public class DXRouteService {
    private final SEFeedApplicationConfig configuration;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final IntegrationProfileService integrationProfileService;
    private final List<IntegrationProfileFormat> integrationProfileFormats;

    @Inject
    public DXRouteService(final SEFeedApplicationConfig configuration,
                          final IntegrationProfileFormatService integrationProfileFormatService,
                          final IntegrationProfileService integrationProfileService) {
        this.configuration = configuration;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.integrationProfileService = integrationProfileService;
        this.integrationProfileFormats = getPISEE2OpenIPFId();
    }

    public List<String> findDXRoutes(List<Integer> ipfs) {
        List<String> dxRoutes = new ArrayList<>();
        for (IntegrationProfileFormat ipf : integrationProfileFormats) {
            if (ipfs.contains(ipf.getIntegrationProfileFormatId())) {
                List<IntegrationProfileFormatAttribute> ipfAttr = ipf.getIntegrationProfileFormatAttributes();
                for (IntegrationProfileFormatAttribute attr : ipfAttr) {
                    if ("fileNamePattern".equals(attr.getCode())) {
                        String fName = attr.getValue();
                        String[] tokens = fName.split("_");
                        if (tokens != null && tokens.length > 1) {
                            dxRoutes.add(tokens[1]);
                        }
                    }
                }
            }
        }
        return dxRoutes;
    }

    public List<IntegrationProfileFormat> getPISEE2OpenIPFId() {
        Optional<IntegrationProfileList> integrationProfileListOptional =
                integrationProfileService.getIntegrationProfile(
                        IntegrationProfileRequestParams.builder()
                                .ediId(configuration.getWatermillPublisherConfig().getE2openMftId())
                                .status(Status.Active)
                                .build()
                );

        if (integrationProfileListOptional.isPresent()) {
            IntegrationProfileList integrationProfileList = integrationProfileListOptional.get();
            if (integrationProfileList != null && integrationProfileList.getIntegrationProfiles() != null
                    && integrationProfileList.getIntegrationProfiles().size() > 0) {
                Integer ipId = integrationProfileListOptional.get().getIntegrationProfiles().get(0).getIntegrationProfileId();
                return
                        integrationProfileFormatService.getIntegrationProfileFormat(
                                IntegrationProfileFormatRequestParams.builder()
                                        .integrationProfileId(ipId)
                                        //.formatId(configuration.getWatermillPublisherConfig().getFormatId())
                                        .active(true).build()
                        );
            }
        }
        return Collections.emptyList();
    }
}