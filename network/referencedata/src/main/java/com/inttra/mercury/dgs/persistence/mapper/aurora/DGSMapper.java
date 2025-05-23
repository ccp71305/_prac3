package com.inttra.mercury.dgs.persistence.mapper.aurora;

import com.inttra.mercury.dgs.model.DGSDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DGSMapper {

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM, dgs.technicalNameRequired," +
            "dgs.variant,dgs.variation" +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE (dgs.unDGNumber like #{input}  OR dgs.properShippingName like #{input}) " +
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil")
    List<DGSDetails> search(String input);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM,dgs.variant,dgs.variation,dgs.applicableReg" +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE dgs.undgNumber = #{undgNumber} and dgs.variant = #{variant} " +
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil")
    DGSDetails selectByUndgNumberAndVariant(@Param("undgNumber") String undg, @Param("variant") String variant);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM,dgs.variant,dgs.variation,dgs.applicableReg" +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE dgs.undgNumber = #{undgNumber} "+
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil")
    DGSDetails selectByUndgNumber(@Param("undgNumber") String undg);
}