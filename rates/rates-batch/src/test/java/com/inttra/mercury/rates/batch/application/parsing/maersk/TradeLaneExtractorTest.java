package com.inttra.mercury.rates.batch.application.parsing.maersk;

import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class TradeLaneExtractorTest {
    private final TradeLaneExtractor tradeLaneExtractor = new TradeLaneExtractor();

    @Test
    public void shouldExtractTradeLaneAfterSafm() {
        //given
        String fileName = "Customer Name_SAFM_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isPresent().contains("Route");
    }

    @Test
    public void shouldExtractRouteAfterMaeu() {
        //given
        String fileName = "Customer Name_MAEU_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isPresent().contains("Route");
    }

    @Test
    public void shouldExtractFirstRoute() {
        //given
        String fileName = "Customer Name_SAFM_Route_Commodity_SAFM_Route2_ContractNumber_123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isPresent().contains("Route");
    }

    @Test
    public void shouldFailNoMaeuOrSafm() {
        //given
        String fileName = "Customer Name_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isEmpty();
    }

    @Test
    public void shouldExtractFromFilePath() {
        //given
        String fileName = "rates_v1/Customer Name_SAFM_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isPresent().contains("Route");
    }

    @Test
    public void shouldFailContinuousLine() {
        //given
        String fileName = "CustomerNameSAFMRouteCommodityContractNumber123.csv";
        //when
        Optional<String> tradeLane = tradeLaneExtractor.extractTradeLaneFromFileName(fileName);

        //then
        assertThat(tradeLane).isEmpty();
    }
}