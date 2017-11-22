package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CountryToContinentMapper {
    @Results(id = "CountryToContinentResult", value = {
            @Result(column = "countryId", property = "countryId"),
            @Result(column = "continentCode", property = "continentCode", javaType = Continent.class)
    })
    @Select("SELECT countryId, continentCode FROM CountryContinents")
    List<CountryToContinent> getCountryToContinentMapping();
}
