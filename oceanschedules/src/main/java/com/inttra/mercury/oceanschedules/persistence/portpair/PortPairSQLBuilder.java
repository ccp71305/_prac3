package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.google.common.base.Strings;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

public class PortPairSQLBuilder {

    public String buildPortPairSearchQuery(@Param("scac") String scac,
                                           @Param("loadPortUnCode") String loadPortUnCode,
                                           @Param("destinationPortUnCode") String destinationPortUnCode,
                                           @Param("supportedByCarrier") Boolean supportedByCarrier) {
        return new SQL() {{
            SELECT("id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, " +
                    "createdDate, createdBy, lastModifiedDate, lastModifiedBy, " +
                    " requestPayload, processDate, processStatus, errorMessage ")
                .FROM("OceanSchedules.CarrierPortPair pp");

              if (!Strings.isNullOrEmpty(scac)) {
                  WHERE("pp.scac = #{scac}");
              }

              if (!Strings.isNullOrEmpty(loadPortUnCode)) {
                  WHERE("pp.loadPortUnCode = #{loadPortUnCode}");
              }

              if (!Strings.isNullOrEmpty(destinationPortUnCode)) {
                  WHERE("pp.destinationPortUnCode = #{destinationPortUnCode}");
              }

              if (supportedByCarrier != null) {
                  WHERE("pp.supportedByCarrier = #{supportedByCarrier}");
              }
          }}.toString();
    }
}
