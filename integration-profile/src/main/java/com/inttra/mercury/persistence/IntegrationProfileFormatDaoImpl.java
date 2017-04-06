package com.inttra.mercury.persistence;


import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileFormatMapper;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileMapper;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import org.apache.ibatis.session.SqlSession;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

/**
 * {@inheritDoc}
 */
public class IntegrationProfileFormatDaoImpl {
    private SqlSession sqlSession;
    private IntegrationProfileFormatMapper mapper;

    @Inject
    public IntegrationProfileFormatDaoImpl(SqlSession sqlSession) {
        this.sqlSession = sqlSession;
        this.mapper = sqlSession.getMapper(IntegrationProfileFormatMapper.class);
    }

    public IntegrationProfileFormat getIntegrationProfileFormatById(int id) {
        return mapper.selectById(id);
    }

/*    public List<IntegrationProfileFormat> getIntegrationProfileFormat() {
        return transact.select(new IntegrationProfileFormat(), null, null, null);
    }*/

    public List<IntegrationProfileFormat> getAllIntegrationProfileFormats() {
        List<IntegrationProfileFormat> integrationProfileFormats = null;
        return mapper.selectAll();
    }

    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return mapper.select(integrationProfileFormat);
    }

    @Transactional
    public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        mapper.insert(integrationProfileFormat);
        int integrationProfileFormatId = integrationProfileFormat.getIntegrationProfileFormatId();
        integrationProfileFormat.setIntegrationProfileFormatId(integrationProfileFormatId);

        if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
            for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                integrationProfileFormatAttribute.setIntegrationProfileFormatId(integrationProfileFormatId);
                mapper.insertIntegrationProfileFormatAttribute(integrationProfileFormatAttribute);
            }
        }
        return mapper.selectById(integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Transactional
    public IntegrationProfileFormat updateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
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
        return mapper.selectById(integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Transactional
    public void deleteIntegrationProfileFormat(int id) {
        mapper.deleteIntegrationProfileFormatAttribute(id);
        mapper.delete(id);
    }
}
