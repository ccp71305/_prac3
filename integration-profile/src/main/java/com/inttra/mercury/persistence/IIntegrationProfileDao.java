package com.inttra.mercury.persistence;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.io.IOException;

/**
 * A Data Access Object capable of interacting with Integration Profile objects.
 */
public interface IIntegrationProfileDao {
    IntegrationProfile getIntegrationProfileById(int id) throws IOException;

    IntegrationProfile getIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);
}
