package com.inttra.mercury.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;

import javax.ws.rs.POST;

public interface IIntegrationProfileFormatResource {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);
}
