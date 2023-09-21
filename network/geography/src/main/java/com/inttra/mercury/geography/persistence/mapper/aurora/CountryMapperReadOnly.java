package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.Region;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Mapper for Geography read-only operations
 */
public interface CountryMapperReadOnly {

    @Select("SELECT Id AS id, provider, countryId, name, alphaCode, numericCode FROM Network.CurrencyCodes" +
            " WHERE countryId =  #{countryId}")
    List<CurrencyCode> getCurrencyCodesForCountry(@Param("countryId") int countryId);

    @Select("SELECT r.Id AS id, r.name, r.provider, c.id AS countryId FROM Network.Region r " +
            " INNER JOIN Network.CountryRegionMapping crm ON r.id = crm.regionId " +
            " INNER JOIN Network.Country c ON crm.countryId = c.id WHERE c.id = #{countryId, jdbcType=NUMERIC}" +
            " AND r.provider = #{provider, jdbcType=VARCHAR} LIMIT 1 ")
    Region getRegion(@Param("countryId") int countryId, @Param("provider") String provider);

    @Select("SELECT r.Id AS id, r.name, r.provider, c.id AS countryId FROM Network.Region r " +
            " INNER JOIN Network.CountryRegionMapping crm ON r.id = crm.regionId " +
            " INNER JOIN Network.Country c ON crm.countryId = c.id WHERE c.id = #{countryId, jdbcType=NUMERIC}" +
            " LIMIT 1 ")
    Region getRegionByCountryId(@Param("countryId") int countryId);


    @Select("SELECT c.Id , c.standardName , ci.value FROM Network.Country c " +
            "LEFT OUTER JOIN Network.CountryIdentifier ci ON c.Id = ci.countryReferenceId " +
            "LEFT OUTER JOIN Network.EmbargoedCountry ec ON c.Id = ec.countryId "+
            "WHERE ci.`type` = 'ISOAlpha2' AND ec.Id  is NULL")
    @Results(id="CountryBasicsResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "standardName", property = "name"),
            @Result(column = "value", property = "isoAlpha2Code")
    })
    List<CountryBasics> selectAllCountryBasics();
    @Select("SELECT c.Id , c.standardName , ci.value FROM Network.Country c " +
            "INNER JOIN Network.CountryIdentifier ci ON c.Id = ci.countryReferenceId and ci.`type` = 'ISOAlpha2' " +
            "LEFT OUTER JOIN Network.EmbargoedCountry ec ON c.Id = ec.countryId "+
            "WHERE ec.id IS NULL and ci.value = #{countryCode, jdbcType=VARCHAR}")
    @ResultMap("CountryBasicsResult")
    CountryBasics getCountryBasicsFromCode(@Param("countryCode") String countryCode);
}
