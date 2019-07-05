package com.inttra.mercury.oceanschedules.client.external.cma.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PortDetails {
    private PointDetails point;
    private TerminalDetails terminal;
    private Object callId;
    private String date;
    private String dateGmt;
    private String portCutoffDate;
    private String portCutoffDateGmt;
    private String vgmCutoffDate;
    private String vgmCutoffDateGmt;
    private String customsCutoffDate;
    private String customsCutoffDateGmt;
}
