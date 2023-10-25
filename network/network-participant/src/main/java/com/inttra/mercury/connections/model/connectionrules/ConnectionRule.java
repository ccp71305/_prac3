package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.google.common.base.Supplier;
import com.inttra.mercury.connections.model.ObjectComparison;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.util.CollectionSupport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionRule extends ObjectComparison<ConnectionRule> {

    private String ruleId;

    private int networkParticipantId;

    @NotBlank(message = "Rule name cannot be blank")
    private String ruleName;

    @Size(min = 1)
    private List<DataField> fields;

    private List<ConnectionRuleCountry> countriesWhereRulesApplied;

    private boolean sendNotificationForNewRequests;

    @Size(max = 6, message = "Max of 6 email address can be added to notification.")
    private List<String> notificationEmailAddresses;

    @JsonIgnore
    private String notificationEmailAddressesAsString;

    private String auditTrailId;

    private boolean active;

    @Override
    @JsonIgnore
    public List<Field> getDifference(ConnectionRule objectToCompare) {
        List<Field> diffFields = new ArrayList<>();
        if(objectToCompare != null) {
            compareField(this.ruleName, objectToCompare.getRuleName(), "ruleName", "Rule Name").ifPresent(field -> diffFields.add(field));
            diffFields.addAll(compareDataFields(this.fields, objectToCompare.getFields()));
            diffFields.addAll(compareDataFields(this.countriesWhereRulesApplied, objectToCompare.getCountriesWhereRulesApplied()));
            compareField(this.sendNotificationForNewRequests, objectToCompare.isSendNotificationForNewRequests()
                    , "sendNotificationForNewRequests", "Notification For New Requests").ifPresent(field -> diffFields.add(field));
            compareField(this.active, objectToCompare.isActive()
                    , "active", "Is Active").ifPresent(field -> diffFields.add(field));
        }

        return diffFields;
    }

    @JsonIgnore
    public String getNotificationEmailAddressesAsString() {
        return String.join(",", this.notificationEmailAddresses == null ? Collections.emptyList() : this.notificationEmailAddresses);
    }

    public List<String> getNotificationEmailAddresses() {
        if((this.notificationEmailAddresses == null || this.notificationEmailAddresses.isEmpty()) &&
                !Strings.isNullOrEmpty(this.notificationEmailAddressesAsString)) {
            this.notificationEmailAddresses = Arrays.stream(this.notificationEmailAddressesAsString.split(",")).map(x-> x.trim()).collect(Collectors.toList());
        }
        return this.notificationEmailAddresses;
    }

    @JsonIgnore
    public boolean matchesCustomerRegisteredAddress(Supplier<Optional<Country>> customerRegisteredAddress) {
        if(this.countriesWhereRulesApplied == null || this.countriesWhereRulesApplied.isEmpty()) {
            return false;
        }
        List<Integer> countryIdList = this.countriesWhereRulesApplied.stream().map(ConnectionRuleCountry::getId).collect(Collectors.toList());
        return customerRegisteredAddress.get().map(regCountry -> CollectionSupport.collectionHas(countryIdList, regCountry.getId())).orElse(false);
    }

    @JsonIgnore
    public List<DataField> getStaticDataFields() {
        return this.fields == null ? Collections.emptyList() :
                this.fields.stream().filter(dField -> DataFieldType.Static.equals(dField.getFieldType())).collect(Collectors.toList());
    }

    @JsonIgnore
    public List<DataField> getCustomDataFields() {
        return this.fields == null ? Collections.emptyList() :
                this.fields.stream().filter(dField -> DataFieldType.Custom.equals(dField.getFieldType())).collect(Collectors.toList());
    }

    @JsonIgnore
    public boolean matchesCustomerRegisteredAddress(CompanyInfo customerCompanyInfo) {
        if(this.countriesWhereRulesApplied == null || this.countriesWhereRulesApplied.isEmpty() || customerCompanyInfo == null) {
            return false;
        }

        List<String> countryList = this.countriesWhereRulesApplied.stream().map(ConnectionRuleCountry::getName).collect(Collectors.toList());
        return CollectionSupport.collectionHas(countryList, customerCompanyInfo.getCountryName());
    }
}
