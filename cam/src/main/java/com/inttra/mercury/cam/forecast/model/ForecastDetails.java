package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.function.Predicate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForecastDetails {
    /**
     * Customer participant id chosen from connections. Required
     */
    @Min(1)
    private int customerParticipantId;

    private String customerName;

    @Valid
    @NotNull
    private Seaport portOfLoad;

    @Valid
    @NotNull
    private Seaport portOfDischarge;

    /**
     * Container Type unique code. Required
     */
    @NotBlank
    private String containerType;

    private String containerTypeDescription;

    /**
     * Comments should have a limit as DDB record is limited in size
     */
    @Size(max = 1024)
    private String comments;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "allocationPreferences")
    private List<AllocationPreference> allocationPreferences;

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "Port of Load and Port of Discharge cannot be same")
    public boolean isPortOfLoadAndPortOfDischargeDifferent() {
        if (portOfLoad != null && portOfDischarge != null) {
            return portOfLoad.getLocationId() != portOfDischarge.getLocationId();
        }
        return true;
    }

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "Contract or carrier missing for one of NAC allocation preferences")
    public boolean isNACAllocationPreferenceValid() {
        if (allocationPreferences != null) {
            final Predicate<AllocationPreference> isNACType = ap -> RateType.NAC.equals(ap.getRateType());
            final Predicate<AllocationPreference> noParticipant = ap -> ap.getCarrierParticipantId() == null;
            final Predicate<AllocationPreference> noContract = ap -> StringUtils.isBlank(ap.getContractId());
            final boolean invalidEntryFound = allocationPreferences.stream()
                    .filter(isNACType)
                    .anyMatch(ap -> noParticipant.or(noContract).test(ap));
            return !invalidEntryFound;
        }
        return true;
    }

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "Allocation preference FAK without carrier should be the last preference.")
    public boolean isFAKAllocationPreferenceWithoutCarrierLastOne() {
        if (allocationPreferences != null) {
            final Predicate<AllocationPreference> fakAllocationWithNoCarrier = ap -> RateType.FAK.equals(ap.getRateType()) && (ap.getCarrierParticipantId() == null);
            final Predicate<Integer> notLastElement = index -> index < allocationPreferences.size();
            
            int index = 0;
            for (AllocationPreference ap : allocationPreferences) {
                index++;
                if (fakAllocationWithNoCarrier.test(ap) && notLastElement.test(index)) {
                    return false;
                }
            }
        }
        return true;
    }
}
