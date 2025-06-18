package com.inttra.mercury.booking.inbound;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.PartyLocator;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class NonInttraBookingValidatorTest {

    BookingConfig config;
    OptionalValidationsService optionalValidationsService;
    PartyLocator partyLocator;
    JestClient jestClient;
    NonInttraBookingValidator validator;
    @BeforeEach
    public void setUp() {
        config = Mockito.mock(BookingConfig.class);
        optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        partyLocator = Mockito.mock(PartyLocator.class);
        jestClient = Mockito.mock(JestClient.class);
        validator = Mockito.spy(new NonInttraBookingValidator(config, optionalValidationsService, partyLocator, jestClient));
    }

    @Test
    public void checkforCarrierIdAndCarrierReference_returnsIndexedBookingsWhenSearchSucceeds() throws IOException {
        ConfirmPendingMessage carrierRequest = Mockito.mock(ConfirmPendingMessage.class);
        TransactionParty carrierParty = Mockito.mock(TransactionParty.class);
        TransactionParty resolvedParty = Mockito.mock(TransactionParty.class);
        Mockito.when(carrierRequest.getParty(PartyRole.Carrier)).thenReturn(carrierParty);
        Mockito.when(partyLocator.resolveCarrier(carrierParty)).thenReturn(resolvedParty);
        Mockito.when(resolvedParty.getPartyId()).thenReturn("carrier123");
        Mockito.when(carrierRequest.getCarrierReferenceNumber()).thenReturn("ref123");

        SearchResult searchResult = Mockito.mock(SearchResult.class);
        Mockito.when(searchResult.isSucceeded()).thenReturn(true);
        Mockito.when(searchResult.getTotal()).thenReturn(1L);
        Mockito.when(searchResult.getSourceAsStringList()).thenReturn(List.of("{\"coreBooking\":true}"));
        Mockito.when(jestClient.execute(Mockito.any(Search.class))).thenReturn(searchResult);

        NonInttraBookingValidator validator = new NonInttraBookingValidator(config, optionalValidationsService, partyLocator, jestClient);

        List<IndexedBooking> result = validator.checkforCarrierIdAndCarrierReference(carrierRequest);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertTrue(result.get(0).isCoreBooking());
    }

}
