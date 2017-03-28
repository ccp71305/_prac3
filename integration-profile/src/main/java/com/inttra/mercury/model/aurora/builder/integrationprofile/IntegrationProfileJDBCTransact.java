package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.util.List;

/**
 * Integration Profile JDBC Implementation
 */
public class IntegrationProfileJDBCTransact implements IMyBatisJDBCTransact<IntegrationProfile> {

    private static SqlSessionFactory sqlSessionFactory = null;

    @Inject
    public IntegrationProfileJDBCTransact(AuroraDBClient auroraDBClient) {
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
        return null;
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

    }

    @Override
    public void delete(IntegrationProfile integrationProfile) {

    }
}
