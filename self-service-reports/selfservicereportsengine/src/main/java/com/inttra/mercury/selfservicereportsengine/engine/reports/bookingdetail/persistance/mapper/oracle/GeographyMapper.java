package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.mapper.oracle;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GeographyMapper {

    @Select({
            "<script>",
            "SELECT GEOGRAPHY_AREA_ID, CITY_UN_CODE FROM INTTRA.ES_GEOGRAPHY_AREA WHERE GEOGRAPHY_AREA_ID in ",
            " <foreach item='geographyAreaCodeId' collection='geographyAreaCodeIdList' open='( ' separator=',' close=' )'>",
            "   #{geographyAreaCodeId, jdbcType=BIGINT}",
            " </foreach>",
            "</script>"
    })
    @Results(id = "locationCodeResults", value = {
            @Result(column = "GEOGRAPHY_AREA_ID", property = "geographyAreaId", javaType = Long.class),
            @Result(column = "CITY_UN_CODE", property = "unlocCode", javaType = String.class),
    })
    List<LocationCode> getLocationCodes(@Param("geographyAreaCodeIdList") List<String> geographyAreaCodeIdList);
}
