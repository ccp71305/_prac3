package com.inttra.mercury.persistence;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;

import java.io.IOException;
import java.util.List;

/**
 * A Data Access Object capable of interacting with Integration Profile objects.
 */
public interface IIntegrationProfileDao {
    IntegrationProfile getIntegrationProfileById(int id) throws IOException;

    List<IntegrationProfile> getIntegrationProfile();

    List<IntegrationProfile> getAllIntegrationProfiles();

    IntegrationProfile getIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile);

    IntegrationProfile updateIntegrationProfile(IntegrationProfile integrationProfile);

    void deleteIntegrationProfile(int id);
}
