package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import java.util.Locale;
import java.util.MissingResourceException;
import jakarta.el.ELContext;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MessageSupportTest {

    @Test
    public void testGetStringDefaultLocale() throws Exception {

        MessageSupport messages = new MessageSupport("MessageSupportTest");

        String messageTemplate = messages.getString("testGetString");

        Assert.assertNotNull(messageTemplate);
        Assert.assertEquals(messageTemplate, "This is a test");
    }

    @Test
    public void testGetStringLocaleNotFoundUsesDefault() throws Exception {

        MessageSupport messages = new MessageSupport("MessageSupportTest");

        String messageTemplate = messages.getString("testGetString", Locale.forLanguageTag("fr_CA"));

        Assert.assertNotNull(messageTemplate);
        Assert.assertEquals(messageTemplate, "This is a test");
    }

    @Test(expectedExceptions = MissingResourceException.class)
    public void testGetStringNoBundle() throws Exception {

        MessageSupport messages = new MessageSupport(TestSupport.genRandomString("BUNDLE_"));

        messages.getString("testGetString", Locale.forLanguageTag("fr_CA"));
    }

    @Test
    public void testGetStringNotFound() throws Exception {

        MessageSupport messages = new MessageSupport("MessageSupportTest");

        String key = TestSupport.genRandomString("NOT_FOUND_");

        String messageTemplate = messages.getString(key);

        Assert.assertNotNull(messageTemplate);
        Assert.assertEquals(
            messageTemplate, String.format("Undefined key %s in locale %s", key, Locale.getDefault()));
    }

    @Test
    public void testGetStringOtherLocale() throws Exception {
        MessageSupport messages = new MessageSupport("MessageSupportTest");

        String messageTemplate = messages.getString("testGetString", Locale.forLanguageTag("es"));

        Assert.assertNotNull(messageTemplate);
        Assert.assertEquals(messageTemplate, "Esto es una prueba");
    }

    @Test
    public void testResolveMessage() throws Exception {

        MessageSupport messages = new MessageSupport("MessageSupportTest");

        BookingRequestContract input = new BookingRequestContract();
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setRole(PartyRole.Carrier);
        transactionParty.setPartyINTTRACompanyId("800000");
        input.addTransactionParty(transactionParty);
        input.setInttraReference("12345");
        input.setBookingState(BookingState.REQUEST);

        ELContext context = MessageSupport.newELContext("input", input);

        String messageTemplate = messages.getString("testResolveMessage");
        Assert.assertNotNull(messageTemplate);

        String value = messages.resolveMessage("testResolveMessage", context);
        Assert.assertNotNull(value);
        Assert.assertEquals(
            value,
            "The input with carrierId 800000, inttraReference 12345 and state REQUEST is being tested");
    }
    
    @Test
    public void testAccentedContent() {
    		MessageSupport messages = new MessageSupport("OptionalValidations");
    		
    		String messageTemplate = messages.getString("201202", Locale.forLanguageTag("es"));
    		
    		Assert.assertNotNull(messageTemplate);
    		Assert.assertEquals(messageTemplate, "${context.carrier.partyName} requiere que indique el N\u00famero de Contacto o bien el N\u00famero de Tarifa.");
    }
}
