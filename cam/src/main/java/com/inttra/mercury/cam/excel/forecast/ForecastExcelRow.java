package com.inttra.mercury.cam.excel.forecast;

import lombok.Data;

import java.util.Map;

@Data
public class ForecastExcelRow {

    public static class Column {
        public final static int CUSTOMER_NAME = 0;
        public final static int CUSTOMER_ALIAS = 1;
        public final static int PORT_OF_LOAD = 2;
        public final static int PORT_OF_DISCHARGE = 3;

        public final static int AP1_RATE_TYPE = 4;
        public final static int AP1_CARRIER = 5;
        public final static int AP1_CONTRACT = 6;
        public final static int AP1_PREFERRED_SERVICE = 7;

        public final static int AP2_RATE_TYPE = 8;
        public final static int AP2_CARRIER = 9;
        public final static int AP2_CONTRACT = 10;
        public final static int AP2_PREFERRED_SERVICE = 11;

        public final static int AP3_RATE_TYPE = 12;
        public final static int AP3_CARRIER = 13;
        public final static int AP3_CONTRACT = 14;
        public final static int AP3_PREFERRED_SERVICE = 15;

        public final static int COMMENTS = 16;
        public final static int CONTAINER_TYPE = 17;
        public final static int WEEK_YEAR_QUANTITY = 18; //till Integer.MAX
    }

    private String customerName;

    private String customerAlias;

    private String portOfLoad;

    private String portOfDischarge;

    private String ap1RateType;

    private String ap1CarrierScac;

    private String ap1ContractNumber;

    private String ap1ContractEffectiveFrom;

    private String ap1ContractEffectiveTo;

    private String ap1PreferredService;

    private String ap2RateType;

    private String ap2CarrierScac;

    private String ap2ContractNumber;

    private String ap2ContractEffectiveFrom;

    private String ap2ContractEffectiveTo;

    private String ap2PreferredService;

    private String ap3RateType;

    private String ap3CarrierScac;

    private String ap3ContractNumber;

    private String ap3ContractEffectiveFrom;

    private String ap3ContractEffectiveTo;

    private String ap3PreferredService;

    private String comments;

    private String containerType;

    private Map<String, String> weekYearQuantity;
}
