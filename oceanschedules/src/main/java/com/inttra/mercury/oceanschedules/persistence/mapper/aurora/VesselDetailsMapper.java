package com.inttra.mercury.oceanschedules.persistence.mapper.aurora;

import com.inttra.mercury.oceanschedules.domain.VesselDetails;
import org.apache.ibatis.annotations.*;

public interface VesselDetailsMapper {

    @Select("SELECT `vesselName`, `imo`, `operator`, `callSign` " +
            "`flagName`, `yearBuilt`, `groupBeneficialOwner`, `teuCount` " +
            "`grossTonnage`, `length`, `width`, `owner`, `vesselStatus` " +
            "`vesselStatusDate`, `vesselTypeGroup`, `registryPort`, `draughtHeight` " +
            "FROM `Network`.`ScheduleVesselData` " +
            "WHERE imo = #{imo}")
    @Results(value = {
            @Result(column = "vesselName", property = "vesselName"),
            @Result(column = "imo", property = "imo"),
            @Result(column = "operator", property = "operator"),
            @Result(column = "callSign", property = "callSign"),
            @Result(column = "flagName", property = "flagName"),
            @Result(column = "yearBuilt", property = "yearBuilt"),
            @Result(column = "groupBeneficialOwner", property = "groupBeneficialOwner"),
            @Result(column = "teuCount", property = "teuCount"),
            @Result(column = "grossTonnage", property = "grossTonnage"),
            @Result(column = "length", property = "length"),
            @Result(column = "width", property = "width"),
            @Result(column = "owner", property = "owner"),
            @Result(column = "vesselStatus", property = "vesselStatus"),
            @Result(column = "vesselStatusDate", property = "vesselStatusDate"),
            @Result(column = "vesselTypeGroup", property = "vesselTypeGroup"),
            @Result(column = "registryPort", property = "registryPort"),
            @Result(column = "draughtHeight", property = "draughtHeight")
    })
    VesselDetails select(
            @Param("imo") String imo
    );

}
