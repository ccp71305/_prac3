package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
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
    public IntegrationProfileFormatJDBCTransact(IAuroraDBClient auroraDBClient) {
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
        SqlSession session = sqlSessionFactory.openSession();
        List<IntegrationProfileFormat> integrationProfileFormats = null;

        IntegrationProfileFormatMapper mapper = session.getMapper(IntegrationProfileFormatMapper.class);

        if (integrationProfileFormat.equals(new IntegrationProfileFormat())) {
            integrationProfileFormats = mapper.selectAll();
        } else {
            integrationProfileFormats = mapper.select(integrationProfileFormat);
        }

        session.close();
        return integrationProfileFormats;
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
                mapper.insertIntegrationProfileFormatAttribute(integrationProfileFormatAttribute);
            }
        }

        session.commit();
        session.close();
    }

    @Override
    public void upsert(IntegrationProfileFormat integrationProfileFormat) {
        SqlSession session = sqlSessionFactory.openSession();

        IntegrationProfileFormatMapper mapper = session.getMapper(IntegrationProfileFormatMapper.class);
        mapper.update(integrationProfileFormat);

        if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
            for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                integrationProfileFormatAttribute.setIntegrationProfileFormatId(integrationProfileFormat.getIntegrationProfileFormatId());
                if (integrationProfileFormatAttribute.getIntegrationProfileFormatAttributeId() == 0) {
                    mapper.insertIntegrationProfileFormatAttribute(integrationProfileFormatAttribute);
                }  else {
                    mapper.updateIntegrationProfileFormatAttribute(integrationProfileFormatAttribute);
                }

            }
        }

        session.commit();
        session.close();
    }

    @Override
    public void delete(IntegrationProfileFormat integrationProfileFormat) {
        SqlSession session = sqlSessionFactory.openSession();

        IntegrationProfileFormatMapper mapper = session.getMapper(IntegrationProfileFormatMapper.class);
        mapper.deleteIntegrationProfileFormatAttribute(integrationProfileFormat.getIntegrationProfileFormatId());
        mapper.delete(integrationProfileFormat.getIntegrationProfileFormatId());

        session.commit();
        session.close();
    }
}
