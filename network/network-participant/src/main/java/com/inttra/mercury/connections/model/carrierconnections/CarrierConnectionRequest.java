package com.inttra.mercury.connections.model.carrierconnections;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.ObjectComparison;
import com.inttra.mercury.connections.model.connectionrules.DataField;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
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
            diffFields.addAll(compareDataFields(Collections.singletonList(this.status), Collections.singletonList(objectToCompare.status)));
            diffFields.addAll(compareDataFields(this.fields, objectToCompare.getFields()));
            compareField(this.modules, objectToCompare.modules, "serviceModules", "Service Modules").ifPresent(field -> diffFields.add(field));
            compareField(this.active, objectToCompare.isActive()
                    , "active", "Is Active").ifPresent(field -> diffFields.add(field));
            compareField(this.notificationEmailAddresses, objectToCompare.notificationEmailAddresses
                    , "notificationEmailAddresses", "Notification For New Requests").ifPresent(field -> diffFields.add(field));
            compareField(this.loaFile, objectToCompare.loaFile, "loa", "LOA Details").ifPresent(field -> diffFields.add(field));
        }
        return diffFields;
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
                        .map(DataField::getFieldValue)
                        .findFirst().orElse(null);
    }

    @JsonIgnore
    public Integer getCustomerINTTRACompanyId() {
        return Optional.ofNullable(this.customerInfo).map(CompanyInfo::getInttraCompanyId).orElse(null);
    }

    @JsonIgnore
    public Integer getCarrierINTTRACompanyId() {
        return Optional.ofNullable(this.carrierInfo).map(CompanyInfo::getInttraCompanyId).orElse(null);
    }
}
