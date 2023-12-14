package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.bean.UniqueElements;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder

/**
 * Max of 5 custom fields are allowed for any given participants.
 */
public class CustomFields implements UniqueElements {

    private static final String PIPELINE_DELIMITER = "\\|";

    public static final String CUSTOM_FIELD_NUMBER_01 = "F01";
    public static final String CUSTOM_FIELD_NUMBER_02 = "F02";
    public static final String CUSTOM_FIELD_NUMBER_03 = "F03";
    public static final String CUSTOM_FIELD_NUMBER_04 = "F04";
    public static final String CUSTOM_FIELD_NUMBER_05 = "F05";


    @Valid
    private CustomField field01;

    @Valid
    private CustomField field02;

    @Valid
    private CustomField field03;

    @Valid
    private CustomField field04;

    @Valid
    private CustomField field05;

    @JsonIgnore
    public static CustomFieldsBuilder builderFromNetworkParticipantAttributes(List<NetworkParticipantAttribute> networkParticipantAttributeList) {
        CustomFieldsBuilder customFieldsBuilder = new CustomFieldsBuilder();
        buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_01, networkParticipantAttributeList)
                .ifPresent(custField -> customFieldsBuilder.field01(custField));
        buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_02, networkParticipantAttributeList)
                .ifPresent(custField -> customFieldsBuilder.field02(custField));
        buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_03, networkParticipantAttributeList)
                .ifPresent(custField -> customFieldsBuilder.field03(custField));
        buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_04, networkParticipantAttributeList)
                .ifPresent(custField -> customFieldsBuilder.field04(custField));
        buildCustomFieldFromParticipantAttribute(CUSTOM_FIELD_NUMBER_05, networkParticipantAttributeList)
                .ifPresent(custField -> customFieldsBuilder.field05(custField));

        return customFieldsBuilder;
    }

    @JsonIgnore
    public boolean hasFieldsDefined() {
        return field01 != null || field02 != null || field03 != null || field04 != null || field05 != null;
     }

    @Override
    @JsonIgnore
    public boolean isUnique() {
        if(hasFieldsDefined()) {
            List<String> displayNameList = Arrays.asList(field01, field02, field03, field04, field05).stream()
                    .filter(Objects::nonNull)
                    .map(CustomField::getDisplayName)
                    .filter(dName -> !Strings.isNullOrEmpty(dName))
                    .map(dName -> dName.toLowerCase().trim())
                    .collect(Collectors.toList());
            return displayNameList.stream().distinct().count() == displayNameList.size();
        }
        return true;
    }

    @JsonIgnore
    public List<DataField> getCustomDataFields(int offsetOrderBy) {
        List<DataField> dataFieldList = new ArrayList<>();
        int index = 0;
        for (CustomField cField : Arrays.asList(field01, field02, field03, field04, field05)
                .stream().filter(Objects::nonNull).collect(Collectors.toList())) {
            dataFieldList.add(cField.buildDataField("customField" + String.valueOf(++index), ++offsetOrderBy));
        }
        return dataFieldList;
    }

    @JsonIgnore
    public List<NetworkParticipantAttribute> getNetworkParticipantAttributeList(int networkParticipantId) {
        List<NetworkParticipantAttribute> resultList = new ArrayList<>();
        resultList.add(this.field01 == null ? null : field01.buildParticipantAttribute(networkParticipantId, CUSTOM_FIELD_NUMBER_01));
        resultList.add(this.field02 == null ? null : field02.buildParticipantAttribute(networkParticipantId, CUSTOM_FIELD_NUMBER_02));
        resultList.add(this.field03 == null ? null : field03.buildParticipantAttribute(networkParticipantId, CUSTOM_FIELD_NUMBER_03));
        resultList.add(this.field04 == null ? null : field04.buildParticipantAttribute(networkParticipantId, CUSTOM_FIELD_NUMBER_04));
        resultList.add(this.field05 == null ? null : field05.buildParticipantAttribute(networkParticipantId, CUSTOM_FIELD_NUMBER_05));
        return resultList.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    @JsonIgnore
    private static Optional<CustomField> buildCustomFieldFromParticipantAttribute(String numberedFieldPattern,  List<NetworkParticipantAttribute> participantAttributeList) {
        if(participantAttributeList != null && !participantAttributeList.isEmpty()) {
            return participantAttributeList.stream()
                    .filter(pAttribute -> numberedFieldPattern.equalsIgnoreCase(getCustomFieldNumberFromParticipantAttribute(pAttribute)))
                    .map(pAttribute -> {
                        return CustomField.builder()
                                .id(pAttribute.getId())
                                .displayName(getCustomFieldDisplayNameFromParticipantAttribute(pAttribute))
                                .createdDate(pAttribute.getCreatedDate())
                                .createdBy(pAttribute.getCreatedBy())
                                .lastModifiedDate(pAttribute.getLastModifiedDate())
                                .lastModifiedBy(pAttribute.getLastModifiedBy())
                                .build();
                    })
                    .findFirst();

        }
        return Optional.empty();
    }

    /**
     * NetworkAttribute value for Custom Field will be contain "F0(n)|$displayName" in DB where n represents the fieldNumber
     * n ranges from 1 to 5
     * @param networkParticipantAttribute
     * @return
     */
    @JsonIgnore
    private static String getCustomFieldNumberFromParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        if(networkParticipantAttribute != null && !Strings.isNullOrEmpty(networkParticipantAttribute.getValue())) {
            String[] tempValues = networkParticipantAttribute.getValue().split(PIPELINE_DELIMITER);
            if(tempValues != null && tempValues.length > 1 ) {
                return tempValues[0];
            }
        }
        return null;
    }

    /**
     * NetworkAttribute value for Custom Field will be contain "F0(n)|$displayName" in DB where n represents the fieldNumber
     * n ranges from 1 to 5
     * @param networkParticipantAttribute
     * @return
     */
    @JsonIgnore
    private static String getCustomFieldDisplayNameFromParticipantAttribute(NetworkParticipantAttribute networkParticipantAttribute) {
        if(networkParticipantAttribute != null && !Strings.isNullOrEmpty(networkParticipantAttribute.getValue())) {
            String[] tempValues = networkParticipantAttribute.getValue().split(PIPELINE_DELIMITER);
            if(tempValues != null && tempValues.length > 1 ) {
                return tempValues[1];
            }
        }
        return null;
    }
}
