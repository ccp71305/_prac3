package com.inttra.mercury.visibility.inbound.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EdiContainerEvent {
    private String ediId;
    private DataSourceType dataSourceType;
    private String transactionControlNumber;
    private String interchangeDate;
    private String interchangeTime;
    private String messageIdentifier;
    private String messageFunction;
    private Date messageDate;
    private List<Participant> participants;
    private List<Reference> references;
    private String eventCode;
    private Date eventDate;
    private String comment;
    private Location eventLocation;
    private Transportation transportation;
    private EquipmentDetail equipmentDetail;
    private String grossWeight;
}
