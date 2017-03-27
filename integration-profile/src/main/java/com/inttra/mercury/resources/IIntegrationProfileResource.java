package com.inttra.mercury.resources;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

public interface IIntegrationProfileResource {

    IntegrationProfile getIntegrationProfileById(int id);

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);
}
