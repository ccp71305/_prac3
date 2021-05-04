package com.inttra.mercury.sso.common.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.sso.common.model.UrlTest;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class UrlBuilderTest {
    private static final String URL_BUILDER_TEST_JSON_PATH = "sso/common/urlbuilder/urlbuildertest.json";

    @Test
    public void buildUrl_Test() throws IOException {
       List<UrlTest> urlTestList = ResourceHelper.getJsonResource(URL_BUILDER_TEST_JSON_PATH, new TypeReference<List<UrlTest>>() {});
        for (UrlTest urlTest : urlTestList) {
            testUrlBuild(urlTest);
        }
    }

    private void testUrlBuild(UrlTest urlTest) {
        System.out.println("Url Test for: " + urlTest.getName());
        Map<String, String> queryParamAsMap = getQueryParamAsMap(urlTest.getSsourl());
        String generatedUrl = UrlBuilder.builder().urlDetail(urlTest.getUrldetail()).urlParams(queryParamAsMap).build().buildUrl();
        System.out.println(String.format("MappedUrl: %s, GeneratedUrl: %s", urlTest.getMappedUrl(), generatedUrl));
        Assert.assertEquals(urlTest.getMappedUrl(), generatedUrl);
    }

    private Map<String, String> getQueryParamAsMap(String ssoUrl) {
        Map<String, String> result = new HashMap<>();
        try {
            URL url = new URL(ssoUrl);
            String[] queryParams = url.getQuery().split("&");
            if(queryParams.length > 0) {
                Arrays.stream(queryParams).forEach(param -> {
                    String[] keyVal = param.split("=");
                    result.put(keyVal[0], keyVal[1]);
                });
            }
        }catch (MalformedURLException mex) {
            throw new IllegalArgumentException(mex);
        }
        return result;
    }
}
