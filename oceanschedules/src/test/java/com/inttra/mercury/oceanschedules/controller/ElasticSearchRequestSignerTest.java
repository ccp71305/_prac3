package com.inttra.mercury.oceanschedules.controller;

import com.google.common.base.Optional;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.regex.Pattern;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for ElasticSearchRequestSigner
 * 
 */
@RunWith(JMockit.class)
public class ElasticSearchRequestSignerTest {

    private ElasticSearchRequestSignerMockUp esRequestSignerMockUp;
    
    private ElasticSearchRequestSigner signer;

    public ElasticSearchRequestSignerTest() {
    }

    @Before
    public void setUp() {
        esRequestSignerMockUp = new ElasticSearchRequestSignerMockUp();
        esRequestSignerMockUp.initializeConstructorMockUp();
        signer = new ElasticSearchRequestSigner(ElasticSearchRequestSignerMockUp.SERVICE_NAME, ElasticSearchRequestSignerMockUp.REGION);
    }

    /**
     * Test of getCurrentTimeStamp method, of class ElasticSearchRequestSigner.
     * success valid format
     */
    @Test
    public void testGetCurrentTimeStampSuccessValidFormat() {
        System.out.println("testGetCurrentTimeStampSuccessValidFormat");
        String result = Deencapsulation.invoke(signer, "getCurrentTimeStamp");
        try {
            ZonedDateTime.parse(result, DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneId.systemDefault()));
        } catch (DateTimeParseException ex) {
            System.out.println(ex);
            Assert.fail("Invalid date time format");
        }
    }
    
    /**
     * Test of getCurrentTimeStamp method, of class ElasticSearchRequestSigner.
     * success valid datetime
     */
    @Test
    public void testGetCurrentTimeStampSuccessValidDate() {
        System.out.println("testGetCurrentTimeStampSuccessValidDate");
        String result = Deencapsulation.invoke(signer, "getCurrentTimeStamp");
        try {
            ZonedDateTime parsedResultDate = ZonedDateTime.parse(result, DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute()));
            ZonedDateTime upperBound = now.plusSeconds(3);
            ZonedDateTime lowerBound = now.minusSeconds(3);
            Assert.assertTrue("Time generated within reasonable constraints (3 second window)", parsedResultDate.isBefore(upperBound) && parsedResultDate.isAfter(lowerBound));
        } catch (DateTimeParseException ex) {
            System.out.println(ex);
            Assert.fail("Invalid date time format");
        }
    }
    
    /**
     * Test of getCredentialScope method, of class ElasticSearchRequestSigner
     * valid time frame
     */
    @Test
    public void testGetCredentialScopeValidTimeFrame() {
        System.out.println("testGetCredentialScopeValidTimeFrame");
        String timeString = null;
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(signer, "getCredentialScope", new Class<?>[] { String.class }, timeString );
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME.getErrorCode(),
                errorCode);
    }
    
    /**
     * Test of getCredentialScope method, of class ElasticSearchRequestSigner
     * null
     */
    @Test
    public void testGetCredentialScopeNull() {
        System.out.println("testGetCredentialScopeNull");
        String timeString = null;
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(signer, "getCredentialScope", new Class<?>[] { String.class }, timeString );
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_AUTHORIZATIONS_INVALID_ELASTIC_SCOPE_TIME.getErrorCode(),
                errorCode);
    }
    
    /**
     * Test of getCredentialScope method, of class ElasticSearchRequestSigner
     * empty
     */
    @Test
    public void testGetCredentialScopeEmpty() {
        System.out.println("testGetCredentialScopeEmpty");
        String result = Deencapsulation.invoke(signer, "getCredentialScope", new Class<?>[] { String.class }, "" );
        Assert.assertEquals("Expected result = ", "/MyRegion/MyService/aws4_request", result);
    }
    
    /**
     * Test of getCredentialScope method, of class ElasticSearchRequestSigner
     * success
     */
    @Test
    public void testGetCredentialScopeSuccess() {
        System.out.println("testGetCredentialScopeEmpty");
        String result = Deencapsulation.invoke(signer, "getCredentialScope", new Class<?>[] { String.class }, "20170707T143012Z" );
        Assert.assertEquals("Expected result = ", "20170707/MyRegion/MyService/aws4_request", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * null all
     */
    @Test
    public void testBuildCanonicalRequestNullAll() {
        System.out.println("testBuildCanonicalRequestNullAll");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                (Object) null, (Object) null, (Object) null, (Object) null, (Object) null, (Object) null );
        Assert.assertEquals("", "null\nnull\n?param1=value1&param2=value2\nnull\nnull\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * method only
     */
    @Test
    public void testBuildCanonicalRequestMethodOnly() {
        System.out.println("testBuildCanonicalRequestMethodOnly");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", (Object) null, (Object) null, (Object) null, (Object) null, (Object) null );
        Assert.assertEquals("", "GET\nnull\n?param1=value1&param2=value2\nnull\nnull\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * method + uri only
     */
    @Test
    public void testBuildCanonicalRequestMethodPlusUriOnly() {
        System.out.println("testBuildCanonicalRequestMethodPlusUriOnly");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", "xyz.abc.com", (Object) null, (Object) null, (Object) null, (Object) null );
        Assert.assertEquals("", "GET\nxyz.abc.com\n?param1=value1&param2=value2\nnull\nnull\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * method + uri + headers only
     */
    @Test
    public void testBuildCanonicalRequestMethodPlusUriPlusHeaders() {
        System.out.println("testBuildCanonicalRequestMethodPlusUriPlusHeaders");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", "xyz.abc.com", (Object) null, "header1,header2,header3", (Object) null, (Object) null );
        Assert.assertEquals("", "GET\nxyz.abc.com\n?param1=value1&param2=value2\nheader1,header2,header3\nnull\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * null query params null payload
     */
    @Test
    public void testBuildCanonicalRequestNullQueryParamsNullPayload() {
        System.out.println("testBuildCanonicalRequestNullQueryParamsNullPayload");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", "xyz.abc.com", (Object) null, "header1,header2,header3", "content-type,accept", (Object) null );
        Assert.assertEquals("", "GET\nxyz.abc.com\n?param1=value1&param2=value2\nheader1,header2,header3\ncontent-type,accept\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * null payload
     */
    @Test
    public void testBuildCanonicalRequestNullPayload() {
        System.out.println("testBuildCanonicalRequestNullPayload");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        Map<String, String> queryParamMap = new HashMap<>();
        queryParamMap.put("param1", "value1");
        queryParamMap.put("param2", "value2");
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", "xyz.abc.com", queryParamMap, "header1,header2,header3", "content-type,accept", (Object) null );
        Assert.assertEquals("", "GET\nxyz.abc.com\n?param1=value1&param2=value2\nheader1,header2,header3\ncontent-type,accept\n", result);
    }
    
    /**
     * Test of buildCanonicalRequest method, of class ElasticSearchRequestSigner
     * success
     */
    @Test
    public void testBuildCanonicalRequestSuccess() {
        System.out.println("testBuildCanonicalRequestSuccess");
        esRequestSignerMockUp.initializeBuildCanonicalRequestSuccessMockUp();
        Map<String, String> queryParamMap = new HashMap<>();
        queryParamMap.put("param1", "value1");
        queryParamMap.put("param2", "value2");
        String result = Deencapsulation.invoke(signer, "buildCanonicalRequest", new Class<?>[] { String.class, String.class, Map.class, String.class, String.class, byte[].class },
                "GET", "xyz.abc.com", queryParamMap, "header1,header2,header3", "content-type,accept", "qwertyuiop".getBytes() );
        Assert.assertEquals("", "GET\nxyz.abc.com\n?param1=value1&param2=value2\nheader1,header2,header3\ncontent-type,accept\nabcde12345", result);
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * null all
     */
    @Test
    public void testFilterValidHeaderNullAll() {
        System.out.println("testFilterValidHeaderNullAll");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, (Object) null, (Object) null);
        Assert.assertEquals("Expected Optional absent", false, result.isPresent());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * null all
     */
    @Test
    public void testFilterValidHeaderNullMethod() {
        System.out.println("testFilterValidHeaderNullMethod");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Accept", "application/json");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), (Object) null);
        Assert.assertEquals("Expected accept header returned", "accept:application/json", result.get());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * null method Content-Length header
     */
    @Test
    public void testFilterValidHeaderNullMethodContentLengthHeaderZero() {
        System.out.println("testFilterValidHeaderNullMethodContentLengthHeader");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Content-Length", "0");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), (Object) null);
        Assert.assertEquals("Expected content length header returned without value ", "content-length:", result.get());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * GET method Content-Length header
     */
    @Test
    public void testFilterValidHeaderGETMethodContentLengthHeaderZero() {
        System.out.println("testFilterValidHeaderGETMethodContentLengthHeaderZero");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Content-Length", "0");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), "GET");
        Assert.assertEquals("Expected content length header returned without value ", "content-length:", result.get());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * POST method Content-Length header
     */
    @Test
    public void testFilterValidHeaderPOSTMethodContentLengthHeaderZero() {
        System.out.println("testFilterValidHeaderPOSTMethodContentLengthHeaderZero");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Content-Length", "0");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), "POST");
        Assert.assertEquals("Expected content-length header returned ", "content-length:0", result.get());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * connection header removed
     */
    @Test
    public void testFilterValidHeaderConnectionHeaderRemoved() {
        System.out.println("testFilterValidHeaderSuccess");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Connection", "keep-alive");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), "GET");
        Assert.assertEquals("Expected Optional absent", false, result.isPresent());
    }
    
    /**
     * Test of filterValidHeader method, of class ElasticSearchRequestSigner
     * success
     */
    @Test
    public void testFilterValidHeaderSuccess() {
        System.out.println("testFilterValidHeaderSuccess");
        TreeMap<String, Object> headerMap = new TreeMap<>();
        headerMap.put("Accept", "application/json");
        Optional<String> result = Deencapsulation.invoke(signer, "filterValidHeader", new Class<?>[] { Entry.class, String.class }, headerMap.firstEntry(), "GET");
        Assert.assertEquals("Expected accept header returned", "accept:application/json", result.get());
    }
}
