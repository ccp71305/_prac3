package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.model.ServiceDiscoveryConfig;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

import java.util.List;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import org.junit.runner.RunWith;

/**
 * Unit tests for the OSRestExchangeService class
 * 
 */

@RunWith(JMockit.class)
public class OSRestExchangeServiceTest {
    
    private final Client client = ClientBuilder.newClient();
    
    private final OSRestExchangeService osRestExchangeService;
    
    public OSRestExchangeServiceTest() {
        osRestExchangeService = new OSRestExchangeServiceImpl();
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of applyDefaultGetHeaders method, of class OSRestExchangeService.
     * null request
     */
    @Test
    public void testApplyDefaultGetHeadersNullRequest() {
        System.out.println("testApplyDefaultGetHeadersNullRequest");
        Invocation.Builder request = null;
        Invocation.Builder result = osRestExchangeService.applyDefaultGetHeaders(request);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of applyDefaultPostHeaders method, of class OSRestExchangeService.
     * null request
     */
    @Test
    public void testApplyDefaultPostHeadersNullRequest() {
        System.out.println("testApplyDefaultPostHeadersNullRequest");
        Invocation.Builder request = null;
        Invocation.Builder result = osRestExchangeService.applyDefaultPostHeaders(request);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of applyDefaultPutHeaders method, of class OSRestExchangeService.
     * null request
     */
    @Test
    public void testApplyDefaultPutHeadersNullRequest() {
        System.out.println("testApplyDefaultPutHeadersNullRequest");
        Invocation.Builder request = null;
        Invocation.Builder result = osRestExchangeService.applyDefaultPutHeaders(request);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of applyDefaultPatchHeaders method, of class OSRestExchangeService.
     * null request
     */
    @Test
    public void testApplyDefaultPatchHeadersNullRequest() {
        System.out.println("testApplyDefaultPatchHeadersNullRequest");
        Invocation.Builder request = null;
        Invocation.Builder result = osRestExchangeService.applyDefaultPatchHeaders(request);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of applyDefaultDeleteHeaders method, of class OSRestExchangeService.
     * null request
     */
    @Test
    public void testApplyDefaultDeleteHeadersNullRequest() {
        System.out.println("testApplyDefaultDeleteHeadersNullRequest");
        Invocation.Builder request = null;
        Invocation.Builder result = osRestExchangeService.applyDefaultDeleteHeaders(request);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of applyDefaultGetHeaders method, of class OSRestExchangeService.
     * success
     */
    @Test
    public void testApplyDefaultGetHeadersSuccess() {
        System.out.println("testApplyDefaultGetHeadersSuccess");
        WebTarget webTarget = client.target("myUri");
        Invocation.Builder request = webTarget.request();
        Invocation.Builder result = osRestExchangeService.applyDefaultGetHeaders(request);
        Assert.assertEquals("Expected Invocation.Builder object ", request, result);
    }

    /**
     * Test of applyDefaultPostHeaders method, of class OSRestExchangeService.
     * success
     */
    @Test
    public void testApplyDefaultPostHeadersSuccess() {
        System.out.println("testApplyDefaultPostHeadersSuccess");
        WebTarget webTarget = client.target("myUri");
        Invocation.Builder request = webTarget.request();
        Invocation.Builder result = osRestExchangeService.applyDefaultPostHeaders(request);
        Assert.assertEquals("Expected Invocation.Builder object ", request, result);
    }

    /**
     * Test of applyDefaultPutHeaders method, of class OSRestExchangeService.
     * success
     */
    @Test
    public void testApplyDefaultPutHeadersSuccess() {
        System.out.println("testApplyDefaultPutHeadersSuccess");
        WebTarget webTarget = client.target("myUri");
        Invocation.Builder request = webTarget.request();
        Invocation.Builder result = osRestExchangeService.applyDefaultPutHeaders(request);
        Assert.assertEquals("Expected Invocation.Builder object ", request, result);
    }

    /**
     * Test of applyDefaultPatchHeaders method, of class OSRestExchangeService.
     * success
     */
    @Test
    public void testApplyDefaultPatchHeadersSuccess() {
        System.out.println("testApplyDefaultPatchHeadersSuccess");
        WebTarget webTarget = client.target("myUri");
        Invocation.Builder request = webTarget.request();
        Invocation.Builder result = osRestExchangeService.applyDefaultPatchHeaders(request);
        Assert.assertEquals("Expected Invocation.Builder object ", request, result);
    }

    /**
     * Test of applyDefaultDeleteHeaders method, of class OSRestExchangeService.
     * success
     */
    @Test
    public void testApplyDefaultDeleteHeadersSuccess() {
        System.out.println("testApplyDefaultDeleteHeadersSuccess");
        WebTarget webTarget = client.target("myUri");
        Invocation.Builder request = webTarget.request();
        Invocation.Builder result = osRestExchangeService.applyDefaultDeleteHeaders(request);
        Assert.assertEquals("Expected Invocation.Builder object ", request, result);
    }
    
    /**
     *
     */
    public class OSRestExchangeServiceImpl implements OSRestExchangeService {
        @Override
        public <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Object payload, Class<T> responseClass) {
            return null;
        }
    }
    
}
