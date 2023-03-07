package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.connections.model.FieldIdentifier;
import com.inttra.mercury.connections.service.Utils;
import com.inttra.mercury.geography.model.Country;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataField extends FieldIdentifier<DataField> implements Cloneable {

    private String fieldName;
    private Integer customFieldId;
    private String displayName;
    private DataFieldType fieldType;
    private DataFieldRequiredType isRequired;
    private String validationRegex;
    private String errorText;
    private String fieldValue;
    private int maxSize;
    private int order;
    private DisplayType displayType = DisplayType.TEXT_BOX;

    public DataFieldRequiredType getIsRequired() {
        if(this.isRequired == null) {
            this.isRequired = DataFieldRequiredType.O;
        }
        return this.isRequired;
    }

    @JsonIgnore
    public final static DataField BOOKING_NUMBER = DataField.builder()
            .fieldName("bookingNumber")
            .displayName("Booking Number")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid booking number")
            .order(1)
            .build();

    @JsonIgnore
    public final static DataField TEU_VOLUME = DataField.builder()
            .fieldName("teuVolume")
            .displayName("Annual Shipments in TEU")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid TEU volume")
            .order(5)
            .build();

    @JsonIgnore
    public final static DataField CONTRACT_NUMBER = DataField.builder()
            .fieldName("contractNumber")
            .displayName("Contract Number")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid contract number")
            .order(3)
            .build();

    @JsonIgnore
    public final static DataField CUSTOMER_NUMBER = DataField.builder()
            .fieldName("customerNumber")
            .displayName("Customer Number")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid Customer number")
            .order(2)
            .build();

    @JsonIgnore
    public final static DataField BILL_OF_LADING_NUMBER = DataField.builder()
            .fieldName("blNumber")
            .displayName("B/L Number")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid Bill Of Lading number")
            .order(4)
            .build();

    @JsonIgnore
    public static DataField GOVT_TAX_ID = DataField.builder()
            .fieldName("governmentTaxId")
            .displayName("Government Tax Id")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .maxSize(100)
            .errorText("Invalid Govt Tax Id")
            .order(80)
            .build();

    @JsonIgnore
    public static DataField REQUESTOR_FIRST_NAME = DataField.builder()
            .fieldName("requestorFirstName")
            .displayName("Requestor's First Name")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .isRequired(DataFieldRequiredType.R)
            .errorText("Requestor's First Name is required")
            .maxSize(80)
            .order(81)
            .build();

    @JsonIgnore
    public static DataField REQUESTOR_LAST_NAME = DataField.builder()
            .fieldName("requestorLastName")
            .displayName("Requestor's Last Name")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .isRequired(DataFieldRequiredType.R)
            .errorText("Requestor's Last Name is required")
            .maxSize(80)
            .order(82)
            .build();

    @JsonIgnore
    public static DataField REQUESTOR_CONTACT_NUMBER = DataField.builder()
            .fieldName("requestorContactNumber")
            .displayName("Requestor's Contact Number")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .isRequired(DataFieldRequiredType.R)
            .validationRegex(Utils.CONTACT_NUMBER_VALIDATION)
            .errorText("Requestor's Contact Number is invalid")
            .maxSize(80)
            .order(83)
            .build();

    @JsonIgnore
    public static DataField CUSTOMER_CONTACT_EMAIL = DataField.builder()
            .fieldName("customerContactEmail")
            .displayName("Contact Email")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_BOX)
            .isRequired(DataFieldRequiredType.R)
            .validationRegex(Utils.CONTACT_EMAIL_FORMAT_REG_EX)
            .errorText("Invalid email format")
            .maxSize(50)
            .order(84)
            .build();

    @JsonIgnore
    public final static DataField CUSTOMER_COMMENTS = DataField.builder()
            .fieldName("customerComments")
            .displayName("Comments for carrier")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_AREA)
            .maxSize(4000)
            .errorText("Exceeded max size limit - 4000 for customer comments field")
            .order(98)
            .build();

    @JsonIgnore
    public final static DataField CARRIER_COMMENTS = DataField.builder()
            .fieldName("carrierComments")
            .displayName("Comments from carrier to customer")
            .fieldType(DataFieldType.Static)
            .displayType(DisplayType.TEXT_AREA)
            .maxSize(4000)
            .errorText("Exceeded max size limit - 4000 for carrier comments field")
            .order(99)
            .build();


    @JsonIgnore
    public final static DataField SHARED_ALIAS = DataField.builder()
            .fieldName("sharedAlias")
            .displayName("Shared Alias")
            .fieldType(DataFieldType.Static)
            .order(82)
            .build();

    @JsonIgnore
    public final static DataField COMPANY_ALIAS = DataField.builder()
            .fieldName("companyAlias")
            .displayName("Company Alias")
            .fieldType(DataFieldType.Static)
            .order(83)
            .build();

    @JsonIgnore
    @Override
    public boolean hasSameIdentifier(DataField dataFieldToCompare) {
        if(dataFieldToCompare != null) {
            if (DataFieldType.Static.equals(dataFieldToCompare.getFieldType())) {
                return this.fieldName.equals(dataFieldToCompare.getFieldName())
                        && this.displayName.equals(dataFieldToCompare.getDisplayName())
                        && this.fieldType == dataFieldToCompare.getFieldType()
                        && Strings.nullToEmpty(this.fieldValue).equalsIgnoreCase(Strings.nullToEmpty(dataFieldToCompare.fieldValue));
            }

            // CustomFieldId (Integer) is only available when fieldType is 'Custom'
            if (DataFieldType.Custom.equals(dataFieldToCompare.getFieldType())) {
                return this.fieldName.equals(dataFieldToCompare.getFieldName())
                        && this.customFieldId.equals(dataFieldToCompare.customFieldId)
                        && this.fieldType == dataFieldToCompare.getFieldType()
                        && Strings.nullToEmpty(this.fieldValue).equalsIgnoreCase(Strings.nullToEmpty(dataFieldToCompare.fieldValue));
            }
        }
        return false;
    }

    @Override
    @JsonIgnore
    public String toString() {
        if(Strings.isNullOrEmpty(this.fieldValue)) {
            return Strings.nullToEmpty(this.displayName);
        }
        else {
            String fValue = Strings.nullToEmpty(this.fieldValue);
            fValue = fValue.length() > 40 ? fValue.trim() + "..." : fValue;
            return String.format("%s - %s",
                    Strings.nullToEmpty(this.displayName), fValue);
        }
    }

    /**
     * Default Static fields for Carrier to choose.
     * @return
     */
    @JsonIgnore
    public static List<DataField> getDefaultDataFieldsForSelection()  {
        return Arrays.asList(BOOKING_NUMBER,
                TEU_VOLUME, CONTRACT_NUMBER, CUSTOMER_NUMBER, BILL_OF_LADING_NUMBER);
    }

    @JsonIgnore
    public static DataField getGovtTaxId(Supplier<Optional<Country>> customerRegisteredCountry) {
        return customerRegisteredCountry.get().map(Country::getISOAlpha2Code)
                .map(countryCode -> {
                    DataField taxIdField = (DataField) GOVT_TAX_ID.clone();
                    switch (countryCode) {
                        case Utils.INDIA_COUNTRY_CODE:
                            taxIdField.setIsRequired(DataFieldRequiredType.R);
                            taxIdField.setValidationRegex(Utils.INDIA_GST_REGULAR_EXPRESSION);
                            taxIdField.setErrorText("Invalid GST Value");
                            break;

                        case Utils.BRAZIL_COUNTRY_CODE:
                            taxIdField.setIsRequired(DataFieldRequiredType.R);
                            taxIdField.setErrorText("Gov TaxId is mandatory");
                            break;

                        default:
                            break;
                    }
                    return taxIdField;
                }).orElse(GOVT_TAX_ID);
    }

    @JsonIgnore
    public boolean isValid() {
        if(DataFieldRequiredType.R == this.isRequired && Strings.isNullOrEmpty(this.fieldValue)) {
            this.errorText =  String.format("Data Field %s is defined as 'Required' by carrier. Please assign the value", this.displayName);
            return false;
        }

        if(!Strings.isNullOrEmpty(this.getValidationRegex()) &&
                !Strings.nullToEmpty(this.fieldValue).matches(this.validationRegex)) {
            this.errorText =  String.format("Data Field %s has invalid format", this.displayName);
            return false;
        }

        if(maxSize > 0 && Strings.nullToEmpty(this.fieldValue).length() > maxSize) {
            this.errorText =  String.format("Data Field %s exceeded max length of %s characters.", this.displayName, maxSize);
            return false;
        }
        return true;
    }

    @JsonIgnore
    private static List<DataField> getAllFields() {
        return Arrays.asList(BOOKING_NUMBER,
                TEU_VOLUME,
                CONTRACT_NUMBER,
                CUSTOMER_NUMBER,
                BILL_OF_LADING_NUMBER,
                CUSTOMER_COMMENTS,
                CARRIER_COMMENTS,
                REQUESTOR_CONTACT_NUMBER,
                REQUESTOR_LAST_NAME,
                REQUESTOR_FIRST_NAME,
                CUSTOMER_CONTACT_EMAIL,
                SHARED_ALIAS,
                COMPANY_ALIAS,
                GOVT_TAX_ID);
    }

    @JsonIgnore
    public static Optional<DataField> getNamedField(String fieldName) {
        return getAllFields().stream().filter(dataField -> dataField.getFieldName().equalsIgnoreCase(fieldName)).findFirst();
    }

    @JsonIgnore
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DataField dField = (DataField) obj;
        return dField.toString().equalsIgnoreCase(obj.toString());
    }

    @JsonIgnore
    @Override
    public int hashCode() {
        return this.toString().hashCode();
    }

    @JsonIgnore
    @Override
    public Object clone() {
        try {
            return super.clone();
        }
        catch (Exception e) {
            return DataField.builder()
                    .fieldName(this.fieldName)
                    .customFieldId(this.customFieldId)
                    .displayName(this.displayName)
                    .isRequired(this.isRequired)
                    .validationRegex(this.validationRegex)
                    .fieldType(this.fieldType)
                    .displayType(this.displayType)
                    .maxSize(this.maxSize)
                    .errorText(this.errorText)
                    .order(this.order)
                    .fieldValue(this.fieldValue)
                    .build();
        }
    }

    public static DataField getInstanceOf(DataField dataFieldInstance, String fieldValue) {
        DataField tempDataField = (DataField) dataFieldInstance.clone();
        tempDataField.setFieldValue(fieldValue);
        return tempDataField;
    }

    public void setDefaultValues() {
        DataField masterField = getNamedField(this.getFieldName()).orElse(null);
        if(masterField != null) {
            this.displayName = masterField.getDisplayName();
            this.isRequired = masterField.getIsRequired();
            this.validationRegex = masterField.getValidationRegex();
            this.errorText = masterField.getErrorText();
            this.maxSize = masterField.getMaxSize();
            this.order = masterField.getOrder();
            this.displayType = masterField.getDisplayType();
        }
    }
}
