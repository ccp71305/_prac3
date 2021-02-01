package com.inttra.mercury.visibility.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.model.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class ContainerEventSubmission {
    @ApiModelProperty(value = "SCAC of the Carrier reporting the event, e.g. HLCU for Hapag Lloyd.", required = true)
    private String carrierScac;

    @ApiModelProperty(value = "Unique identifier for Event Type Code.", required = true)
    private String eventTypeCode;

    @ApiModelProperty(value = "Local date or datetime when event occurred", required = true)
    private Date eventDateTime;

    @ApiModelProperty(value = "Location where event occurred.", required = true)
    private Location eventLocation;

    @ApiModelProperty(value = "Equipment Details.", required = true)
    private EquipmentDetail equipmentDetails;

    @ApiModelProperty(value = "References used for matching transaction and notifying associated parties.")
    private Set<Reference> references;

    @ApiModelProperty(value = "Additional recipients to receive event notification. Value should be INTTRA Company ID or Company Alias.")
    private Set<String> recipients;

    @ApiModelProperty(value = "Transportation details for equipment.")
    private TransportationDetail transportationDetails;

    @ApiModelProperty(value = "Comments.")
    private List<String> comments;
}
