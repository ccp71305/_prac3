package com.inttra.mercury.integrationprofile.persistence;


import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.java.Log;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * {@inheritDoc}
 */
@Log
public class IntegrationProfileDao {
    public static final String WILDCARD = "%";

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

    public List<IntegrationProfile> searchByNameOrEdiId(String nameOrEdiId) {
        nameOrEdiId = Objects.toString(nameOrEdiId, "").trim();
        return (Strings.isNullOrEmpty(nameOrEdiId) || nameOrEdiId.length() < 3)
            ? Collections.emptyList()
            : mapper.search(WILDCARD + nameOrEdiId + WILDCARD);
    }

    public List<IntegrationProfile> getIntegrationProfilesByModule(ModuleType moduleType) {
        return mapper.getIntegrationProfilesByModule(moduleType.name());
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

        return getIntegrationProfileById(integrationProfile.getIntegrationProfileId());
    }

    @Transactional
    public IntegrationProfile updateIntegrationProfile(IntegrationProfile integrationProfile) {
        integrationProfile.setLastModifiedByDateUtc(new Date());
        mapper.update(integrationProfile);
        upsertIntegrationAttributes(integrationProfile.getIntegrationProfileId(), integrationProfile.getIntegrationProfileAttributes());
        return getIntegrationProfileById(integrationProfile.getIntegrationProfileId());
    }

    private void upsertIntegrationAttributes(int id, List<IntegrationProfileAttribute> attributes) {
        if (attributes != null) {
            for (IntegrationProfileAttribute attribute : attributes) {
                attribute.setIntegrationProfileId(id);
                if (attribute.getIntegrationProfileAttributeId() == 0) {
                    mapper.insertIntegrationProfileAttribute(attribute);
                } else {
                    attribute.setLastModifiedByDateUtc(new Date());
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

    public List<String> searchEdiIdOrFtpId(String mftIdOrEdiIdCode,String ftpIdOrEdiId) {
        return (Strings.isNullOrEmpty(ftpIdOrEdiId) || ftpIdOrEdiId.length() < 3)
                ? Collections.emptyList()
                : mapper.searchEdiIdFtpId(mftIdOrEdiIdCode , ftpIdOrEdiId + WILDCARD);
    }
}
