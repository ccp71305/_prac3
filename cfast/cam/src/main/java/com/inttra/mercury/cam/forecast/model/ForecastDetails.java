package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ForecastDetails {
    final static AllocationPreferenceValidator VALIDATOR = new AllocationPreferenceValidator();
    public static final int CONTROL_OFFICE_MAX = 10;
    public static final int CUSTOMER_PRIORITY_MAX = 3;
    public static final int REQUIRED_TRANSIT_MAX = 5;
    public static final int REQUIRED_FREE_TIME_MAX = 80;
    public static final int REQUIRED_DROP_OFF_MAX = 80;
    public static final int SELLING_RATE_MAX = 150;

    @NotBlank
    private String customerKey;

    private String customerName;

    private String customerAlias;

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

    /**
     * enriched in outbound
     */
    @DynamoDBIgnore
    private String containerTypeDescription;

    /**
     * enriched in outbound
     */
    @DynamoDBIgnore
    private double containerTypeTeuSize;

    /**
     * Comments should have a limit as DDB record is limited in size
     */
    @Size(max = 1024)
    private String comments;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "allocationPreferences")
    private List<AllocationPreference> allocationPreferences;

    /**
     * Additional fields by JAS.
     */
    @Length(max = CONTROL_OFFICE_MAX)
    private String controlOffice;
    @Length(max = CUSTOMER_PRIORITY_MAX)
    private String customerPriority;
    @Valid
    private List<Carrier> carrierExclusion;
    @Length(max = REQUIRED_TRANSIT_MAX)
    private String requiredTransitTime;
    @Length(max = REQUIRED_FREE_TIME_MAX)
    private String requiredFreeTime;
    @Length(max = REQUIRED_DROP_OFF_MAX)
    private String requiredDropOff;
    @Length(max = SELLING_RATE_MAX)
    private String sellingRate;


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
        return allocationPreferences == null ||
                allocationPreferences.stream()
                        .filter(preference -> preference.getRateType() == RateType.NAC)
                        .allMatch(VALIDATOR::hasCarrierAndContract);

    }

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "Allocation preference FAK without carrier should be the last preference.")
    public boolean isFAKAllocationPreferenceWithoutCarrierLastOne() {
        return allocationPreferences == null || VALIDATOR.isFAKWithoutCarrierTheLastOne(allocationPreferences);
    }
}
