package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSupplierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.*;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Equipment {
    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    private Integer count;

    private boolean identifierIsActual;

    @Size(max = 17, message = ERROR_999990)
    private String identifierValue;

    private EquipmentSizeCode equipmentSizeCode;

    @Size(max = 35, message = ERROR_999990)
    private String supplierType;

    @Size(max = 35, message = ERROR_999990)
    private String serviceType;

    private Boolean fullIndicator;

    @Valid
    private Weight netWeight;

    @Valid
    private Volume netVolume;

    @Valid
    private AirFlow airFlow;

    //covers oxygen,Nitrogen,CO2 and Humidity
    @Valid
    private List<Atmosphere> atmosphere;

    private boolean nonActiveReefer;

    @Valid
    private Temperature temperature;

    @Valid
    private ReeferHandling reeferHandling;

    @Valid
    private List<EquipmentReference> references = new ArrayList<>();

    @Valid
    @StringListPattern(max = 1024 , message = ERROR_999990)
    private List<String> comments = new ArrayList<>();

    @Valid
    private SpecialServices specialServices;

    @Valid
    private OutOfGaugeDetails equipmentOutOfGaugeDetails;

    @Valid
    private EquipmentHaulage haulage;

    @ApiModelProperty(value = "Date and time when the container was fumigated.")
    private Date fumigationDateAndTime;

    @ApiModelProperty(value = "Type and amount of Fumigant used. ")
    @Size(max = 35, message = ERROR_999990)
    private String fumigationTypeAndAmount;

    @JsonIgnore
    public EquipmentSupplierType calcSupplierType() {
        return Arrays.stream(EquipmentSupplierType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.supplierType))
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public ServiceType calcServiceType() {
        return Arrays.stream(ServiceType.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.serviceType))
                .findFirst()
                .orElse(null);
    }

    /**
     * Used by email template
     */
    @JsonIgnore
    @DynamoDBIgnore
    public Map<String, List<EquipmentReference>> getSplittedEquipmentReference() {
        if(this.references != null) {
            return this.references.stream()
                    .collect(Collectors.toMap(
                            r -> r.getEquipmentReferenceType(), // key mapper
                            r -> new ArrayList<EquipmentReference>() {{ // value mapper
                                add(r);
                            }},
                            (r1, r2) -> {  // merge if key is same
                                r1.addAll(r2);
                                return r1;
                            })
                    );
        } else {
            return Collections.emptyMap();
        }
    }
}
