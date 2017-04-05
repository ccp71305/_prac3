package com.inttra.mercury.persistence.impl;


import com.google.inject.Inject;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileMapper;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import org.apache.ibatis.session.SqlSession;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

/**
 * {@inheritDoc}
 */
public class IntegrationProfileDaoImpl implements IIntegrationProfileDao {

    private SqlSession sqlSession;
    private IntegrationProfileMapper mapper;

    @Inject
    public IntegrationProfileDaoImpl(SqlSession sqlSession) {
        this.sqlSession = sqlSession;
        this.mapper = sqlSession.getMapper(IntegrationProfileMapper.class);
    }

    @Override
    public IntegrationProfile getIntegrationProfileById(int id) {
        return mapper.selectById(id);
    }

    @Override
    public List<IntegrationProfile> getAllIntegrationProfiles() {
        return mapper.selectAll();
    }

    @Override
    public List<IntegrationProfile> getIntegrationProfile(IntegrationProfile integrationProfile) {
        return mapper.select(integrationProfile);
    }

    @Override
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

    @Override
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
                }  else {
                    mapper.updateIntegrationProfileAttribute(attribute);
                }

            }
        }
    }

    @Override
    @Transactional
    public void deleteIntegrationProfile(int id) {
        mapper.deleteIntegrationProfileAttribute(id);
        mapper.delete(id);
    }
}
