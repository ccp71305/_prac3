package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.testng.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

public class PartyValidationsTest {

    private PartyValidations partyValidations;
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;

    @BeforeTest
    public void setUp() {
        partyValidations = new PartyValidations();
        confirmPendingMessage = new ConfirmPendingMessage();
        validationContext = Mockito.mock(ValidationContext.class);
        when(validationContext.getLocale()).thenCallRealMethod();
    }

    @Test
    public void validIdentifiers() {
        List<TransactionParty> pcTransactionParties = new ArrayList<>();
        TransactionParty shipper = new TransactionParty();
        shipper.setRole(PartyRole.Shipper);
        shipper.setPartyName1("TestBooker2");
        pcTransactionParties.add(shipper);
        confirmPendingMessage.setParties(pcTransactionParties);
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void missingCompanyIdentifiers() {
        List<TransactionParty> pcTransactionParties = new ArrayList<>();
        TransactionParty shipper = new TransactionParty();
        shipper.setRole(PartyRole.Shipper);
        pcTransactionParties.add(shipper);
        confirmPendingMessage.setParties(pcTransactionParties);
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "215066");
    }

    @Test
    public void inValidCompanyId() {
        List<TransactionParty> pcTransactionParties = new ArrayList<>();
        TransactionParty shipper = new TransactionParty();
        shipper.setRole(PartyRole.Shipper);

        shipper.setPartyINTTRACompanyId("DEMO1234"); // invalid company identifier
        pcTransactionParties.add(shipper);

        confirmPendingMessage.setParties(pcTransactionParties);

        when(validationContext.getResolvedParties()).thenReturn(Collections.emptyMap());

        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        assertThat(errors).isNotNull();
        assertThat(errors.size()).isEqualTo(0);
    }

    @Test
    public void invalidCompanyAlias() {
        List<TransactionParty> pcTransactionParties = new ArrayList<>();
        TransactionParty shipper = new TransactionParty();
        shipper.setRole(PartyRole.Shipper);

        shipper.setPartyAlias("IVALIAS"); // invalid company alias
        pcTransactionParties.add(shipper);

        confirmPendingMessage.setParties(pcTransactionParties);

        when(validationContext.getResolvedParties()).thenReturn(Collections.emptyMap());

        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        assertThat(errors).isNotNull();
        assertThat(errors.size()).isEqualTo(0);
    }

    @Test(enabled = false)
    public void bookerPartyNoAliasOrId() {
        List<TransactionParty> pcTransactionParties = new ArrayList<>();
        TransactionParty booker = new TransactionParty();
        booker.setRole(Booker);
        booker.setPartyName1("Booooo");
        pcTransactionParties.add(booker);
        confirmPendingMessage.setParties(pcTransactionParties);
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "224100");
    }

    @Test
    public void PushNotificationWithoutEmail() {
        List<TransactionParty> transactionParties = new ArrayList<>();
        Contact contact =
                Contact.builder()
                        .contactType(ContactType.NotificationContact)
                        .name("Test Name")
                        .emails(Collections.emptyList())
                        .build();

        TransactionParty booker = new TransactionParty();
        booker.setRole(Booker);
        booker.setPartyName1("Test Name");
        booker.setContacts(Collections.singletonList(contact));
        transactionParties.add(booker);
        confirmPendingMessage.setParties(transactionParties);
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage, validationContext);
        Assert.assertEquals(errors.size(), 2);
        Assert.assertEquals(errors.get(0).getCode(), "200140");
        Assert.assertEquals(errors.get(1).getCode(), "228007");
    }

    @Test
    public void nonCarrierPartyWithInvalidCompanyId() {
        // Party should not be dropped from the original payload 

        List<TransactionParty> confirmPendingParties = new ArrayList<>();
        TransactionParty carrier = TestSupport.getTransactionParty(PartyRole.Carrier);
        TransactionParty shipper = TestSupport.getTransactionParty(PartyRole.Shipper);
        TransactionParty forwarder = TestSupport.getTransactionParty(PartyRole.Forwarder);

        Map<PartyRole, TransactionParty> resolvedParties = new HashMap<>();
        resolvedParties.put(PartyRole.Carrier, carrier);

        // the inbound CPD message has invalid company ids for shipper and forwarder 
        /* e.g 
        NAD+FW+DEM004097:160:87+MERCEDES-BENZ AG:WERK 051 HPC B204 LN 10530392 WERK:SINDELF. CONSOLID.CENTER'
        NAD+CZ+DEM004097:160:87+MERCEDES-BENZ AG:WERK 051 HPC B204 LN 10530392 WERK:SINDELF. CONSOLID.CENTER'
         */
        shipper.setPartyINTTRACompanyId("DEM004097");
        forwarder.setPartyINTTRACompanyId("DEM004097");

        confirmPendingParties.add(carrier);
        confirmPendingParties.add(shipper);
        confirmPendingParties.add(forwarder);

        confirmPendingMessage.setParties(confirmPendingParties);

        // stub so that only the carrier party is resolved successfully. 
        when(validationContext.getResolvedParties()).thenReturn(resolvedParties);

        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        assertThat(confirmPendingMessage.getTransactionParties()).isNotEmpty();
        assertThat(confirmPendingMessage.getTransactionParties()).hasSize(3); // the payload should not change, before it was dropping unresolved parties in CPD
        assertThat(errors).isEmpty();
    }

    @Test
    public void testInvalidCarrierAlias() {
        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyName1("TestCarrier")
                .partyAlias("Test alias") // valid company identifier
                .build();
        when(validationContext.getResolvedParties()).thenReturn(
                Map.of(PartyRole.Shipper, TransactionParty.builder().partyRole(PartyRole.Shipper.toString())
                        .partyName1("TestShipper")
                        .partyINTTRACompanyId("87654321") // valid company identifier
                        .build())
        );
        confirmPendingMessage.setParties(List.of(carrier));
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "224102");
    }

    @Test
    public void testInvalidCarrierId() {
        TransactionParty carrier = TransactionParty.builder()
                .partyRole(PartyRole.Carrier.toString())
                .partyName1("TestCarrier")
                .partyINTTRACompanyId("12345678") // valid company identifier
                .build();
        when(validationContext.getResolvedParties()).thenReturn(
                Map.of(PartyRole.Shipper, TransactionParty.builder().partyRole(PartyRole.Shipper.toString())
                        .partyName1("TestShipper")
                        .partyINTTRACompanyId("87654321") // valid company identifier
                        .build())
        );
        confirmPendingMessage.setParties(List.of(carrier));
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "215067");
    }

    @Test
    public void testInvalidMRNotification() {

        TransactionParty messageRecipient = TransactionParty.builder()
                .partyRole(PartyRole.MessageRecipient.toString())
                .partyName1("TestMessageRecipient")
                .partyINTTRACompanyId("12345678") // valid company identifier
                .build();
        confirmPendingMessage.setParties(List.of(messageRecipient));
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "200407");

        errors.clear();
        messageRecipient.setContacts(List.of(Contact.builder().contactType(ContactType.InformationContact).build()));
        confirmPendingMessage.setParties(List.of(messageRecipient));
        errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), "200407");
    }

    @Test
    public void testValidShipper() {
        TransactionParty shipper = TransactionParty.builder()
                .partyRole(PartyRole.Shipper.toString())
                .partyINTTRACompanyId("12345678") // valid company identifier
                .partyName1("TestShipper")
                .build();

        when(validationContext.getResolvedParties()).thenReturn(
                Map.of(PartyRole.Shipper, shipper)
        );

        confirmPendingMessage.setParties(List.of(shipper));
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void testValidMRNotification() {

        TransactionParty messageRecipient = TransactionParty.builder()
                .partyRole(PartyRole.MessageRecipient.toString())
                .partyName1("TestMessageRecipient")
                .partyINTTRACompanyId("12345678")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.NotificationContact)
                        .emails(List.of("test@email.com")).name("Test Contact").build()))
                .build();
        confirmPendingMessage.setParties(List.of(messageRecipient));
        List<ValidationError> errors =
                partyValidations.executeConfirmPendingPartyValidations(confirmPendingMessage,validationContext);
        Assert.assertEquals(errors.size(), 0);

    }
}
