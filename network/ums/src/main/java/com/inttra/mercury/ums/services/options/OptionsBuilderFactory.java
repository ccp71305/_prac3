package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;

/**
 * Factory class to provider OptionsBuilder
 */
@Slf4j
public class OptionsBuilderFactory {
    private PrimaryCompanyOptionsBuilder primaryCompanyOptionsBuilder;
    private SecondaryCompanyOptionsBuilder secondaryCompanyOptionsBuilder;
    private RoleOptionsBuilder roleOptionsBuilder;

    @Inject
    public OptionsBuilderFactory(PrimaryCompanyOptionsBuilder primaryCompanyOptionsBuilder,
                                 SecondaryCompanyOptionsBuilder secondaryCompanyOptionsBuilder,
                                 RoleOptionsBuilder roleOptionsBuilder) {
        this.primaryCompanyOptionsBuilder = primaryCompanyOptionsBuilder;
        this.secondaryCompanyOptionsBuilder = secondaryCompanyOptionsBuilder;
        this.roleOptionsBuilder = roleOptionsBuilder;
    }

    /**
     * This method used to get Options builder based on attribute type
     * @param attributeId attributeId as String
     * @return OptionsBuilder class
     */
    public OptionsBuilder getOptionsBuilder(String attributeId) {
        AttributeIdValues attributeIdValues = AttributeIdValues.getAttributeTypeFromString(attributeId);
        switch (attributeIdValues) {
            case PrimaryCompany:
                return primaryCompanyOptionsBuilder;

            case SecondaryCompany:
                return secondaryCompanyOptionsBuilder;

            case Role:
                return roleOptionsBuilder;

                default:
                    throw new RuntimeException("Unsupported attributeId: " + attributeId);
        }
    }
}
