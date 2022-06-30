package com.inttra.mercury.geography.persistence.mapper.aurora;

import com.inttra.mercury.geography.model.CurrencyCode;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Mapper for Geography read-only operations
 */
public interface CountryMapperReadOnly {

    @Select("SELECT Id AS id, provider, countryId, name, alphaCode, numericCode FROM Network.CurrencyCodes" +
            " WHERE countryId =  #{countryId}")
    List<CurrencyCode> getCurrencyCodesForCountry(@Param("countryId") int countryId);
}
