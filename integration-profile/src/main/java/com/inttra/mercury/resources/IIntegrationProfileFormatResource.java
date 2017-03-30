package com.inttra.mercury.resources;


import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormats;

public interface IIntegrationProfileFormatResource {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id);

    IntegrationProfileFormats getIntegrationProfileFormat(int integrationProfileId,
                                                          int formatId,
                                                          String format,
                                                          String envelopeVersion,
                                                          String transformer,
                                                          String active);

    IntegrationProfileFormats searchIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat, int id);

    void deleteIntegrationProfileFormat(int id);
}
