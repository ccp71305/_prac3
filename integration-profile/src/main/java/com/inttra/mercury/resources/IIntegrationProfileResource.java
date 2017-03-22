package com.inttra.mercury.resources;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

public interface IIntegrationProfileResource {
    IntegrationProfile getIntegrationProfileById(String id);
}
