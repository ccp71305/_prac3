package com.inttra.mercury.oceanschedules.controller;

import static com.inttra.mercury.oceanschedules.controller.ElasticSearchAuthorizationFilterMockUp.SIGNED_HEADER_NAME;
import static com.inttra.mercury.oceanschedules.controller.ElasticSearchAuthorizationFilterMockUp.SIGNED_HEADER_VALUE;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit test for ElasticSearchAuthorizationFilter class
 *
 */
@RunWith(JMockit.class)
public class ElasticSearchAuthorizationFilterTest {
    
    private ElasticSearchAuthorizationFilterMockUp elasticSearchAuthFilterMockUp;
    private Client client;
    private ElasticSearchAuthorizationFilter esAuthFilter;
    
    @Mocked
    private ElasticSearchRequestSigner elasticSearchRequestSigner;
    
    @Mocked
    private ClientRequestContext clientRequestContext;
    
    public ElasticSearchAuthorizationFilterTest() {
    }
    
    @Before
    public void setUp() {
        client = ClientBuilder.newClient();
        esAuthFilter = new ElasticSearchAuthorizationFilter();
        elasticSearchAuthFilterMockUp = new ElasticSearchAuthorizationFilterMockUp();
    }
    
    @After
    public void tearDown() {
        client.close();
    }

    /**
     * Test registration of provider class ElasticSearchAuthorizationFilter
     */
    @Test
    public void testElasticSearchAuthorizationFilterClientRegistration() {
        System.out.println("testElasticSearchAuthorizationFilterClientRegistration");
        client.register(esAuthFilter);
        Assert.assertTrue(client.getConfiguration().isRegistered(ElasticSearchAuthorizationFilter.class));
    }
    
    /**
     * Test registration of provider class ElasticSearchAuthorizationFilter
     * success
     */
    @Test
    public void testElasticSearchAuthorizationFilterWebTargetRegistration() {
        System.out.println("testElasticSearchAuthorizationFilterWebTargetRegistration");
        WebTarget target = client.target(ElasticSearchAuthorizationFilterMockUp.GOOGLE_SEARCH_URL);
        target.register(esAuthFilter);
        Assert.assertTrue(target.getConfiguration().isRegistered(ElasticSearchAuthorizationFilter.class));
    }
    
    /**
     * Test addSignedHeadersToRequest method of class ElasticSearchAuthorizationFilter
     * success
     */
    @Test
    public void testAddSignedHeadersToRequestSuccess() {
        System.out.println("testAddSignedHeadersToRequestSuccess");
        try {
            elasticSearchAuthFilterMockUp.initializeFilterSuccessMockUp();
            new Expectations() {
                {
                    elasticSearchRequestSigner.buildSignedHeaders(anyString, anyString, anyString, withNotNull(), withNotNull(), withNotNull());
                    times = 1;
                    result = buildSignedHeadersMap();
                }
            };
            new Expectations() {
                {
                    clientRequestContext.getUri();
                    times = 1;
                    result = new URI(ElasticSearchAuthorizationFilterMockUp.GOOGLE_SEARCH_URL);

                    clientRequestContext.getHeaders().add(SIGNED_HEADER_NAME, SIGNED_HEADER_VALUE);
                    times = 1;
                }
            };
        } catch (URISyntaxException | UnsupportedEncodingException ex) {
            Assert.fail("MockUp initialization / Expectation failure");
        }
        Deencapsulation.invoke(esAuthFilter, "addSignedHeadersToRequest",
                new Class<?>[] { ClientRequestContext.class }, clientRequestContext);
    }
    
    /**
     * Test addSignedHeadersToRequest method of class ElasticSearchAuthorizationFilter
     * null service name
     */
    @Test
    public void testAddSignedHeadersToRequestNullServiceName() {
        System.out.println("testAddSignedHeadersToRequestNullServiceName");
        try {
            elasticSearchAuthFilterMockUp.initializeFilterNullServiceNameMockUp();
            new Expectations() {
                {
                    clientRequestContext.getUri();
                    times = 1;
                    result = new URI(ElasticSearchAuthorizationFilterMockUp.GOOGLE_SEARCH_URL);
                }
            };
        } catch (URISyntaxException | UnsupportedEncodingException ex) {
            Assert.fail("MockUp initialization / Expectation failure");
        }
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(esAuthFilter, "addSignedHeadersToRequest",
                new Class<?>[] { ClientRequestContext.class }, clientRequestContext);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_INVALID_ELASTIC_SEARCH_URL.getErrorCode(), errorCode);
    }
    
    /**
     * Test addSignedHeadersToRequest method of class ElasticSearchAuthorizationFilter
     * null region
     */
    @Test
    public void testAddSignedHeadersToRequestNullRegion() {
        System.out.println("testAddSignedHeadersToRequestNullRegion");
        try {
            elasticSearchAuthFilterMockUp.initializeFilterNullRegionMockUp();
            new Expectations() {
                {
                    clientRequestContext.getUri();
                    times = 1;
                    result = new URI(ElasticSearchAuthorizationFilterMockUp.GOOGLE_SEARCH_URL);
                }
            };
        } catch (URISyntaxException | UnsupportedEncodingException ex) {
            Assert.fail("MockUp initialization / Expectation failure");
        }
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(esAuthFilter, "addSignedHeadersToRequest",
                new Class<?>[] { ClientRequestContext.class }, clientRequestContext);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_INVALID_ELASTIC_SEARCH_URL.getErrorCode(), errorCode);
    }
    
    /**
     * Test addSignedHeadersToRequest method of class ElasticSearchAuthorizationFilter
     * null clientRequestContext
     */
    @Test
    public void testAddSignedHeadersToRequestNullClientRequestContext() {
        System.out.println("testAddSignedHeadersToRequestNullClientRequestContext");
        try {
            elasticSearchAuthFilterMockUp.initializeFilterSuccessMockUp();
        } catch (URISyntaxException | UnsupportedEncodingException ex) {
            Assert.fail("MockUp initialization / Expectation failure");
        }
        try {
            Deencapsulation.invoke(esAuthFilter, "addSignedHeadersToRequest",
                new Class<?>[] { ClientRequestContext.class }, (Object) null);
            Assert.fail("Expected NullPointerException to occur");
        } catch (NullPointerException ex) {
            Assert.assertSame("IOException occurred during execution", NullPointerException.class, ex.getClass());
        }
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * null region
     */
    @Test
    public void testExtractRegionNullRegion() {
        System.out.println("testExtractRegionNullRegion");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, (Object) null);
        Assert.assertEquals("Expected null result returned ", null, result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * malformed url 1 parts
     */
    @Test
    public void testExtractRegionMalformedUrl1Parts() {
        System.out.println("testExtractRegionMalformedUrl1Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, "myNewElasticUrlcom");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * malformed url 2 parts
     */
    @Test
    public void testExtractRegionMalformedUrl2Parts() {
        System.out.println("testExtractRegionMalformedUrl2Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, "myNewElasticUrl.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * malformed url 3 parts
     */
    @Test
    public void testExtractRegionMalformedUrl3Parts() {
        System.out.println("testExtractRegionMalformedUrl3Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, "myNewElastic.url.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * malformed url 4 parts
     */
    @Test
    public void testExtractRegionMalformedUrl4Parts() {
        System.out.println("testExtractRegionMalformedUrl4Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, "myNewElastic.url.someregion.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * success 5 parts
     */
    @Test
    public void testExtractRegionSuccess() {
        System.out.println("testExtractRegionSuccess");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, ElasticSearchAuthorizationFilterMockUp.ELASTIC_SEARCH_URL);
        Assert.assertEquals("Expected result us-east-1 ", "us-east-1", result);
    }
    
    /**
     * Test extractRegion method of class ElasticSearchAuthorizationFilter
     * malformed url 6 parts
     */
    @Test
    public void testExtractRegionMalformedUrl6Parts() {
        System.out.println("testExtractRegionMalformedUrl6Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractRegion",
                new Class<?>[] { String.class }, "mynew.elastic.url.someregion.someservice.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * null serviceName
     */
    @Test
    public void testExtractServiceNameNullServiceName() {
        System.out.println("testExtractServiceNameNullServiceName");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, (Object) null);
        Assert.assertEquals("Expected null result returned ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * malformed url 1 parts
     */
    @Test
    public void testExtractServiceNameMalformedUrl1Parts() {
        System.out.println("testExtractServiceNameMalformedUrl1Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, "myNewElasticUrlcom");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * malformed url 2 parts
     */
    @Test
    public void testExtractServiceNameMalformedUrl2Parts() {
        System.out.println("testExtractServiceNameMalformedUrl2Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, "myNewElasticUrl.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * malformed url 3 parts
     */
    @Test
    public void testExtractServiceNameMalformedUrl3Parts() {
        System.out.println("testExtractServiceNameMalformedUrl3Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, "myNewElastic.url.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * malformed url 4 parts
     */
    @Test
    public void testExtractServiceNameMalformedUrl4Parts() {
        System.out.println("testExtractServiceNameMalformedUrl4Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, "myNewElastic.url.someregion.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * success 5 parts
     */
    @Test
    public void testExtractServiceNameSuccess() {
        System.out.println("testExtractServiceNameSuccess");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, ElasticSearchAuthorizationFilterMockUp.ELASTIC_SEARCH_URL);
        Assert.assertEquals("Expected result us-east-1 ", "es", result);
    }
    
    /**
     * Test extractServiceName method of class ElasticSearchAuthorizationFilter
     * malformed url 6 parts
     */
    @Test
    public void testExtractServiceNameMalformedUrl6Parts() {
        System.out.println("testExtractServiceNameMalformedUrl6Parts");
        String result = Deencapsulation.invoke(esAuthFilter, "extractServiceName",
                new Class<?>[] { String.class }, "mynew.elastic.url.someregion.someservice.com");
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test getQueryParamMap method of class ElasticSearchAuthorizationFilter
     * null
     */
    @Test
    public void testGetQueryParamMapNull() {
        System.out.println("testGetQueryParamMapNull");
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getQueryParamMap",
                new Class<?>[] { String.class }, (Object) null);
        Assert.assertEquals("Expected empty result ", 0, result.size());
    }
    
    /**
     * Test getQueryParamMap method of class ElasticSearchAuthorizationFilter
     * success correct map size
     */
    @Test
    public void testGetQueryParamMapSuccessCorrectMapSize() {
        System.out.println("testGetQueryParamMapSuccessCorrectMapSize");
        String queryParams = "param1=abc&param2=xyz";
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getQueryParamMap",
                new Class<?>[] { String.class }, queryParams);
        Assert.assertEquals("Expected result size = 2 ", 2, result.size());
    }
    
    /**
     * Test getQueryParamMap method of class ElasticSearchAuthorizationFilter
     * success correct map value 1st param
     */
    @Test
    public void testGetQueryParamMapSuccessCorrectMapValue1stParam() {
        System.out.println("testGetQueryParamMapSuccessCorrectMapValue1stParam");
        String queryParams = "param1=abc&param2=xyz";
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getQueryParamMap",
                new Class<?>[] { String.class }, queryParams);
        Assert.assertEquals("Expected result value for param 1 = abc ", "abc", result.get("param1"));
    }
    
    /**
     * Test getQueryParamMap method of class ElasticSearchAuthorizationFilter
     * success correct map value 2nd param
     */
    @Test
    public void testGetQueryParamMapSuccessCorrectMapValue2ndParam() {
        System.out.println("testGetQueryParamMapSuccessCorrectMapValue2ndParam");
        String queryParams = "param1=abc&param2=xyz";
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getQueryParamMap",
                new Class<?>[] { String.class }, queryParams);
        Assert.assertEquals("Expected result value for param 2 = xyz ", "xyz", result.get("param2"));
    }
    
    /**
     * Test getHeaderMap method of class ElasticSearchAuthorizationFilter
     * null
     */
    @Test
    public void testGetHeaderMapNull() {
        System.out.println("testGetHeaderMapNull");
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getHeaderMap",
                new Class<?>[] { MultivaluedMap.class }, (Object) null);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test getHeaderMap method of class ElasticSearchAuthorizationFilter
     * success
     */
    @Test
    public void testGetHeaderMapSuccess() {
        System.out.println("testGetHeaderMapSuccess");
        MultivaluedMap<String, Object> mmap = new MultivaluedHashMap<>();
        List<Object> headerValues = new ArrayList<>();
        headerValues.add("value1");
        mmap.put("header1", headerValues);
        Map<String, String> result = Deencapsulation.invoke(esAuthFilter, "getHeaderMap",
                new Class<?>[] { MultivaluedMap.class }, mmap);
        Assert.assertEquals("Expected header value = value1 ", "value1", result.get("header1"));
    }
    
    /**
     * Test getEntityByteArray method of class ElasticSearchAuthorizationFilter
     * success
     */
    @Test
    public void testGetEntityByteArraySuccess() {
        System.out.println("testGetEntityByteArraySuccess");
        Object input = "somePayload";
        byte[] expectedByteArray = input.toString().getBytes();
        byte[] result = Deencapsulation.invoke(esAuthFilter, "getEntityByteArray",
                new Class<?>[] { Object.class }, input);
        Assert.assertEquals("Expected empty byte[] ", Arrays.toString(expectedByteArray), Arrays.toString(result));
    }
    
    /**
     * Test getEntityByteArray method of class ElasticSearchAuthorizationFilter
     * null
     */
    @Test
    public void testGetEntityByteArrayNull() {
        System.out.println("testGetEntityByteArrayNull");
        Object input = null;
        byte[] expectedByteArray = "".getBytes();
        byte[] result = Deencapsulation.invoke(esAuthFilter, "getEntityByteArray",
                new Class<?>[] { Object.class }, input);
        Assert.assertEquals("Expected empty byte[] ", Arrays.toString(expectedByteArray), Arrays.toString(result));
    }
    
    /**
     * Test getEntityByteArray method of class ElasticSearchAuthorizationFilter
     * success
     */
    @Test
    public void testGetEntityByteArrayEmpty() {
        System.out.println("testGetEntityByteArrayEmpty");
        Object input = "";
        byte[] expectedByteArray = input.toString().getBytes();
        byte[] result = Deencapsulation.invoke(esAuthFilter, "getEntityByteArray",
                new Class<?>[] { Object.class }, input);
        Assert.assertEquals("Expected empty byte[] ", Arrays.toString(expectedByteArray), Arrays.toString(result));
    }
    
    private Map<String, Object> buildSignedHeadersMap() {
        Map<String, Object> signedHeaders = new HashMap<>();
        signedHeaders.put(SIGNED_HEADER_NAME, SIGNED_HEADER_VALUE);
        return signedHeaders;
    }
}

