package com.inttra.mercury.cam.excel.supply;

import com.inttra.mercury.cam.core.model.RateType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplyExcelRow {
    static class Column {
        final static int CARRIER_SCAC = 0;
        final static int CONTRACT_ID = 1;
        final static int COMMENTS = 2;
        final static int TRADELANE = 3;
        final static int CARRIER_SERVICE_NAME = 4;
        final static int PORT_OF_LOAD_UNLOC = 5;
        final static int WEEK_YEAR_QUANTITY = 6;
    }

    private String carrierScac;
    private String contractNumber;
    private LocalDate contractFrom;
    private LocalDate contractTo;
    private String comments;
    private String tradeLane;
    private String carrierServiceName;
    private String portOfLoadCode;
    private List<RateTypeWeekQty> weeklyQuantities;

    @Data
    @NoArgsConstructor
    static class RateTypeWeekQty {
        private RateType rateType;
        private Integer yearAndWeek;
        private Integer qty;

        RateTypeWeekQty(RateType rateType, Integer yearAndWeek, Integer qty) {
            this.rateType = rateType;
            this.yearAndWeek = yearAndWeek;
            this.qty = qty;
        }
    }
}
