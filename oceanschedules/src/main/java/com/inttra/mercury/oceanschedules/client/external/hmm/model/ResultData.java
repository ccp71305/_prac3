package com.inttra.mercury.oceanschedules.client.external.hmm.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResultData {
    private String globaRouteMapNo;
    private String loadingPortName;
    private String loadingPortCode;
    private String loadingTerminalName;
    private String loadingTerminalCode;
    private String vesselOperatorName;
    private String departureDate;
    private String transshipPortName;
    private String transshipPortCode;
    private String transshipTerminalName;
    private String transshipTerminalCode;
    private String arrivalDate;
    private String dischargePortName;
    private String dischargePortCode;
    private String dischargeTerminalName;
    private String dischargeTerminalCode;
    private Integer totalTransitDay;
    private String porFacilityName;
    private String porFacilityCode;
    private String deliveryFacilityName;
    private String deliveryFaciltyCode;
    private String inlandCutOffTime;
    private String cargoCutOffTime;
    private String docuCutOffTime;
    private InLand outboundInland;
    private List<Vessel> vessel;
    private InLand inboundInland;
}
