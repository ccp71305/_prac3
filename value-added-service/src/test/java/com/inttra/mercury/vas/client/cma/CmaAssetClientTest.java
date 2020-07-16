package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class CmaAssetClientTest {
    private static final String ASSERT_URL = "http://www.cma.com/assets";
    private ExternalValueAddedServiceDefinition serviceDefinition;
    private CmaAssetClient cmaAssetClient;

    @Before
    public void setup() {
        serviceDefinition = new ExternalValueAddedServiceDefinition();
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
    public void testFailedEncoding(@Mocked URLEncoder urlEncoder) throws Exception {
        new Expectations() {{
            URLEncoder.encode(anyString, StandardCharsets.UTF_8.toString());
            result = new UnsupportedEncodingException("Mocked error");
        }};
        String asset = "value~";
        String expectedResult = getExpected(ASSERT_URL, Locale.fr_FR.name(), asset);
        String actualResult = cmaAssetClient.transformToUrl(Locale.fr_FR.name(), asset);
        assertEquals(expectedResult, actualResult);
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