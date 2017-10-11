package com.inttra.mercury.cam.supply;

import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.supply.model.Supply;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.GenericType;
import java.util.List;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyFuncitionalTest extends SupplyTestFixture {

    @Test
    public void shouldStoreSupplies() throws Exception {
        // given
        contractDao.save(createContract());

        String request = readFile("post_supply_by_port_request.json", getClass());
        String expectedResponse = readFile("post_supply_by_port_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        List<Supply> expected = fromJson(expectedResponse, new GenericType<List<Supply>>() {
        });
        List<Supply> actual = fromJson(response.getBody(), new GenericType<List<Supply>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(toJson(expected));
    }

    private List<Supply> ignoreUniqueIds(List<Supply> supplies) {
        supplies.forEach(f -> f.setUniqueId("$IGNORED$"));
        return supplies;
    }
}
