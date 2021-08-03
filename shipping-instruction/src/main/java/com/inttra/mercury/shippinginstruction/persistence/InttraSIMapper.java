package com.inttra.mercury.shippinginstruction.persistence;

import com.inttra.mercury.shippinginstruction.model.PackageType;
import org.apache.ibatis.annotations.Param;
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
}
