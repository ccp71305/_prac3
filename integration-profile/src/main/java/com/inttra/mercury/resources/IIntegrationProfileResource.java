package com.inttra.mercury.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import javax.ws.rs.*;
import java.util.List;

public interface IIntegrationProfileResource {

    IntegrationProfile getIntegrationProfileById(int id);

    List<IntegrationProfile> getIntegrationProfile();

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile updateIntegrationProfile(IntegrationProfile integrationProfile, int id);

    void deleteIntegrationProfile(int id);
}
