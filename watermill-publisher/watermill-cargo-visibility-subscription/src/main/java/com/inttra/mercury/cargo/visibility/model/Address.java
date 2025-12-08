package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkservices.geography.model.Country;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Address {

    private String unstructuredAddress01;

    private String unstructuredAddress02;

    private String unstructuredAddress03;

    private String unstructuredAddress04;

    private String street01;

    private String street02;

    private String city;

    private String state;

    private String postalCode;

    @Valid
    private Country country;

    // Utility methods needed for address line formatting in outbound

    public boolean addressHasCompleteAddressLines() {
        return (allLinesComplete()) ||
                // all 1st five address lines have complete words
                (firstFiveAddressLinesComplete() && checkIfAddressLineIsEmpty(getStreet02())) ||
                // all 1st four address lines have complete words
                (firstFourAddressLinesComplete() && checkIfAddressLineIsEmpty(getStreet01()) && checkIfAddressLineIsEmpty(getStreet02())) ||
                // all 1st three address lines have complete words
                (firstThreeAddressLinesComplete() && lastThreeAddressLinesEmpty()) ||
                // only 1st two address lines have complete words
                (firstTwoAddressLinesComplete() && lastFourAddressLinesEmpty());
    }

    public boolean allLinesComplete() {
        return firstFiveAddressLinesComplete() && checkIfAddressLineIsComplete(getStreet02());
    }

    public boolean firstFiveAddressLinesComplete() {
        return firstFourAddressLinesComplete() && checkIfAddressLineIsComplete(getStreet01());
    }

    public boolean firstFourAddressLinesComplete() {
        return firstThreeAddressLinesComplete() && checkIfAddressLineIsComplete(getUnstructuredAddress04());
    }

    public boolean firstThreeAddressLinesComplete() {
        return firstTwoAddressLinesComplete() && checkIfAddressLineIsComplete(getUnstructuredAddress03());
    }

    public boolean firstTwoAddressLinesComplete() {
        return checkIfAddressLineIsComplete(getUnstructuredAddress01()) && checkIfAddressLineIsComplete(getUnstructuredAddress02());
    }

    public boolean lastThreeAddressLinesEmpty() {
        return checkIfAddressLineIsEmpty(getUnstructuredAddress04()) && checkIfAddressLineIsEmpty(getStreet01()) && checkIfAddressLineIsEmpty(getStreet02());
    }

    public boolean lastFourAddressLinesEmpty() {
        return checkIfAddressLineIsEmpty(getUnstructuredAddress03()) && lastThreeAddressLinesEmpty();
    }

    public boolean checkIfAddressLineIsComplete(String addressLine) {
        return StringUtils.isNotBlank(addressLine) && addressLine.length() == 35;
    }

    public boolean checkIfAddressLineIsEmpty(String addressLine) {
        return StringUtils.isEmpty(addressLine);
    }
}
