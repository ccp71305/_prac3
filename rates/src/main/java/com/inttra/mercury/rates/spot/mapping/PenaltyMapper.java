package com.inttra.mercury.rates.spot.mapping;

import com.inttra.mercury.rates.spot.model.canonical.Penalties;
import com.inttra.mercury.rates.spot.model.canonical.PenaltyCharge;
import com.inttra.mercury.rates.spot.model.maersk.Charges;
import com.inttra.mercury.rates.spot.model.maersk.PenaltyFees;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PenaltyMapper {
  PenaltyMapper MAPPER = Mappers.getMapper(PenaltyMapper.class);
  
  @Mapping( source = "displayName", target = "penaltyDisplayName")
  PenaltyCharge mapToCharges(Charges source);
  
  @Mapping( source = "penaltyCharges", target = "penaltyChargeList")
  Penalties mapToPenalties(PenaltyFees source);
  
}
