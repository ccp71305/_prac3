package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationFunction {

    public static final class Code {
        public static final String AIRPORT = "airport";
        public static final String ROAD_TERMINAL = "roadTerminal";
        public static final String RAIL_TERMINAL = "railTerminal";
        public static final String MULTI_MODAL_ICD = "multiModalICD";
        public static final String PORT = "port";
        public static final String POST_EXCH_OFFICE = "postExchangeOffice";
        public static final String FIXED_TRANSPORT_FUNCTIONS = "fixedTransportFunctions";
        public static final String SEAPORT = "seaport";
    }

    private String functionCode;
}
