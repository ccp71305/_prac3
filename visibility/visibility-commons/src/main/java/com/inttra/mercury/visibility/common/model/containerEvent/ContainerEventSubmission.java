package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.constraints.StringCollectionPattern;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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

    @StringCollectionPattern(max = 70, message = "One or more comments exceed max size")
    @ApiModelProperty(value = "Comments.")
    private List<String> comments;

    /**
     * Ensure all field values are in UPPERCASE
     */
    public void toUpper() {
        if (this.carrierScac != null) {
            this.carrierScac = this.carrierScac.toUpperCase();
        }
        if (this.eventTypeCode != null) {
            this.eventTypeCode = this.eventTypeCode.toUpperCase();
        }
        if (this.eventLocation != null) {
            if (this.eventLocation.getIdentifierValue() != null) {
                this.eventLocation.setIdentifierValue(this.eventLocation.getIdentifierValue().toUpperCase());
            }
            if (this.eventLocation.getName() != null) {
                this.eventLocation.setName(this.eventLocation.getName().toUpperCase());
            }
        }

        if (this.equipmentDetails != null) {
            if (this.equipmentDetails.getEquipmentReference() != null) {
                this.equipmentDetails.setEquipmentReference(this.equipmentDetails.getEquipmentReference().toUpperCase());
            }
            if (this.equipmentDetails.getEquipmentSizeTypeCode() != null) {
                this.equipmentDetails.setEquipmentSizeTypeCode(this.equipmentDetails.getEquipmentSizeTypeCode().toUpperCase());
            }
            if (this.equipmentDetails.getSealNumbers() != null) {
                this.equipmentDetails.setSealNumbers(
                        this.equipmentDetails.getSealNumbers()
                                .stream()
                                .filter(Objects::nonNull)
                                .map(String::toUpperCase)
                                .collect(Collectors.toSet())
                );
            }
        }

        if (this.references != null) {
            this.references.forEach(reference -> {
                if (reference != null && reference.getReferenceValue() != null) {
                    reference.setReferenceValue(reference.getReferenceValue().toUpperCase());
                }
            });
        }

        if (this.recipients != null) {
            this.recipients = this.recipients
                            .stream()
                            .filter(Objects::nonNull)
                            .map(String::toUpperCase)
                            .collect(Collectors.toSet());
        }
        if (this.transportationDetails != null) {
            if (this.transportationDetails.getVoyageNumber() != null) {
                this.transportationDetails.setVoyageNumber(this.transportationDetails.getVoyageNumber().toUpperCase());
            }

            if (this.transportationDetails.getVesselDetails() != null) {
                VesselDetail vesselDetail = this.transportationDetails.getVesselDetails();
                if (vesselDetail.getVesselName() != null) {
                    vesselDetail.setVesselName(vesselDetail.getVesselName().toUpperCase());
                }
                if (vesselDetail.getImoNumber() != null) {
                    vesselDetail.setImoNumber(vesselDetail.getImoNumber().toUpperCase());
                }
                if (vesselDetail.getMmsiNumber() != null) {
                    vesselDetail.setMmsiNumber(vesselDetail.getMmsiNumber().toUpperCase());
                }
                if (vesselDetail.getVesselOperator() != null) {
                    vesselDetail.setVesselOperator(vesselDetail.getVesselOperator().toUpperCase());
                }
                if (vesselDetail.getVesselCountryFlag() != null) {
                    vesselDetail.setVesselCountryFlag(vesselDetail.getVesselCountryFlag().toUpperCase());
                }
            }

            if (this.transportationDetails.getTransportationLocations() != null) {
                this.transportationDetails.getTransportationLocations().forEach(transportationLocation -> {
                    if (transportationLocation != null) {
                        if (transportationLocation.getIdentifierValue() != null) {
                            transportationLocation.setIdentifierValue(transportationLocation.getIdentifierValue().toUpperCase());
                        }
                        if (transportationLocation.getName() != null) {
                            transportationLocation.setName(transportationLocation.getName().toUpperCase());
                        }
                    }
                });
            }
        }

        if (this.comments != null) {
            this.comments = this.comments
                    .stream()
                    .filter(Objects::nonNull)
                    .map(String::toUpperCase)
                    .collect(Collectors.toList());
        }
    }
}
