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
import java.util.ArrayList;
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

            List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributesForValidation = new ArrayList<>();
            if(integrationProfileFormat.getIntegrationProfileFormatId() != 0) {
                /**
                 * For Updates : Fetch the IPF from DB and merge the Attributes.
                 * These merge will exclude duplicates based on the Attribute ID.
                 */
                IntegrationProfileFormat integrationProfileFormatFromDB = mapper.selectById(integrationProfileFormat.getIntegrationProfileFormatId());
                Stream.of(integrationProfileFormatFromDB.getIntegrationProfileFormatAttributes(), integrationProfileFormat.getIntegrationProfileFormatAttributes())
                        .filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .filter(Objects::nonNull)
                        .forEach(ipfAttribute -> {
                            if(ipfAttribute.getIntegrationProfileFormatAttributeId() == 0) {
                                integrationProfileFormatAttributesForValidation.add(ipfAttribute); // New Entry.
                            }
                            else if (!integrationProfileFormatAttributesForValidation.stream().filter(att -> att.getIntegrationProfileFormatAttributeId() != 0)
                                    .anyMatch(att -> att.getIntegrationProfileFormatAttributeId() == ipfAttribute.getIntegrationProfileFormatAttributeId())) {
                                // existing entry (add only once)
                                integrationProfileFormatAttributesForValidation.add(ipfAttribute);
                            }
                        });
            }
            else {
                // For Add
                integrationProfileFormatAttributesForValidation.addAll(integrationProfileFormat.getIntegrationProfileFormatAttributes());
            }

            // validations for integration profile format attributes
            validateIntegrationProfileFormatAttributes(integrationProfileFormatAttributesForValidation);
        }
    }

    /**
     * Validate IntegrationProfileFormatAttributes
     *  1. Validate single occurence of Attribute code.
     * @param integrationProfileFormatAttributes
     */
    private void validateIntegrationProfileFormatAttributes(List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes) {
        if(integrationProfileFormatAttributes != null) {
            Map<String, Long> attributesGrouped = integrationProfileFormatAttributes.stream()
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
