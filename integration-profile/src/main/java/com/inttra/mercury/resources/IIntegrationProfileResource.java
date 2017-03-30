package com.inttra.mercury.resources;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfiles;

public interface IIntegrationProfileResource {

    IntegrationProfile getIntegrationProfileById(int id);

    IntegrationProfiles getIntegrationProfile(String networkParticipantId, String name,
                                              String integrationProtocolCode, String status,
                                              String MFT_ID, String EDI_ID);

    IntegrationProfiles searchIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile updateIntegrationProfile(int id, IntegrationProfile integrationProfile);

    void deleteIntegrationProfile(int id);
}
