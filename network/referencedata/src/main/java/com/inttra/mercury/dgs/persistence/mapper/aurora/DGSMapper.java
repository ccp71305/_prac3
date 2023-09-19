package com.inttra.mercury.dgs.persistence.mapper.aurora;

import com.inttra.mercury.dgs.model.DGSDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface DGSMapper {

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, " +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM, dgs.technicalNameRequired " +
            "FROM DangerousGoods dgs " +
            "WHERE (dgs.unDGNumber like #{input}  OR dgs.properShippingName like #{input}) " +
            "AND active=1")
    List<DGSDetails> search(String input);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM " +
            "FROM DangerousGoods dgs WHERE dgs.undgNumber = #{undgNumber} and dgs.variant = #{variant}" +
            "AND active=1")
    DGSDetails selectByUndgNumberAndVariant(@Param("undgNumber") String undg, @Param("variant") String variant);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM " +
            "FROM DangerousGoods dgs WHERE dgs.undgNumber = #{undgNumber}" +
            "AND active=1")
    DGSDetails selectByUndgNumber(@Param("undgNumber") String undg);

    @Update("UPDATE DangerousGoods SET active = #{status} WHERE imdgVersion = #{imdg}")
    int updateActiveStatus(String imdg,String status);

    @Select("SELECT count(*) FROM DangerousGoods dgs WHERE active=#{status}")
    int getStatusCount(String status);
}