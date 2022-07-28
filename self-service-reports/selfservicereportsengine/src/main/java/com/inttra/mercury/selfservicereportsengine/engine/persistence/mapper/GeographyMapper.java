package com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper;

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

    @Select("SELECT ega.COUNTRY_UN_CODE,ega.GEOGRAPHY_AREA_ID,ega.COUNTRY_NAME FROM INTTRA.ES_GEOGRAPHY_AREA ega " +
            "join GEO_REGION_HAS_COUNTRY grc on grc.COUNTRY_NAME=ega.COUNTRY_NAME " +
            "where ega.COUNTRY_UN_CODE is not null and ega.AREA_TYPE_NAME='COUNTRY' " +
            "and grc.GEO_REGION_ID=#{regionId} group by ega.COUNTRY_UN_CODE, ega.GEOGRAPHY_AREA_ID, ega.COUNTRY_NAME")
    @Results(id = "locationCodeResultsForRegion", value = {
            @Result(column = "COUNTRY_UN_CODE", property = "unlocCode", javaType = String.class),
            @Result(column = "COUNTRY_NAME", property = "countryName", javaType = String.class),
            @Result(column = "GEOGRAPHY_AREA_ID", property = "geographyAreaId", javaType = Long.class)
    })
    List<LocationCode> getLocationCodesForRegion(@Param("regionId") String regionId);
}
