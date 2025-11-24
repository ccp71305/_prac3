package com.inttra.mercury.rates.spot.clients.maersk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.rates.config.ExternalServiceDefinition;

public class MaerskTermsAndConditionsClientTest {
    private final static String URI = "uri";

    private ExternalServiceDefinition externalServiceDefinition;

    @BeforeEach
    public void setup() {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setUri(URI);
    }

    @Test
    public void getUrlWithNullUri() {
        externalServiceDefinition.setUri(null);
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertNull(maerskTermsAndConditionsClient.getUrl());
    }

    @Test
    public void getUrlWithEmptyUri() {
        externalServiceDefinition.setUri("");
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals("", maerskTermsAndConditionsClient.getUrl());
    }

    @Test
    public void getUrlWithValidUri() {
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals(URI, maerskTermsAndConditionsClient.getUrl());
    }

    @Test
    public void getSpanishUrlWithNullUri() {
        externalServiceDefinition.setUri(null);
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals("null-spanish", maerskTermsAndConditionsClient.getLanguageSpecificUrl("es"));
    }

    @Test
    public void getSpanishUrlWithEmptyUri() {
        externalServiceDefinition.setUri("");
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals("-spanish", maerskTermsAndConditionsClient.getLanguageSpecificUrl("es"));
    }

    @Test
    public void getSpanishUrlWithValidUri() {
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals(URI + "-spanish", maerskTermsAndConditionsClient.getLanguageSpecificUrl("es"));
    }

    @Test
    public void getUnknownLanguageUrlWithValidUri() {
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals(URI, maerskTermsAndConditionsClient.getLanguageSpecificUrl("nothing"));
    }

    @Test
    public void getNullLanguageUrlWithValidUri() {
        MaerskTermsAndConditionsClient maerskTermsAndConditionsClient = new MaerskTermsAndConditionsClient(externalServiceDefinition);
        assertEquals(URI, maerskTermsAndConditionsClient.getLanguageSpecificUrl(null));
    }
}