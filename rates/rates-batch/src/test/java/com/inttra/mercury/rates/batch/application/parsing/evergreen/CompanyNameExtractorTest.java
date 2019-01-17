package com.inttra.mercury.rates.batch.application.parsing.evergreen;

import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CompanyNameExtractorTest {
    private final CompanyNameExtractor companyNameExtractor = new CompanyNameExtractor();

    @Test
    public void shouldExtractCompanyName() {
        //given
        String fileName = "Customer Name_EGLV_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> companyName = companyNameExtractor.extractCompanyNameFromFileName(fileName);

        //then
        assertThat(companyName).hasValue("Customer Name");
    }

    @Test
    public void shouldFailNoEGLV() {
        //given
        String fileName = "Customer Name_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> companyName = companyNameExtractor.extractCompanyNameFromFileName(fileName);

        //then
        assertThat(companyName).isEmpty();
    }

    @Test
    public void shouldFailEmptyLine() {
        //given
        String fileName = "";
        //when
        Optional<String> companyName = companyNameExtractor.extractCompanyNameFromFileName(fileName);

        //then
        assertThat(companyName).isEmpty();
    }

    @Test
    public void shouldExtractFromFilePath() {
        //given
        String fileName = "rates_v1/Customer Name_EGLV_Route_Commodity_ContractNumber_123.csv";
        //when
        Optional<String> companyName = companyNameExtractor.extractCompanyNameFromFileName(fileName);

        //then
        assertThat(companyName).hasValue("Customer Name");
    }

    @Test
    public void shouldFailContinuousLine() {
        //given
        String fileName = "CustomerNameSAFMRouteCommodityContractNumber123.csv";
        //when
        Optional<String> companyName = companyNameExtractor.extractCompanyNameFromFileName(fileName);

        //then
        assertThat(companyName).isEmpty();
    }
}