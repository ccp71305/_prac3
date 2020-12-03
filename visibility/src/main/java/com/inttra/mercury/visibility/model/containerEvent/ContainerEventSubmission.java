package com.inttra.mercury.visibility.model.containerEvent;

import com.inttra.mercury.visibility.model.Date;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class ContainerEventSubmission {
    private String carrierScac;
    private String eventTypeCode;
    private Date eventDateTime;
    private Location eventLocation;
    private EquipmentDetail equipmentDetails;
    private Set<Reference> references;
    private Set<String> recipients;
    private TransportationDetail transportationDetails;
    private List<String> comments;
}
