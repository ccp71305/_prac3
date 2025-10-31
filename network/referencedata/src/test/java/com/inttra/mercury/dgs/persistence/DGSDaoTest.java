package com.inttra.mercury.dgs.persistence;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.service.DGSService;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.WebApplicationException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class DGSDaoTest extends ReferenceDataIntegrationTestBase {
    private static DGSService persistenceLayer;

    @BeforeClass
    public static void before() {
        persistenceLayer = getInstance(DGSService.class);
    }

    @Test
    public void searchDGS() {
        String searchInput = "002";
        List<DGSDetails> searchResult = persistenceLayer.searchDGS(searchInput);
        assertThat(searchResult).isNotNull();
        assertThat(searchResult).size().isEqualTo(11);
    }

    @Test
    public void searchDGSNoMatch() {
        String searchInput = "NOMATCH";
        List<DGSDetails> searchResult = persistenceLayer.searchDGS(searchInput);
        assertThat(searchResult).isNotNull();
        assertThat(searchResult).size().isEqualTo(0);
    }

    @Test
    public void searchDGS_Name() {
        String searchInput = "igniters";
        List<DGSDetails> searchResult = persistenceLayer.searchDGS(searchInput);
        assertThat(searchResult).isNotNull();
        assertThat(searchResult).size().isEqualTo(5);
        assertThat(searchResult).extracting("technicalNameRequired").containsOnly(Boolean.FALSE);

        searchResult = persistenceLayer.searchDGS("0350");
        assertThat(searchResult).isNotNull();
        assertThat(searchResult).size().isEqualTo(1);
        assertThat(searchResult).extracting("technicalNameRequired").containsOnly(Boolean.TRUE);
    }

    @Test
    public void testValidDGSDetails() {
        DGSDetails details = persistenceLayer.getDGSByUndgNumberAndVariant("1120", "b");
        assertThat(details).isNotNull();
        assertThat(details).hasFieldOrPropertyWithValue("undgNumber", "1120")
                .hasFieldOrPropertyWithValue("variant", "b");
        assertThat(details).hasFieldOrProperty("technicalNameRequired");
    }

    @Test
    public void testInValidDGSDetails() {
        try {
            DGSDetails details = persistenceLayer.getDGSByUndgNumberAndVariant("1120", null);
        } catch (WebApplicationException e) {
            assertThat(e).hasFieldOrPropertyWithValue("message", "Multiple rows found for UNDG Number : 1120");
        }
    }
}
