package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import org.apache.ibatis.jdbc.SQL;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.util.List;
import java.util.Map;

/**
 * Integration Profile JDBC Implementation
 */
public class IntegrationProfileJDBCTransact implements IMyBatisJDBCTransact<IntegrationProfile> {

    private static SqlSessionFactory sqlSessionFactory = null;

    @Inject
    public IntegrationProfileJDBCTransact(IAuroraDBClient auroraDBClient) {
        this.sqlSessionFactory = auroraDBClient.getSqlSessionFactory();
    }

    @Override
    public IntegrationProfile selectById(IntegrationProfile integrationProfile) {
        SqlSession session = sqlSessionFactory.openSession();
        IntegrationProfileMapper mapper = session.getMapper(IntegrationProfileMapper.class);
        IntegrationProfile result = mapper.selectById(integrationProfile.getIntegrationProfileId());

        session.close();
        return result;
    }

    @Override
    public List<IntegrationProfile> select(IntegrationProfile integrationProfile) {
        SqlSession session = sqlSessionFactory.openSession();
        List<IntegrationProfile> integrationProfiles = null;

        IntegrationProfileMapper mapper = session.getMapper(IntegrationProfileMapper.class);

        if (integrationProfile.equals(new IntegrationProfile())) {
            integrationProfiles = mapper.selectAll();
        } else {
            integrationProfiles = mapper.select(integrationProfile);
        }

        session.close();
        return integrationProfiles;
    }

    @Override
    public void insert(IntegrationProfile integrationProfile) {
        SqlSession session = sqlSessionFactory.openSession();
        IntegrationProfileMapper mapper = session.getMapper(IntegrationProfileMapper.class);
        mapper.insert(integrationProfile);
        int integrationProfileId = integrationProfile.getIntegrationProfileId();
        integrationProfile.setIntegrationProfileId(integrationProfileId);

        if (integrationProfile.getIntegrationProfileAttributes() != null) {
            for (IntegrationProfileAttribute integrationProfileAttribute : integrationProfile.getIntegrationProfileAttributes()) {
                integrationProfileAttribute.setIntegrationProfileId(integrationProfileId);
                mapper.insertIntegrationProfileAttribute(integrationProfileAttribute);
            }
        }

        session.commit();
        session.close();
    }

    @Override
    public void update(IntegrationProfile integrationProfile) {
        SqlSession session = sqlSessionFactory.openSession();

        IntegrationProfileMapper mapper = session.getMapper(IntegrationProfileMapper.class);
        mapper.update(integrationProfile);

        if (integrationProfile.getIntegrationProfileAttributes() != null) {
            for (IntegrationProfileAttribute integrationProfileAttribute : integrationProfile.getIntegrationProfileAttributes()) {
                integrationProfileAttribute.setIntegrationProfileId(integrationProfile.getIntegrationProfileId());
                if (integrationProfileAttribute.getIntegrationProfileAttributeId() == 0) {
                    mapper.insertIntegrationProfileAttribute(integrationProfileAttribute);
                }  else {
                    mapper.updateIntegrationProfileAttribute(integrationProfileAttribute);
                }

            }
        }

        session.commit();
        session.close();
    }

    @Override
    public void delete(IntegrationProfile integrationProfile) {
        SqlSession session = sqlSessionFactory.openSession();

        IntegrationProfileMapper mapper = session.getMapper(IntegrationProfileMapper.class);
        mapper.deleteIntegrationProfileAttribute(integrationProfile.getIntegrationProfileId());
        mapper.delete(integrationProfile.getIntegrationProfileId());

        session.commit();
        session.close();
    }

}
