package com.inttra.mercury.persistence;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.io.IOException;

public interface IIntegrationProfileDao {
    IntegrationProfile getIntegrationProfileById(String id) throws IOException;
}
