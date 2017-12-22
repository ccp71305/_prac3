package com.inttra.mercury.cam.customer;

import com.amazonaws.services.dynamodbv2.model.ListStreamsRequest;
import com.amazonaws.services.dynamodbv2.model.ListStreamsResult;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.customer.model.Customer;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Optional;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

public class CustomerFunctionalTest extends CustomerTestFixture {

    @Test
    public void shouldAddNewCustomer() throws Exception {
        //given
        String newCustomerJson = readFile("add_customer_request.json", getClass());

        NetworkParticipant controllingBranchParticipant = new NetworkParticipant();
        controllingBranchParticipant.setGlobalParentId(GLOBAL_PARTICIPANT_ID);
        controllingBranchParticipant.setId(100);
        controllingBranchParticipant.setName("TEST me");
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(COMPANY_ID)).willReturn(Optional.of(controllingBranchParticipant));

        //when
        HttpResponse response = executeRequest(() -> resources.target("/customers").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(newCustomerJson)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        String expectedResponse = readFile("add_customer_response.json", getClass());
        Customer actual = fromJson(response.getBody(), Customer.class);

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    private Customer ignoreUniqueIds(Customer actual) {
        actual.setCustomerKey("$IGNORED$");
        return actual;
    }
}
