package com.inttra.mercury.sso.common.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.utils.misc.ResourceHelper;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class UrlBuilderTest {

    private static final String TEST_KEY_URL_DETAIL = "urldetail";
    private static final String TEST_KEY_SSO_URL = "ssourl";
    private static final String TEST_KEY_MAPPED_URL = "mappedUrl";


    @Test
    public void buildUrl_dashboard() throws IOException {
        testUrlBuild("sso/common/urlbuilder/dashboard.json");
    }

    private void testUrlBuild(String resourcePath) throws IOException {
        String urlTestDataAsString = ResourceHelper.getResourceAsString(resourcePath);
        JsonNode mappedNodes = JsonSupport.fromJson(urlTestDataAsString, JsonNode.class);
        UrlDetail urlDetail = JsonSupport.fromJson(mappedNodes.get(TEST_KEY_URL_DETAIL).toString(), UrlDetail.class);
        Map<String, String> queryParamAsMap = getQueryParamAsMap(mappedNodes.get(TEST_KEY_SSO_URL).textValue());
        String mappedUrl = mappedNodes.get(TEST_KEY_MAPPED_URL).textValue();
        String generatedUrl = UrlBuilder.builder().urlDetail(urlDetail).urlParams(queryParamAsMap).build().buildUrl();
        Assert.assertEquals(mappedUrl, generatedUrl);
    }

    private Map<String, String> getQueryParamAsMap(String ssoUrl) throws MalformedURLException {
        Map<String, String> result = new HashMap<>();
        URL url = new URL(ssoUrl);
        String[] queryParams = url.getQuery().split("&");
        if(queryParams.length > 0) {
            Arrays.stream(queryParams).forEach(param -> {
                String[] keyVal = param.split("=");
                result.put(keyVal[0], keyVal[1]);
            });
        }
        return result;
    }
}
