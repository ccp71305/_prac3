package com.inttra.mercury.cam.supply;

import com.inttra.mercury.cam.HttpResponse;
import org.junit.Test;

import javax.ws.rs.client.Entity;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyFuncitionalTest extends SupplyTestFixture {

    @Test
    public void shouldStoreSupplies() throws Exception {
        // given
        String request = readFile("post_supply_by_port_request.json", getClass());
        String expectedResponse = readFile("post_supply_by_port_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(prettify(response.getBody())).isEqualTo(prettify(expectedResponse));
    }
}
