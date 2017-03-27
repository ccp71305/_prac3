package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

import java.util.List;

/**
 * Integration Profile JDBC Implementation
 */
public class IntegrationProfileFormatJDBCTransact implements IMyBatisJDBCTransact<IntegrationProfileFormat> {

    private static SqlSessionFactory sqlSessionFactory = null;

    @Inject
    public IntegrationProfileFormatJDBCTransact(AuroraDBClient auroraDBClient) {
        this.sqlSessionFactory = auroraDBClient.getSqlSessionFactory();
    }

    @Override
    public IntegrationProfileFormat selectById(IntegrationProfileFormat integrationProfileFormat) {
        SqlSession session = sqlSessionFactory.openSession();
        IntegrationProfileFormatMapper mapper = session.getMapper(IntegrationProfileFormatMapper.class);
        IntegrationProfileFormat result = mapper.selectById(integrationProfileFormat.getIntegrationProfileFormatId());

        session.close();
        return result;
    }

    @Override
    public List<IntegrationProfileFormat> select(IntegrationProfileFormat integrationProfileFormat) {
        return null;
    }

    @Override
    public void insert(IntegrationProfileFormat integrationProfileFormat) {
        SqlSession session = sqlSessionFactory.openSession();
        IntegrationProfileFormatMapper mapper = session.getMapper(IntegrationProfileFormatMapper.class);
        mapper.insert(integrationProfileFormat);
        int integrationProfileFormatId = integrationProfileFormat.getIntegrationProfileFormatId();
        integrationProfileFormat.setIntegrationProfileFormatId(integrationProfileFormatId);

        if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
            for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                integrationProfileFormatAttribute.setIntegrationProfileFormatId(integrationProfileFormatId);
                mapper.insertIPFA(integrationProfileFormatAttribute);
            }
        }

        session.commit();
        session.close();
    }

    @Override
    public void update(IntegrationProfileFormat integrationProfileFormat) {

    }

    @Override
    public void delete(IntegrationProfileFormat integrationProfileFormat) {

    }
}
