package com.inttra.mercury.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import java.util.List;

public interface IIntegrationProfileFormatResource {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id);

    IntegrationProfileFormat searchIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    List<IntegrationProfileFormat> getIntegrationProfileFormat();

    IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat, int id);

    void deleteIntegrationProfileFormat(int id);
}
