package com.inttra.mercury.connections.model.carrierconnections;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.ObjectComparison;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarrierConnectionRequest extends ObjectComparison<CarrierConnectionRequest> {

    private int id;

    @NotNull
    private ConnectionRequestStatus status;

    @NotNull
    @Positive
    private int customerNetworkParticipantId;

    private CompanyInfo customerInfo;

    @NotNull
    @Positive
    private int carrierNetworkParticipantId;

    private CompanyInfo carrierInfo;

    @NotNull
    @Size(min = 1)
    private List<DataField> fields;

    @NotNull
    @Size(min = 1)
    private List<ModuleType> modules;

    private boolean sendNotification;

    @Size(max = 6)
    @Getter(AccessLevel.NONE)
    private List<String> notificationEmailAddresses;

    private Integer loaId;

    private LOAFile loaFile;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    private String notificationEmailAddressesAsString;

    private String auditTrailId;

    private boolean active;

    @JsonIgnore
    private String connectionRuleId;

    @JsonIgnore
    private String notifiedByInstanceId;

    @JsonIgnore
    private Integer timesCarrierNotified;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private List<Integer> reasonIds;

    @JsonIgnore
    private List<String> mappingStatusReasons;

    @JsonIgnore
    public String getNotificationEmailAddressesAsString() {
        return !Strings.isNullOrEmpty(this.notificationEmailAddressesAsString) ? this.notificationEmailAddressesAsString :
                String.join(",", this.notificationEmailAddresses == null ? Collections.emptyList() : this.notificationEmailAddresses);
    }

    public List<String> getNotificationEmailAddresses() {
        if((this.notificationEmailAddresses == null || this.notificationEmailAddresses.isEmpty()) &&
                !Strings.isNullOrEmpty(this.notificationEmailAddressesAsString)) {
            this.notificationEmailAddresses = Arrays.stream(this.notificationEmailAddressesAsString.split(",")).map(x-> x.trim()).collect(Collectors.toList());
        }
        return this.notificationEmailAddresses;
    }

    @Override
    public List<Field> getDifference(CarrierConnectionRequest objectToCompare) {
        List<Field> diffFields = new ArrayList<>();
        if(objectToCompare != null) {
            compareField(this.status.getDisplayValue(), objectToCompare.status.getDisplayValue(), "status", "Status").ifPresent(field -> diffFields.add(field));
            compareDataFields(this.fields, objectToCompare.getFields(), "fields", "Data Fields").ifPresent(field -> diffFields.add(field));;
            compareField(this.modules, objectToCompare.modules, "serviceModules", "Service Modules").ifPresent(field -> diffFields.add(field));
            compareField(this.notificationEmailAddresses, objectToCompare.notificationEmailAddresses
                    , "notificationEmailAddresses", "Notification For New Requests").ifPresent(field -> diffFields.add(field));
        }
        return diffFields;
    }

    @JsonIgnore
    public boolean hasDataFieldsChanged(CarrierConnectionRequest objectToCompare) {
        if(objectToCompare != null) {
            return !compareDataFields(this.fields, objectToCompare.getFields()).isEmpty();
        }
        return false;
    }

    public LOAFile getLOAFile() {
        return this.loaFile != null ? this.loaFile :
                LOAFile.builder()
                .loaStatus("NOT REQUIRED")
                .build();
    }

    @JsonIgnore
    public DataField getNamedDataField(String fieldName) {
        return this.fields == null ? null :
                this.fields.stream().filter(dField -> dField.getFieldName().equalsIgnoreCase(fieldName))
                .findFirst().orElse(null);
    }

    @JsonIgnore
    public String getNamedDataFieldValue(String fieldName) {
        return this.fields == null ? null :
                this.fields.stream().filter(dField -> dField.getFieldName().equalsIgnoreCase(fieldName))
                        .filter(Objects::nonNull)
                        .map(DataField::getFieldValue)
                        .filter(Objects::nonNull)
                        .findFirst().orElse("");
    }

    @JsonIgnore
    public Integer getCustomerINTTRACompanyId() {
        return Optional.ofNullable(this.customerInfo).map(CompanyInfo::getInttraCompanyId).orElse(null);
    }

    @JsonIgnore
    public Integer getCarrierINTTRACompanyId() {
        return Optional.ofNullable(this.carrierInfo).map(CompanyInfo::getInttraCompanyId).orElse(null);
    }

    @JsonIgnore
    public CarrierConnectionRequestExport buildCarrierConnectionRequestForExport() {
        return CarrierConnectionRequestExport.builder()
                .accountName(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getCompanyName).orElse(""))
                .companyId(getCustomerINTTRACompanyId())
                .requestStatus(Optional.ofNullable(this.status).map(ConnectionRequestStatus::getDisplayValue).orElse(""))
                .lastUpdated(this.lastModifiedDate)
                .daysPending(getDaysPending())
                .govtTaxId(getNamedDataFieldValue(DataField.GOVT_TAX_ID.getFieldName()))
                .countryName(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getCountryName).orElse(""))
                .subDivision(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getSubDivision).orElse(""))
                .address(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getAddress).orElse(""))
                .cityName(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getCityName).orElse(""))
                .postalCode(Optional.ofNullable(this.customerInfo).map(CompanyInfo::getPostCode).orElse(""))
                .carrierName(Optional.ofNullable(this.carrierInfo).map(CompanyInfo::getCompanyName).orElse(""))
                .requestProducts(this.modules.stream().filter(Objects::nonNull).map(ModuleType::getDisplayName).collect(Collectors.toList()))
                .bookingNumber(getNamedDataFieldValue(DataField.BOOKING_NUMBER.getFieldName()))
                .blNumber(getNamedDataFieldValue(DataField.BILL_OF_LADING_NUMBER.getFieldName()))
                .customerNumber(getNamedDataFieldValue(DataField.CUSTOMER_NUMBER.getFieldName()))
                .contractNumber(getNamedDataFieldValue(DataField.CONTRACT_NUMBER.getFieldName()))
                .annualVolume(getNamedDataFieldValue(DataField.TEU_VOLUME.getFieldName()))
                .sharedAlias(getNamedDataFieldValue(DataField.SHARED_ALIAS.getFieldName()))
                .companyAlias(getNamedDataFieldValue(DataField.COMPANY_ALIAS.getFieldName()))
                .requestorFirstName(getNamedDataFieldValue(DataField.REQUESTOR_FIRST_NAME.getDisplayName()))
                .requestorLastName(getNamedDataFieldValue(DataField.REQUESTOR_LAST_NAME.getDisplayName()))
                .requestorContactNumber(getNamedDataFieldValue(DataField.REQUESTOR_CONTACT_NUMBER.getDisplayName()))
                .contactEmail(getNamedDataFieldValue(DataField.CUSTOMER_CONTACT_EMAIL.getDisplayName()))
                .companyReasons(this.mappingStatusReasons == null ? "" : this.mappingStatusReasons.stream().filter(Objects::nonNull).collect(Collectors.joining(", ")))
                .customerComments(getNamedDataFieldValue(DataField.CUSTOMER_COMMENTS.getFieldName()))
                .carrierComments(getNamedDataFieldValue(DataField.CARRIER_COMMENTS.getFieldName()))
                .customFields(getCustomFields().stream().collect(Collectors.toMap(DataField::getDisplayName, DataField::getFieldValue)))
                .build();
    }

    @JsonIgnore
    public Long getDaysPending() {
        if (ConnectionRequestStatusType.PENDING_APPROVAL.equals(this.status.getType()) && this.lastModifiedDate != null) {
            return TimeUnit.MILLISECONDS.toDays(Date.from(Instant.now()).getTime() - lastModifiedDate.getTime());
        }
        return null;
    }

    // Used by UI to for display purposes
    public List<String> getDisplayModules() {
        return this.modules != null && !this.modules.isEmpty() ?
                this.modules.stream().map(ModuleType::getDisplayName).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @JsonIgnore
    public boolean isLoaUploaded() {
        return this.loaId != null && this.loaId > 0;
    }


    @JsonIgnore
    public List<DataField> getCustomFields() {
        return this.fields == null ? Collections.emptyList() : this.fields.stream()
                .filter(Objects::nonNull)
                .filter(df -> DataFieldType.Custom.equals(df.getFieldType()))
                .collect(Collectors.toList());
    }
}
