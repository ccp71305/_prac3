package com.inttra.mercury.shippinginstruction.persistence;

import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.Location;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.Reference;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

public interface InttraSIMapper {
    @Select({"<script>","SELECT package_type_id as packageTypeId,description as description,ansi_code as ansiCode,edifact_code as edifactCode FROM si2.SI_PACKAGE_TYPE " +
            "where (ansi_code IN ","<foreach item='item' index='index' " +
            "collection='codes' open='(' separator=',' close=')'>  #{item}</foreach>"," OR edifact_code IN ","<foreach item='item' index='index' " +
            "collection='codes' open='(' separator=',' close='))'>  #{item}</foreach>","</script>"
            })
    List<PackageType> getPackageTypes(@Param("codes") Set<String> codes);

    @Select("SELECT package_type_id as packageTypeId,description as description,ansi_code as ansiCode,edifact_code as edifactCode FROM si2.SI_PACKAGE_TYPE " +
            "where (ansi_code IN  #{code,jdbcType=VARCHAR} OR edifact_code IN #{code,jdbcType=VARCHAR})")
    PackageType getPackageTypeByCode(@Param("code") String code);

    // ReferenceTypeId 8 -> Bill of Lading Number
    @Select("SELECT SI.SEARCH_ID , SI.ORIGINAL_SI_ID, SI.SI_ID, SI.SHIPMENT_ID, " +
            " CASE WHEN SI.TRANSACTION_VERSION_ID = 43 THEN 1 ELSE 0 END WEB_TRANSACTION " +
            " FROM SI2.SI_SEARCH SI INNER JOIN SI2.SI_SEARCH_REFERENCE SR ON SI.SEARCH_ID = SR.SEARCH_ID " +
            " WHERE SI.CARRIER_COMPANY_ID = #{carrierId, jdbcType=NUMERIC} AND SR.REFERENCE_TYPE_ID = 8 AND " +
            " SR.VALUE = #{blNumber, jdbcType=VARCHAR} ORDER BY SI.CREATION_DATE DESC FETCH FIRST 1 ROW ONLY ")
    @Results(id = "sidetailResultsForBL", value = {
            @Result(column = "SEARCH_ID", property = "searchId",  id = true),
            @Result(column = "ORIGINAL_SI_ID", property = "originalSiId"),
            @Result(column = "SI_ID", property = "siId"),
            @Result(column = "WEB_TRANSACTION", property = "webTransaction", javaType = Boolean.class),
            @Result(column = "SHIPMENT_ID", property = "shipmentId"),

            @Result(property = "references", column = "SEARCH_ID", many = @Many(select = "getReferencesForSearchId")),
            @Result(property = "locations", column = "SEARCH_ID", many = @Many(select = "getLocationsForSearchId"))
    })
    SIDetailForBillOfLading findSIDetailForBillOfLading(@Param("carrierId") Integer carrierCompanyId, @Param("blNumber") String blNumber);


    @Select(" SELECT SRT.NAME as referenceType, SSR.VALUE AS referenceValue FROM SI2.SI_SEARCH_REFERENCE SSR " +
            " INNER JOIN SI2.SI_REFERENCE_TYPE SRT ON SSR.REFERENCE_TYPE_ID  = SRT.REFERENCE_TYPE_ID " +
            " WHERE SEARCH_ID = #{searchId, jdbcType=NUMERIC}")
    List<Reference> getReferencesForSearchId(@Param("searchId") Integer searchId);

    @Select(" SELECT SLT.NAME AS locationType, EGA.CITY_NAME AS city,'UNLOC' AS identifierType, " +
            " EGA.CITY_UN_CODE AS identifierValue, EGA.STATE_NAME as subdivision, 'ISOAlpha2' AS countryCodeType, " +
            " EGA.COUNTRY_UN_CODE AS countryCodeValue , EGA.COUNTRY_NAME AS countryName " +
            " FROM SI2.SI_SEARCH_LOCATION SSL " +
            " INNER JOIN SI2.SI_LOCATION_TYPE SLT ON SSL.LOCATION_TYPE_ID = SLT.LOCATION_TYPE_ID " +
            " INNER JOIN INTTRA.ES_GEOGRAPHY_AREA EGA ON SSL.GEOGRAPHY_AREA_ID = EGA.GEOGRAPHY_AREA_ID " +
            " WHERE SEARCH_ID = #{searchId, jdbcType=NUMERIC}")
    List<Location> getLocationsForSearchId(@Param("searchId") Integer searchId);

}
