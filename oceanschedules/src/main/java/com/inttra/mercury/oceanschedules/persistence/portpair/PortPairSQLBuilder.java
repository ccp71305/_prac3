package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import org.apache.ibatis.jdbc.SQL;

public class PortPairSQLBuilder {

    public String buildPortPairSearchQuery(PortPair portPair) {
        return new SQL() {{
            SELECT("id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, " +
                    "createdDate, createdBy, lastModifiedDate, lastModifiedBy ")
                .FROM("OceanSchedules.CarrierPortPair pp");

              if (!Strings.isNullOrEmpty(portPair.getScac())) {
                  WHERE("pp.scac = #{scac}");
              }

              if (!Strings.isNullOrEmpty(portPair.getLoadPortUnCode())) {
                  WHERE("pp.loadPortUnCode = #{loadPortUnCode}");
              }

              if (!Strings.isNullOrEmpty(portPair.getDestinationPortUnCode())) {
                  WHERE("pp.destinationPortUnCode = #{destinationPortUnCode}");
              }

              if (!Strings.isNullOrEmpty(String.valueOf(portPair.isSupportedByCarrier()))) {
                  WHERE("pp.supportedByCarrier = #{supportedByCarrier}");
              }
          }}.toString();
    }
}
