package com.inttra.mercury.webbl.elasticsearch;


import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.elasticsearch.model.ElasticsearchTypeName;
import com.inttra.mercury.webbl.elasticsearch.model.Hit;
import com.inttra.mercury.webbl.elasticsearch.model.SearchResult;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.types.DateFormat;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.util.Json;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ElasticSearchServiceTest {

    private JestClient jestClient;
    private ElasticSearchService service;

    @BeforeEach
    void setUp() {
        jestClient = mock(JestClient.class);
        service = new ElasticSearchService(jestClient);
    }

    @Test
    void findBillOfLadingIdByReference_shouldReturnResult_whenValidReferenceAndHit() throws Exception {
        Reference ref = new Reference(ReferenceType.BillOfLadingNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        BLSearchResult blResult = new BLSearchResult();
        blResult.setCarrierBookingNumbers(List.of("OCBN"));
        blResult.setBlReferenceNumbers(List.of("BL"));
        blResult.setLastModifiedDateUtc(Date.from(Instant.now()));
        List<Hit> hits = new ArrayList<>();
        hits.add(Hit.builder().hits(new ArrayList<>()).result(blResult).build());
        Hit hit = new Hit();
        hit.setResult(blResult);
        hit.setHits(hits);
        SearchResult searchResult = new SearchResult();
        searchResult.setHits(hit);

        JestResult jestResult = mock(JestResult.class);
        when(jestResult.getResponseCode()).thenReturn(200);
        when(jestResult.getJsonString()).thenReturn(Json.toJsonString(searchResult));
        when(jestClient.execute(any())).thenReturn(jestResult);

        Optional<BLSearchResult> result = service.findBillOfLadingIdByReference(ref, 123);

        assertThat(result).isPresent();
        assertThat(result.get()).extracting("carrierBookingNumbers").isEqualTo(List.of("OCBN"));
        assertThat(result.get()) .extracting("blReferenceNumbers").isEqualTo(List.of("BL"));
    }

    @Test
    void findBillOfLadingIdByReference_shouldReturnEmpty_whenNoHits() throws Exception {
        Reference ref = new Reference(ReferenceType.BillOfLadingNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        BLSearchResult blResult = new BLSearchResult();
        blResult.setLastModifiedDateUtc(Date.from(Instant.now()));
        Hit hit = new Hit();
        hit.setResult(blResult);
        SearchResult searchResult = new SearchResult();
        searchResult.setHits(hit);

        JestResult jestResult = mock(JestResult.class);
        when(jestResult.getResponseCode()).thenReturn(200);
        when(jestResult.getJsonString()).thenReturn(Json.toJsonString(searchResult));
        when(jestClient.execute(any())).thenReturn(jestResult);

        Optional<BLSearchResult> result = service.findBillOfLadingIdByReference(ref, 123);

        assertThat(result).isEmpty();
    }

    @Test
    void findBillOfLadingIdByReference_shouldThrowException_whenInvalidReference() {
        Reference ref = new Reference(ReferenceType.INTTRASINumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        assertThatThrownBy(() -> service.findBillOfLadingIdByReference(ref, 123))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findBillOfLadingIdByReference_shouldReturnEmpty_whenExceptionThrown() throws Exception {
        Reference ref = new Reference(ReferenceType.BillOfLadingNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        when(jestClient.execute(any())).thenThrow(new RuntimeException("ES error"));

        Optional<BLSearchResult> result = service.findBillOfLadingIdByReference(ref, 123);

        assertThat(result).isEmpty();
    }

    @Test
    void getElasticsearchResults_shouldThrowRecoverableException_on429() throws Exception {
        JestResult jestResult = mock(JestResult.class);
        when(jestResult.getResponseCode()).thenReturn(429);
        when(jestResult.getErrorMessage()).thenReturn("Too many requests");
        when(jestClient.execute(any())).thenReturn(jestResult);

        Search search = mock(Search.class);

        assertThatThrownBy(() -> {
            // Use reflection to call private method for coverage
            var method = ElasticSearchService.class.getDeclaredMethod("getElasticsearchResults", io.searchbox.action.Action.class);
            method.setAccessible(true);
            method.invoke(service, search);
        }).hasCauseInstanceOf(RecoverableException.class);
    }

    @Test
    void buildSearch_shouldReturnSearch_whenValidReference() {
        Reference ref = new Reference(ReferenceType.BillOfLadingNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        Search search = service.buildSearch(ref, 123);
        assertThat(search).isNotNull();
    }

    @Test
    void buildSearch_shouldThrowException_whenInvalidReference() {
        Reference ref = new Reference(ReferenceType.ContractNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        assertThatThrownBy(() -> service.buildSearch(ref, 123))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buildIndexQuery_shouldBuildQuery() throws Exception {
        Reference ref = new Reference(ReferenceType.BillOfLadingNumber, "BL123", DateFormat.CCYYMMDD, "20231001", "20231001");
        BillOfLadingIndexAttributes attrs = BillOfLadingIndexAttributes.getBillOfLadingAttributes();

        var method = ElasticSearchService.class.getDeclaredMethod("buildIndexQuery", String.class, BillOfLadingIndexAttributes.class, Reference.class, Integer.class);
        method.setAccessible(true);
        Object result = method.invoke(service, ElasticsearchTypeName.bl.name(), attrs, ref, 123);

        assertThat(result).isNotNull();
    }
}