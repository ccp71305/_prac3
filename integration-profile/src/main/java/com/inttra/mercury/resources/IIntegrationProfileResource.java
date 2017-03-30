package com.inttra.mercury.resources;


import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import javax.ws.rs.*;
import java.util.List;

public interface IIntegrationProfileResource {

    IntegrationProfile getIntegrationProfileById(int id);

    List<IntegrationProfile> getIntegrationProfile(String networkParticipantId, String name,
                                                   String integrationProtocolCode, String status,
                                                   String MFT_ID, String EDI_ID);

    List<IntegrationProfile> searchIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile updateIntegrationProfile(int id, IntegrationProfile integrationProfile);

    void deleteIntegrationProfile(int id);
}
