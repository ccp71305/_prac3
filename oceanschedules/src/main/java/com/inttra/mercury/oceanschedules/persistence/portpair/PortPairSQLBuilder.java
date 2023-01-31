package com.inttra.mercury.oceanschedules.persistence.portpair;

import org.apache.commons.lang3.StringUtils;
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

              if (StringUtils.isNotBlank(scac)) {
                  WHERE("pp.scac = #{scac}");
              }

            if (StringUtils.isNotBlank(loadPortUnCode)) {
                  WHERE("pp.loadPortUnCode = #{loadPortUnCode}");
              }

            if (StringUtils.isNotBlank(destinationPortUnCode)) {
                  WHERE("pp.destinationPortUnCode = #{destinationPortUnCode}");
              }

              if (supportedByCarrier != null) {
                  WHERE("pp.supportedByCarrier = #{supportedByCarrier}");
              }
          }}.toString();
    }
}
