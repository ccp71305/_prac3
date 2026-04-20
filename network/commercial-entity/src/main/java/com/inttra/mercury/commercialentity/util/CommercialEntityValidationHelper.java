package com.inttra.mercury.commercialentity.util;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommericalEntityStatusType;
import com.inttra.mercury.commercialentity.model.ContractStatusType;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Singleton
@Slf4j
public class CommercialEntityValidationHelper {

    private static final int MAX_STANDARD_FIELD_LENGTH = 256;
    private static final int MAX_ADDITIONAL_INFO_LENGTH = 1024;

    public void validateCommercialEntity(CommercialEntity commercialEntity) {
        if (commercialEntity == null) {
            throw new WebApplicationException("Commercial Entity cannot be null", Response.Status.BAD_REQUEST);
        }

        normalizeCommercialEntityFields(commercialEntity);

        if (StringUtils.isBlank(commercialEntity.getCompanyLegalName())) {
            throw new WebApplicationException("Commercial Entity name is required", Response.Status.BAD_REQUEST);
        }

        validateMaxLength(commercialEntity.getCompanyLegalName(), "companyLegalName", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getEnterpriseCode(), "enterpriseCode", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getTaxId(), "taxId", MAX_STANDARD_FIELD_LENGTH);
        validateMaxLength(commercialEntity.getAdditionalInfo(), "additionalInfo", MAX_ADDITIONAL_INFO_LENGTH);

        if (!CommericalEntityStatusType.isValid(commercialEntity.getStatus())) {
            throw new WebApplicationException("Invalid commercial entity status: " + commercialEntity.getStatus(),
                    Response.Status.BAD_REQUEST);
        }
        commercialEntity.setStatus(CommericalEntityStatusType.fromValue(commercialEntity.getStatus()).getValue());

        if (commercialEntity.getAddresses() == null || commercialEntity.getAddresses().isEmpty()) {
            throw new WebApplicationException("Billing address is required", Response.Status.BAD_REQUEST);
        }

        if (commercialEntity.getContacts() == null || commercialEntity.getContacts().isEmpty()) {
            throw new WebApplicationException("Business contact is required", Response.Status.BAD_REQUEST);
        }

        ValidationUtil.validateAndNormalizeAddress(commercialEntity.getAddresses());
        ValidationUtil.validatePrimaryAddressByType(commercialEntity.getAddresses());

        ValidationUtil.validateAndNormalizeContact(commercialEntity.getContacts());
        ValidationUtil.validatePrimaryContactByType(commercialEntity.getContacts());

        log.info("Commercial Entity validated successfully: {}", commercialEntity);
    }

    public void validateContract(CommercialEntityContract commercialEntityContract) {
        if (commercialEntityContract == null) {
            throw new WebApplicationException("Commercial Entity Contract cannot be null", Response.Status.BAD_REQUEST);
        }

        String contractNumber = StringUtils.trimToNull(commercialEntityContract.getContractNumber());
        if (contractNumber == null) {
            throw new WebApplicationException("contractNumber is required", Response.Status.BAD_REQUEST);
        }
        if (contractNumber.length() > MAX_STANDARD_FIELD_LENGTH) {
            throw new WebApplicationException("contractNumber must not exceed 256 characters",
                    Response.Status.BAD_REQUEST);
        }
        commercialEntityContract.setContractNumber(contractNumber);

        if (!ContractStatusType.isValid(commercialEntityContract.getContractStatus())) {
            throw new WebApplicationException("Invalid contract status: " + commercialEntityContract.getContractStatus(),
                    Response.Status.BAD_REQUEST);
        }
        commercialEntityContract
                .setContractStatus(ContractStatusType.fromValue(commercialEntityContract.getContractStatus()).getValue());

        if (commercialEntityContract.getStartDate() == null) {
            throw new WebApplicationException("startDate is required", Response.Status.BAD_REQUEST);
        }

        if (commercialEntityContract.getEndDate() != null
                && !commercialEntityContract.getEndDate().after(commercialEntityContract.getStartDate())) {
            throw new WebApplicationException("endDate must be greater than startDate", Response.Status.BAD_REQUEST);
        }
    }

    private void normalizeCommercialEntityFields(CommercialEntity commercialEntity) {
        commercialEntity.setCompanyLegalName(StringUtils.trimToNull(commercialEntity.getCompanyLegalName()));
        commercialEntity.setEnterpriseCode(StringUtils.trimToNull(commercialEntity.getEnterpriseCode()));
        commercialEntity.setTaxId(StringUtils.trimToNull(commercialEntity.getTaxId()));
        commercialEntity.setStatus(StringUtils.trimToNull(commercialEntity.getStatus()));
        commercialEntity.setAdditionalInfo(StringUtils.trimToNull(commercialEntity.getAdditionalInfo()));
    }

    private void validateMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new WebApplicationException(
                    fieldName + " must not exceed " + maxLength + " characters",
                    Response.Status.BAD_REQUEST);
        }
    }
}





