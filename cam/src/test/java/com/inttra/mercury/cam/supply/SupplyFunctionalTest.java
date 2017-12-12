package com.inttra.mercury.cam.supply;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.supply.model.Supply;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyFunctionalTest extends SupplyTestFixture {

    public static final String TEST_COMMENTS = "Süd is good comment.";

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

        List<Supply> actual = fromJson(response.getBody(), new TypeReference<List<Supply>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldImportSupplies() throws Exception {
        // given
        contractDao.save(new Contract("190|123||", GLOBAL_PARTICIPANT_ID, MAERSK_PARTICIPANT_ID, "123", null, null, "", "", null, emptyList(), null, null, false));

        String request = readFile("import/post_import_supplies_request.json", getClass());
        String expectedResponse = readFile("import/post_import_supplies_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);

        List<Supply> savedSupplies = supplyDao.findSupplies(GLOBAL_PARTICIPANT_ID,
                YearAndWeek.valueOf(201701), YearAndWeek.valueOf(201852));
        assertThat(savedSupplies).isNotEmpty();

        List<String> commentsList = savedSupplies.stream()
                .map(supply -> supply.getDetails().getComments())
                .collect(Collectors.toList());
        assertThat(commentsList).contains(null, TEST_COMMENTS);
    }

    @Test
    public void shouldFailParseImportSupplies() throws Exception {
        // given
        String request = readFile("import/post_import_parsing_errors_request.json", getClass());
        String expectedResponse = readFile("import/post_import_parsing_errors_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/supplies/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }


    private List<Supply> ignoreUniqueIds(List<Supply> supplies) {
        supplies.forEach(f -> f.setUniqueId("$IGNORED$"));
        return supplies;
    }
}
