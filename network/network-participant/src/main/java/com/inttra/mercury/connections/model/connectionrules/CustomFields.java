package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import com.inttra.mercury.bean.UniqueElements;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder

/**
 * Max of 5 custom fields are allowed for any given participants.
 */
public class CustomFields implements UniqueElements {

    @Valid
    @JsonProperty("field01")
    private CustomField field01;

    @Valid
    @JsonProperty("field02")
    private CustomField field02;

    @Valid
    @JsonProperty("field03")
    private CustomField field03;

    @Valid
    @JsonProperty("field04")
    private CustomField field04;

    @Valid
    @JsonProperty("field05")
    private CustomField field05;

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
        for (CustomField cField : Arrays.asList(field01, field02, field03, field04, field05)
                .stream().filter(Objects::nonNull).collect(Collectors.toList())) {
            dataFieldList.add(cField.buildDataField("customField", ++offsetOrderBy));
        }
        return dataFieldList;
    }
}
