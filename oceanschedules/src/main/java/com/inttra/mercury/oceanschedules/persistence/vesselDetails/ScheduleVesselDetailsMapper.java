package com.inttra.mercury.oceanschedules.persistence.vesselDetails;

import com.inttra.mercury.oceanschedules.persistence.vesselDetails.model.ScheduleVesselDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

public interface ScheduleVesselDetailsMapper {

    @Select("SELECT `vesselName`, `imoNumber`, `operator`, `callSign`, " +
            "`flagName`, `yearBuilt`, `groupBeneficialOwner`, `teuCount`, " +
            "`grossTonnage`, `length`, `breadth`, `registeredOwner`, `vesselStatus`, " +
            "`vesselStatusDate`, `previousVesselName`, `vesselTypeGroup`, " +
            "`registryPort`, `draught` " +
            "FROM `Network`.`ScheduleVesselDetails` " +
            "WHERE imoNumber = #{imoNumber}")
    @Results(value = {
            @Result(column = "vesselName", property = "vesselName"),
            @Result(column = "imoNumber", property = "imoNumber"),
            @Result(column = "operator", property = "operator"),
            @Result(column = "callSign", property = "callSign"),
            @Result(column = "flagName", property = "flagName"),
            @Result(column = "yearBuilt", property = "yearBuilt"),
            @Result(column = "groupBeneficialOwner", property = "groupBeneficialOwner"),
            @Result(column = "teuCount", property = "teuCount"),
            @Result(column = "grossTonnage", property = "grossTonnage"),
            @Result(column = "length", property = "length"),
            @Result(column = "breadth", property = "breadth"),
            @Result(column = "registeredOwner", property = "registeredOwner"),
            @Result(column = "vesselStatus", property = "vesselStatus"),
            @Result(column = "vesselStatusDate", property = "vesselStatusDate"),
            @Result(column = "previousVesselName", property = "previousVesselName"),
            @Result(column = "vesselTypeGroup", property = "vesselTypeGroup"),
            @Result(column = "registryPort", property = "registryPort"),
            @Result(column = "draught", property = "draught")
    })
    ScheduleVesselDetails select(
            @Param("imoNumber") String imoNumber
    );

}
