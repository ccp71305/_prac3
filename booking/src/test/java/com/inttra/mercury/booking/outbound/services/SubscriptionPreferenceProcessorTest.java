package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SubscriptionPreferenceProcessorTest {

    @Test
    public void processVASPreferenceWithVASDetailsPresentWithId() {
        ValueAddedServiceOffer valueAddedServiceOffer = ValueAddedServiceOffer.builder().carrierUniqueResponseId("TestID123").chargeCode("ABC").build();
        BookingRequestContract contract = new BookingRequestContract();
        Map<String, String> preferences = new HashMap<>();
        preferences.put(SubscriptionPreferences.SENDVASDETAILS.getCode(), "true");
        Subscription subscription = Subscription.builder().inttraCompanyId(111111).preferences(preferences).build();

        contract.setBookingState(BookingState.REQUEST);
        contract.addReference(BRReference.builder().referenceType(BRReferenceType.ShipmentID)
                .referenceValue("ShipmentId").build());
        contract.setValueAddedServiceOffers(Collections.singletonList(valueAddedServiceOffer));

        SubscriptionPreferenceProcessor.processVASPreference(contract, subscription);

        Assertions.assertNotNull(contract.getValueAddedServiceOffers());
        Assertions.assertNotNull(contract.getReferences());
        Assertions.assertEquals( 2, contract.getReferences().size());
        Assertions.assertEquals(BRReferenceType.InternalDataProcessNumber, contract.getReferences().get(1).getReferenceType());
        Assertions.assertEquals("TestID123", contract.getReferences().get(1).getReferenceValue());
    }

    @Test
    public void processVASPreference() {
        ValueAddedServiceOffer valueAddedServiceOffer = ValueAddedServiceOffer.builder().carrierUniqueResponseId("TestID123").chargeCode("ABC").build();
        BookingRequestContract contract = new BookingRequestContract();
        Map<String, String> preferences = new HashMap<>();
        preferences.put(SubscriptionPreferences.SENDVASDETAILS.getCode(), "false");
        Subscription subscription = Subscription.builder().inttraCompanyId(111111).preferences(preferences).build();

        contract.setBookingState(BookingState.REQUEST);
        contract.addReference(BRReference.builder().referenceType(BRReferenceType.ShipmentID)
                .referenceValue("ShipmentId").build());
        contract.setValueAddedServiceOffers(Collections.singletonList(valueAddedServiceOffer));

        SubscriptionPreferenceProcessor.processVASPreference(contract, subscription);

        Assertions.assertNull(contract.getValueAddedServiceOffers());
    }

    @Test
    public void processVASPreferenceWithVASDetailsPresentWithOutId() {
        ValueAddedServiceOffer valueAddedServiceOffer = ValueAddedServiceOffer.builder().chargeCode("ABC").build();
        BookingRequestContract contract = new BookingRequestContract();
        Map<String, String> preferences = new HashMap<>();
        preferences.put(SubscriptionPreferences.SENDVASDETAILS.getCode(), "true");
        Subscription subscription = Subscription.builder().inttraCompanyId(111111).preferences(preferences).build();

        contract.setBookingState(BookingState.REQUEST);
        contract.addReference(BRReference.builder().referenceType(BRReferenceType.ShipmentID)
                .referenceValue("ShipmentId").build());
        contract.setValueAddedServiceOffers(Collections.singletonList(valueAddedServiceOffer));

        SubscriptionPreferenceProcessor.processVASPreference(contract, subscription);

        Assertions.assertNotNull(contract.getValueAddedServiceOffers());
        Assertions.assertNotNull(contract.getReferences());
        Assertions.assertEquals(1, contract.getReferences().size());
    }
}
