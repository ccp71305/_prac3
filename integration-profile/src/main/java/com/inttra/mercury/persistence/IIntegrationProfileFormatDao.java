package com.inttra.mercury.persistence;


import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;

import java.io.IOException;

/**
 * A Data Access Object capable of interacting with Integration Profile Format objects.
 */
public interface IIntegrationProfileFormatDao {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id) throws IOException;

    IntegrationProfileFormat getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);
}
