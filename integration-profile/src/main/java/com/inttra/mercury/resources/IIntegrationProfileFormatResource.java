package com.inttra.mercury.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;

import javax.ws.rs.GET;
import javax.ws.rs.QueryParam;
import java.util.List;

public interface IIntegrationProfileFormatResource {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id);

    List<IntegrationProfileFormat> getIntegrationProfileFormat(int integrationProfileId,
                                                               int formatId,
                                                               String format,
                                                               String envelopeVersion,
                                                               String transformer,
                                                               String active);

    List<IntegrationProfileFormat> searchIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat, int id);

    void deleteIntegrationProfileFormat(int id);
}
