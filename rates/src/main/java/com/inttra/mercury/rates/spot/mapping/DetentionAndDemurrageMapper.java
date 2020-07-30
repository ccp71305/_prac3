package com.inttra.mercury.rates.spot.mapping;

import com.inttra.mercury.rates.spot.model.canonical.DetentionAndDemurrage;
import com.inttra.mercury.rates.spot.model.canonical.PerDiemCharge;
import com.inttra.mercury.rates.spot.model.maersk.ChargePerDiem;
import com.inttra.mercury.rates.spot.model.maersk.ImportDnDConditions;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface DetentionAndDemurrageMapper {
  DetentionAndDemurrageMapper MAPPER = Mappers.getMapper(DetentionAndDemurrageMapper.class);

  List<PerDiemCharge> toPerDiemChargeList(List<ChargePerDiem> source);
  
  @Mapping( source = "startDayOfCharge", target = "startDay")
  @Mapping( source = "endDayOfCharge", target = "endDay")
  @Mapping( source = "chargePerDiem", target = "chargePerDay")
  @Mapping( source = "currencyOfCharge", target = "chargeCurrency")
  PerDiemCharge toPerDiemCharge(ChargePerDiem source);
  
  @Mapping( source = "chargeType", target = "chargeType")
  @Mapping( source = "freetimeGrantInDays", target = "freeTimeInDays" )
  @Mapping( source = "freetimeStartEvent", target = "freeTimeStartEvent" )
  @Mapping( source = "chargePerDiemAfterFreetime", target = "perDiemChargeList" )
  DetentionAndDemurrage toDetentionAndDemurrage(ImportDnDConditions source);
}
