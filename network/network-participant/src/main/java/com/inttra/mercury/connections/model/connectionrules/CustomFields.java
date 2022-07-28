package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder

/**
 * Max of 5 custom fields are allowed for any given participants.
 */
public class CustomFields {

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
    public boolean hasFieldsDefined() {
        return field01 != null || field02 != null || field03 != null || field04 != null || field05 != null;
     }
}
