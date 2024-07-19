package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Address {
    public static final String ERROR_999990 = "999990";

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress01;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress02;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress03;

    @Size(max = 35, message = ERROR_999990)
    private String unstructuredAddress04;

    @Size(max = 35, message = ERROR_999990)
    private String street01;

    @Size(max = 35, message = ERROR_999990)
    private String street02;

    @Size(max = 35, message = ERROR_999990)
    private String city;

    @Size(max = 70, message = ERROR_999990)// changing to max 70 char for ION-3823
    private String state;

    @Size(max = 17, message = ERROR_999990)
    private String postalCode;

    @Valid
    private Country country;
    
    // Utility methods needed for address line formatting in outbound
    
    public boolean addressHasCompleteAddressLines(){
        if((allLinesComplete()) ||
            // all 1st five address lines have complete words        
            (firstFiveAddressLinesComplete() && checkIfAddressLineIsEmpty(getStreet02())) ||
            // all 1st four address lines have complete words
            (firstFourAddressLinesComplete() && checkIfAddressLineIsEmpty(getStreet01()) && checkIfAddressLineIsEmpty(getStreet02())) ||
            // all 1st three address lines have complete words
            (firstThreeAddressLinesComplete() && lastThreeAddressLinesEmpty()) ||
            // only 1st two address lines have complete words
            (firstTwoAddressLinesComplete() && lastFourAddressLinesEmpty()))
        {
            return true;
        }else{
            return false;
        }
    }
    
    public boolean allLinesComplete(){
        return firstFiveAddressLinesComplete() && checkIfAddressLineIsComplete(getStreet02());
    }
    
    public boolean firstFiveAddressLinesComplete(){
        return firstFourAddressLinesComplete() && checkIfAddressLineIsComplete(getStreet01());
    }
    
    public boolean firstFourAddressLinesComplete(){
        return firstThreeAddressLinesComplete() && checkIfAddressLineIsComplete(getUnstructuredAddress04());
    }
    
    public boolean firstThreeAddressLinesComplete(){
        return firstTwoAddressLinesComplete() && checkIfAddressLineIsComplete(getUnstructuredAddress03());
    }
    
    public boolean firstTwoAddressLinesComplete(){
        return checkIfAddressLineIsComplete(getUnstructuredAddress01()) && checkIfAddressLineIsComplete(getUnstructuredAddress02());
    }
    
    public boolean lastThreeAddressLinesEmpty(){
        return checkIfAddressLineIsEmpty(getUnstructuredAddress04()) && checkIfAddressLineIsEmpty(getStreet01()) && checkIfAddressLineIsEmpty(getStreet02());
    }
    
    public boolean lastFourAddressLinesEmpty(){
        return checkIfAddressLineIsEmpty(getUnstructuredAddress03()) && lastThreeAddressLinesEmpty();
    }
    
    public boolean checkIfAddressLineIsComplete(String addressLine){
        return StringUtils.isNotBlank(addressLine) && addressLine.length() == 35;
    }
    
    public boolean checkIfAddressLineIsEmpty(String addressLine){
        return StringUtils.isEmpty(addressLine);
    }
}
