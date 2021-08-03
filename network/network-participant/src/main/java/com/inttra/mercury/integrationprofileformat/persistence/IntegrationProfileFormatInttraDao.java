package com.inttra.mercury.integrationprofileformat.persistence;


import com.google.inject.Inject;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.IntegrationProfileFormatInttraMapper;
import lombok.extern.java.Log;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Log
public class IntegrationProfileFormatInttraDao {

    @Inject
    private IntegrationProfileFormatInttraMapper mapper;

    public List<SubscriptionIPF> getIntegrationProfileFormatsByCompany(int inttraCompanyId, int serviceId) {
        return mapper.getIntegrationProfileFormatsByCompany(inttraCompanyId,serviceId);
    }

    public List<SubscriptionIPF> getAllShippingInstructionIntegrationProfileFormats() {
        return mapper.getAllShippingInstructionIntegrationProfileFormats();
    }
}
