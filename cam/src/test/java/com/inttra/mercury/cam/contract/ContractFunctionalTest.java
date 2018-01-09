package com.inttra.mercury.cam.contract;

import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.client.Entity;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractFunctionalTest extends ContractTestFixture {
    @Test
    public void shouldCreateContract() throws Exception {
        // given
        customerService.addCustomer(Customer.builder()
                .customerKey("accountHashKey")
                .name("My Customer")
                .alias("The Customer")
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .build());
        String request = readFile("post_contract_request.json", getClass());
        String expectedResponse = readFile("post_contract_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/contracts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Contract actual = fromJson(response.getBody(), Contract.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }
}
