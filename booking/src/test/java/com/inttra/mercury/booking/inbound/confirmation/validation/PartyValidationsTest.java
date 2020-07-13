package com.inttra.mercury.booking.inbound.confirmation.validation;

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
import java.util.List;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;

public class PartyValidationsTest {

    private PartyValidations partyValidations;
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;

    @BeforeTest
    public void setUp() {
        partyValidations = new PartyValidations();
        confirmPendingMessage = new ConfirmPendingMessage();
        validationContext = Mockito.mock(ValidationContext.class);
        Mockito.when(validationContext.getLocale()).thenCallRealMethod();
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

    @Test(enabled = false)
    public void inValidIdentifiers() {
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
}
