package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Builder
@Slf4j
@NoArgsConstructor
public class SubscriptionPreferenceProcessor {

    public static void process(Contract contract, Subscription subscription) {
        if (contract != null) {
            processVASPreference(contract, subscription);
        }
    }

    static void processVASPreference(Contract contract, Subscription subscription) {
        if (!contract.getBookingStateValue().isCarrierStatus()
                && contract.getBookingStateValue().isActive()
                && contract.getValueAddedServiceOffers() != null && contract.getValueAddedServiceOffers().size() > 0) {
            if (!subscription.isPreferred(SubscriptionPreferences.SENDVASDETAILS)) {
                contract.setValueAddedServiceOffers(null);
            } else {
                String carrierUniqueResponseId = contract.getValueAddedServiceOffers().get(0).getCarrierUniqueResponseId();
                if (StringUtils.isNotBlank(carrierUniqueResponseId)) {
                    BookingRequestContract bookingRequestContract = (BookingRequestContract) contract;
                    bookingRequestContract.addReference(BRReference.builder().referenceType(BRReferenceType.InternalDataProcessNumber)
                            .referenceValue(carrierUniqueResponseId).build());
                }
            }
        }
    }
}
