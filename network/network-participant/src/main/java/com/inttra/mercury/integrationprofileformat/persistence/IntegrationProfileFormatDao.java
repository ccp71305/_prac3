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

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        validateIntegrationProfileFormat(integrationProfileFormat);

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
        validateIntegrationProfileFormat(integrationProfileFormat);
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

    private void validateIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
        if(integrationProfileFormat != null) {
            // todo - validations for integration profile format
            if(integrationProfileFormat.getIntegrationProfileFormatId() != 0) {
                // For Update
                IntegrationProfileFormat integrationProfileFormatFromDB = mapper.selectById(integrationProfileFormat.getIntegrationProfileFormatId());
                validateIntegrationProfileFormatAttributes(integrationProfileFormat.getIntegrationProfileFormatAttributes(),
                        integrationProfileFormatFromDB.getIntegrationProfileFormatAttributes());
            }
            else {
                // For Add
                validateIntegrationProfileFormatAttributes(integrationProfileFormat.getIntegrationProfileFormatAttributes(), null);
            }
        }
    }

    /**
     * Validate IntegrationProfileFormatAttributes
     * 1. prevent code updates.
     * 2. prevent code duplicates
     * @param ipfAttributeListFromReq
     * @param ipfAttributeListFromDB
     */
    private void validateIntegrationProfileFormatAttributes(List<IntegrationProfileFormatAttribute> ipfAttributeListFromReq, List<IntegrationProfileFormatAttribute> ipfAttributeListFromDB) {
        if(ipfAttributeListFromReq != null) {

            if(ipfAttributeListFromDB == null) {
                ipfAttributeListFromDB = Collections.emptyList();
            }

            /**
             * Validate to prevent code updates.
             *  i.e., Same AttributeId in request and DB, but different code values.
             */
            if(ipfAttributeListFromDB.stream().anyMatch(dbAttribute ->
                    ipfAttributeListFromReq.stream().anyMatch(reqAttribute ->
                            dbAttribute.getIntegrationProfileFormatAttributeId() == reqAttribute.getIntegrationProfileFormatAttributeId()
                                    && !dbAttribute.getCode().equals(reqAttribute.getCode())))) {
                throw new ForbiddenException("Code Updates are not allowed.");
            }

            /**
             * Validate to prevent code duplicates.
             * i.e., Multiple Attributes with same code (irrespective of AttributeId)
             */
            List<Integer> requestAttributeIdList = ipfAttributeListFromReq.stream()
                    .map(IntegrationProfileFormatAttribute::getIntegrationProfileFormatAttributeId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());


            Map<String, Long> attributesGrouped = Stream.of(ipfAttributeListFromReq,  // List from request
                    ipfAttributeListFromDB.stream().filter(dbAtt ->
                            !requestAttributeIdList.contains(dbAtt.getIntegrationProfileFormatAttributeId())).collect(Collectors.toList())) // List from DB which was missing in request
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(IntegrationProfileFormatAttribute::getCode, Collectors.counting()));

            Set<Map.Entry<String, Long>> entrySetWithDuplicateAttributes = attributesGrouped.entrySet().stream()
                    .filter(entry -> entry.getValue() != null && entry.getValue() > 1)
                    .collect(Collectors.toSet());
            if(entrySetWithDuplicateAttributes != null && !entrySetWithDuplicateAttributes.isEmpty()) {
                String errorText = String.format("Duplicate entries found for attributes: %s",  entrySetWithDuplicateAttributes.stream().map(Map.Entry::getKey).collect(Collectors.joining(", ")));
                throw new IllegalArgumentException(errorText);
            }
        }
    }
}
