package com.inttra.mercury.vas.client.cma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.model.cma.constants.Locale;


public class CmaAssetClientTest {
    private static final String ASSERT_URL = "http://www.cma.com/assets";
    private static ExternalServiceDefinition serviceDefinition;
    private static CmaAssetClient cmaAssetClient;


   // static MockedStatic<URLEncoder> urlEncoder;

    @BeforeAll
    public static void setup() {
       // urlEncoder = Mockito.mockStatic(URLEncoder.class);
        serviceDefinition = new ExternalServiceDefinition();
        serviceDefinition.setUri(ASSERT_URL);
        cmaAssetClient = new CmaAssetClient(serviceDefinition);
    }

    @Test
    public void testNullLocale() {
        String asset = "value";
        String expectedResult = getExpected(ASSERT_URL, Locale.en_US.name(), asset);
        String actualResult = cmaAssetClient.transformToUrl(null, asset);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testEmptyLocale() {
        String asset = "value";
        String expectedResult = getExpected(ASSERT_URL, Locale.en_US.name(), asset);
        String actualResult = cmaAssetClient.transformToUrl("", asset);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testNullAsset() {
        String actualResult = cmaAssetClient.transformToUrl(Locale.es_ES.name(), null);
        assertNull(actualResult);
    }

    @Test
    public void testEmptyAsset() {
        String actualResult = cmaAssetClient.transformToUrl(Locale.es_ES.name(), "");
        assertNull(actualResult);
    }

    @Test
    public void testFailedEncoding() throws Exception {
      /*  Mockito.when(URLEncoder.encode(Mockito.anyString(), Mockito.anyString()))
                .thenThrow(new UnsupportedEncodingException("Mocked error"));*/
        try (MockedStatic<URLEncoder> dummyStatic = Mockito.mockStatic(URLEncoder.class)) {
            dummyStatic.when(() -> URLEncoder.encode(Mockito.anyString(), Mockito.anyString()))
                    .thenThrow(new UnsupportedEncodingException("Mocked error"));

            String asset = "value~";
            String expectedResult = getExpected(ASSERT_URL, Locale.fr_FR.name(), asset);
            String actualResult = cmaAssetClient.transformToUrl(Locale.fr_FR.name(), asset);
            assertEquals(expectedResult, actualResult);

        }

    }

    @Test
    public void testValidEncoding() {
        String asset = "value";
        String expectedResult = getExpected(ASSERT_URL, Locale.pt_PT.name(), asset);
        String actualResult = cmaAssetClient.transformToUrl(Locale.pt_PT.name(), asset);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testValidEncodingWithPlus() {
        String asset = "some+long+value in the name";
        String convertedAsset = asset
                .replaceAll("\\+", "%2B")
                .replaceAll(" ", "%20");
        String expectedResult = getExpected(ASSERT_URL, Locale.pt_PT.name(), convertedAsset);
        String actualResult = cmaAssetClient.transformToUrl(Locale.pt_PT.name(), asset);
        assertEquals(expectedResult, actualResult);
    }

    private String getExpected(String url, String locale, String asset) {
        return url + "/" + locale + "/" + asset;
    }
}