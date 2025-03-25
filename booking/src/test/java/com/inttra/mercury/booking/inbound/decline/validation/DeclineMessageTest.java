package com.inttra.mercury.booking.inbound.decline.validation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DeclineMessageTest {

    @Test
    public void testObjectMethod() {
        DeclineMessage object = new DeclineMessage();
        object.equals(new DeclineMessage());
        object.hashCode();
        object.toString();
        assertNotNull(object.toString());
    }

    @Test
    public void testAll() throws IOException {
        String json = TestSupport.getResourceAsString("decline.json");
        ObjectMapper mapper = new ObjectMapper();
        DeclineMessage declineMessage = mapper.readValue(json,DeclineMessage.class);

        Assertions.assertThat(declineMessage != null);
        Assertions.assertThat(declineMessage.getCarrierId().equals("888999"));
        Assertions.assertThat(declineMessage.getShipperId()==null);
        Assertions.assertThat(declineMessage.getForwarderId()==null);
        Assertions.assertThat(declineMessage.getBookerId()==null);
        Assertions.assertThat(declineMessage.getCarrier().getPartyId().equals("888999"));
        Assertions.assertThat(declineMessage.getCarrierReferenceNumber().equals("CARRIERREFERENCENUMBER_QGQjpmJMj"));
        Assertions.assertThat(declineMessage.getBooker()==null);
        Assertions.assertThat(declineMessage.getParties()!=null);
        Assertions.assertThat(declineMessage.getTransactionParties()!=null);
        Assertions.assertThat(declineMessage.getParty(PartyRole.Carrier)!=null);
        declineMessage.addTransactionParty(TransactionParty.builder().partyRole("Consignee").partyINTTRACompanyId("9876").build());
        Assertions.assertThat(declineMessage.getParty(PartyRole.Consignee)!=null);
        Assertions.assertThat(declineMessage.getTransactionLocations()==null);
        Assertions.assertThat(declineMessage.getShipmentId()==null);
        Assertions.assertThat(declineMessage.calcTransactionReferences().size()==0);
        Assertions.assertThat(declineMessage.calcTrasnportLegs().size()==0);


    }
}
