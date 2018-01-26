package com.inttra.mercury.booking.validation;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.artifacts.BRTransaction;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;

public class OptionalValidations {
	
	private static final MessageSupport messages = new MessageSupport("OptionalValidations");

	@ValidationRuleInfo(ruleName = "contractOrTariffNumberRequired")
	public List<ValidationError> contractOrTariffNumberRequired(Contract contract, ValidationContext context) {

		// XXX once activation is implemented, ensure this rule is only activated for 
		// requests or amendments to avoid this test
		
		if (contract instanceof BookingRequestContract) {

			BookingRequestContract request = (BookingRequestContract)contract;

			List<BRReference> refs = Optional.of(request)
					.map(BookingRequestContract::getTransaction)
					.map(BRTransaction::getReferences)
					.map(x -> x.stream()
							.filter(y -> y.getReferenceType() == BRReferenceType.ContractNumber || y.getReferenceType() == BRReferenceType.FreightTariffNumber)
							.collect(Collectors.toList()))
					.orElse(Collections.emptyList());

			if (refs.size() != 1) {
				return CollectionSupport.list(new ValidationError("ContractOrTariffNumberRequired",
						messages.resolveMessage("ContractOrTariffNumberRequired", 
								MessageSupport.newELContext("context", context))));
			}
		}
	
		return Collections.emptyList();

	}
}
