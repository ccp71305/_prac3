package com.inttra.mercury.cam.excel.forecast;

import lombok.Data;
import lombok.Value;

import java.util.List;
import java.util.Map;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;

@Data
public class ForecastExcelRow {

    public static class Column {
        public final static int CUSTOMER_NAME = 0;
        public final static int CUSTOMER_ALIAS = 1;
        public final static int PORT_OF_LOAD = 2;
        public final static int PORT_OF_DISCHARGE = 3;

        public final static int AP_START_COLUMN = 4;
        public final static int AP_COLUMN_AMOUNT = 4;
        public final static int AP_RATE_TYPE = 0;
        public final static int AP_CARRIER = 1;
        public final static int AP_CONTRACT = 2;
        public final static int AP_PREFERRED_SERVICE = 3;

        public final static int COMMENTS = 16;
        public final static int CONTAINER_TYPE = 17;
        public final static int WEEK_YEAR_QUANTITY = 18; //till Integer.MAX
    }

    private String customerName;

    private String customerAlias;

    private String portOfLoad;

    private String portOfDischarge;

    private List<AllocationPreference> allocationPreferences = emptyList();

    private String comments;

    private String containerType;

    private Map<String, String> weekYearQuantity = emptyMap();

    @Value
    public static class AllocationPreference {
        private String rateType;

        private String carrierScac;

        private String contractNumber;

        private String contractEffectiveFrom;

        private String contractEffectiveTo;

        private String preferredService;
    }
}
