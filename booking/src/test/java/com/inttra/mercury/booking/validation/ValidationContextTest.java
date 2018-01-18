package com.inttra.mercury.booking.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;
import java.util.Set;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationContextTest {

    @Test
    public void testIsActorAssociatedWithCounterParty() {

        BookingService bookingService = Mockito.mock(BookingService.class);

        Booking booking = Mockito.mock(Booking.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.BookingOffice,12345);

        Set<Party> resolvedParties =
            CollectionSupport.set(
                new SimpleParty(PartyRole.Shipper, "999999", "Cormorant Inc."),
                new SimpleParty(PartyRole.Forwarder, "999998", "Fulmar Handling LTD"),
                new SimpleParty(PartyRole.Booker, "999998", "Fulmar Handling LTD"),
                new SimpleParty(PartyRole.Carrier, "888999", "Beluga Ocean Logistics"));

        for (Integer partyId : CollectionSupport.list(999999, 999998)) {

            InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
            Mockito.when(actor.getCompanyId()).thenReturn(partyId);

            ValidationContext context =
                new ValidationContext(bookingService, actor, booking, resolvedParties,CollectionSupport.set(tranLocation1));

            Assert.assertTrue(context.isActorAssociatedWithCounterParty());
        }
    }
}
