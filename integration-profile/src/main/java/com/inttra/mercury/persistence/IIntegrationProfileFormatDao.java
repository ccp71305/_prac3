package com.inttra.mercury.persistence;


import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;

import java.io.IOException;
import java.util.List;

/**
 * A Data Access Object capable of interacting with Integration Profile Format objects.
 */
public interface IIntegrationProfileFormatDao {

    IntegrationProfileFormat getIntegrationProfileFormatById(int id) throws IOException;

    List<IntegrationProfileFormat> getIntegrationProfileFormat();

    List<IntegrationProfileFormat> getAllIntegrationProfileFormats();

    List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat);

    void deleteIntegrationProfileFormat(int id);

}
