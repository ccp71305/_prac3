package com.inttra.mercury.dgs.persistence.mapper.aurora;

import com.inttra.mercury.dgs.model.DGSDetails;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DGSMapper {

    @Select("SELECT dgs.imdgVersion, dgs.undgNumber, dgs.imoClass1, dgs.imoClass2, dgs.imoClass3, " +
            "dgs.properShippingName, dgs.variant, dgs.technicalName, " +
            "dgs.marinePollutant,  dgs.emsNumber, dgs.limitedQuantity, dgs.exceptedQuantity, dgs.packingGroup, " +
            "dgs.segregationGroup,  dgs.flashPoint, dgs.flashpointTemperatureUOM " +
            "FROM DangerousGoods dgs " +
            "WHERE (dgs.unDGNumber like #{input}  OR dgs.properShippingName like #{input})")
    List<DGSDetails> search(String input);
}