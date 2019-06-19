package com.inttra.mercury.booking.carrierrule.model;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleParameters {

	private List<ChargeType> chargeTypes;

}
