package com.inttra.mercury.oceanschedules.process.common.model.external.hapaglloyd;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Leg {
    private int sequenceNumber;
    private String modeOfTransport;
    private String vesselOperatorSMDGLinerCode;
    private String vesselIMONumber;
    private String vesselName;
    private String carrierServiceName;
    private String universalServiceReference;
    private String carrierServiceCode;
    private String universalImportVoyageReference;
    private String universalExportVoyageReference;
    private String carrierImportVoyageNumber;
    private String carrierExportVoyageNumber;
    private PlaceOfReceipt departure;
    private PlaceOfDelivery arrival;
}
