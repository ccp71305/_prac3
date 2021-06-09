package com.inttra.mercury.integrationprofileformat.persistence;


import com.google.inject.Inject;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatInttraMapper;
import lombok.extern.java.Log;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Log
public class IntegrationProfileFormatInttraDao {

    @Inject
    private IntegrationProfileFormatInttraMapper mapper;

    public List<SubscriptionIPF> getIntegrationProfileFormatsByModule() {
        return mapper.selectAll(2);
    }
}
