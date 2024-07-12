package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.constraints.StringCollectionPattern;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class ContainerEventSubmission {
    @ApiModelProperty(value = "Datetime the message was created", hidden = true)
    private Date transactionCreateDate = new Date(DateFormat.CCYYMMDDHHMMSS.toString(LocalDateTime.now(Clock.systemUTC())),DateFormat.CCYYMMDDHHMMSS);

    @ApiModelProperty(value = "SCAC of the Carrier reporting the event, e.g. HLCU for Hapag Lloyd.", required = true)
    private String carrierScac;

    @ApiModelProperty(value = "Unique identifier for Event Type Code.", required = true)
    private String eventTypeCode;

    @ApiModelProperty(value = "Local date or datetime when event occurred", required = true)
    private Date eventDateTime;

    @Valid
    @ApiModelProperty(value = "Location where event occurred.", required = true)
    private Location eventLocation;

    @Valid
    @ApiModelProperty(value = "Equipment Details.", required = true)
    private EquipmentDetail equipmentDetails;

    @Valid
    @ApiModelProperty(value = "References used for matching transaction and notifying associated parties.", required = true)
    private Set<Reference> references;

    @StringCollectionPattern(max = 35, message = "One or more recipients exceed max size")
    @ApiModelProperty(value = "Additional recipients to receive event notification. Value should be INTTRA Company ID or Company Alias.")
    private Set<String> recipients;

    @Valid
    @ApiModelProperty(value = "Transportation details for equipment.")
    private TransportationDetail transportationDetails;

    @StringCollectionPattern(max = 512, message = "One or more comments exceed max size")
    @ApiModelProperty(value = "Comments.")
    private List<String> comments;

    @ApiModelProperty(value = "Channel in which the Container Event was submitted to INTTRA (API/EDI/WATERMILL)", hidden = true)
    private Channel channel;

    @ApiModelProperty(value = "Provider of the container event", hidden = true)
    private String provider;

    @ApiModelProperty(value = "Flag to indicate the if the container event is a premium event", hidden = true)
    private Boolean premiumEvent;
}
