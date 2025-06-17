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
            "dgs.variantCode,dgs.variation,dgs.applicableReg " +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE (dgs.undgNumber like #{input}  OR dgs.properShippingName like #{input}) " +
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil " +
            "AND (dgs.applicableReg = 'CVL' OR (dgs.applicableReg = 'IMDG' " +
            "AND NOT EXISTS ( SELECT 1 FROM DangerousGoods sub_dgs WHERE sub_dgs.undgNumber = dgs.undgNumber "+
            "AND sub_dgs.applicableReg = 'CVL')))")
    List<DGSDetails> search(String input);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant, dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM,dgs.variantCode,dgs.variation,dgs.applicableReg " +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE dgs.undgNumber = #{undgNumber} and dgs.variant = #{variant} " +
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil")
    DGSDetails selectByUndgNumberAndVariant(@Param("undgNumber") String undg, @Param("variant") String variant);

    @Select("SELECT dgs.id, dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, dgs.technicalNameRequired," +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM,dgs.variantCode,dgs.variation,dgs.applicableReg " +
            "FROM DangerousGoods dgs " +
            "join DangerousGoodsVersion dgsv on dgs.imdgVersion = dgsv.imdgVersion " +
            "WHERE dgs.undgNumber = #{undgNumber} "+
            "AND CURRENT_TIMESTAMP BETWEEN dgsv.effectiveFrom AND dgsv.effectiveUntil")
    DGSDetails selectByUndgNumber(@Param("undgNumber") String undg);
}