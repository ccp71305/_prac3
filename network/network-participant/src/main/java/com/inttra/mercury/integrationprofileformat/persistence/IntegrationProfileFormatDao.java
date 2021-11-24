package com.inttra.mercury.integrationprofileformat.persistence;


import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatReadOnlyMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.java.Log;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.NotFoundException;
import java.util.Date;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Log
public class IntegrationProfileFormatDao {

    private IntegrationProfileFormatMapper mapper;
    private IntegrationProfileFormatReadOnlyMapper readOnlyMapper;

    @Inject
    public IntegrationProfileFormatDao(IntegrationProfileFormatMapper mapper, IntegrationProfileFormatReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    public IntegrationProfileFormat getIntegrationProfileFormatById(int id) {
        return readOnlyMapper.selectById(id);
    }

    public List<IntegrationProfileFormat> getAllIntegrationProfileFormats() {
        return readOnlyMapper.selectAll();
    }

    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        return readOnlyMapper.select(integrationProfileFormat);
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
        integrationProfileFormat.setLastModifiedByDateUtc(new Date());

        mapper.update(integrationProfileFormat);

        if (integrationProfileFormat.getIntegrationProfileFormatAttributes() != null) {
            for (IntegrationProfileFormatAttribute integrationProfileFormatAttribute : integrationProfileFormat.getIntegrationProfileFormatAttributes()) {
                integrationProfileFormatAttribute.setIntegrationProfileFormatId(integrationProfileFormat.getIntegrationProfileFormatId());
                if (integrationProfileFormatAttribute.getIntegrationProfileFormatAttributeId() == 0) {
                    mapper.insertIntegrationProfileFormatAttribute(integrationProfileFormatAttribute);
                }  else {
                    integrationProfileFormatAttribute.setLastModifiedByDateUtc(new Date());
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

    public IntegrationProfileFormat updateIntegrationProfileFormatStatus(InttraPrincipal loggedInUser, int id, boolean status) {
        IntegrationProfileFormat integrationProfileFormat =  mapper.selectById(id);
        if(integrationProfileFormat == null) {
            throw new NotFoundException("Integration Profile format not found.");
        }
        mapper.updateIntegrationProfileFormatStatus(id, status, loggedInUser.getName());
        return mapper.selectById(id);
    }

    public List<SubscriptionIPF> getAllIntegrationProfileFormatsByModuleType(ModuleType moduleType) {
        return readOnlyMapper.selectAllByModuleCode(moduleType.name());
    }
}
