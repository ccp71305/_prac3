package com.inttra.mercury.integrationprofile.persistence;


import com.google.inject.Inject;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import lombok.extern.java.Log;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

/**
 * {@inheritDoc}
 */
@Log
public class IntegrationProfileDao {

    @Inject
    private IntegrationProfileMapper mapper;

    public IntegrationProfile getIntegrationProfileById(int id) {
        return mapper.selectById(id);
    }

    public List<IntegrationProfile> getAllIntegrationProfiles() {
        return mapper.selectAll();
    }

    public List<IntegrationProfile> getIntegrationProfile(IntegrationProfile integrationProfile) {
        return mapper.select(integrationProfile);
    }

    @Transactional
    public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
        mapper.insert(integrationProfile);
        int id = integrationProfile.getIntegrationProfileId();
        if (integrationProfile.getIntegrationProfileAttributes() != null) {
            for (IntegrationProfileAttribute integrationProfileAttribute : integrationProfile.getIntegrationProfileAttributes()) {
                integrationProfileAttribute.setIntegrationProfileId(id);
                mapper.insertIntegrationProfileAttribute(integrationProfileAttribute);
            }
        }

        return integrationProfile;
    }

    @Transactional
    public IntegrationProfile updateIntegrationProfile(IntegrationProfile integrationProfile) {
        mapper.update(integrationProfile);
        upsertIntegrationAttributes(integrationProfile.getIntegrationProfileId(), integrationProfile.getIntegrationProfileAttributes());
        return integrationProfile;
    }

    private void upsertIntegrationAttributes(int id, List<IntegrationProfileAttribute> attributes) {
        if (attributes != null) {
            for (IntegrationProfileAttribute attribute : attributes) {
                attribute.setIntegrationProfileId(id);
                if (attribute.getIntegrationProfileAttributeId() == 0) {
                    mapper.insertIntegrationProfileAttribute(attribute);
                } else {
                    mapper.updateIntegrationProfileAttribute(attribute);
                }

            }
        }
    }

    @Transactional
    public void deleteIntegrationProfile(int id) {
        mapper.deleteIntegrationProfileAttribute(id);
        mapper.delete(id);
    }
}
