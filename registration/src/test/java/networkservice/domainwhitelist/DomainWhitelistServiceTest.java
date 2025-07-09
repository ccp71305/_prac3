package networkservice.domainwhitelist;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.model.ExceptionResponse;
import com.inttra.mercury.registration.networkservices.company.model.CompanyDomainWhitelist;
import com.inttra.mercury.registration.networkservices.domainwhitelist.DomainWhitelistService;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.verify;

public class DomainWhitelistServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private DomainWhitelistService domainWhitelistService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        domainWhitelistService = new DomainWhitelistService(serviceDefinition, client);
    }

    @Test
    public void testAddCompanyDomainWhitelist_Success() {
        String inttraCompanyId = "123";
        String businessEmail = "user@example.com";
        CompanyDomainWhitelist request = new CompanyDomainWhitelist();
        request.setInttraCompanyId(Integer.parseInt(inttraCompanyId));
        request.setDomain("example.com");

        CompanyDomainWhitelist responseEntity = new CompanyDomainWhitelist();
        responseEntity.setInttraCompanyId(123);
        responseEntity.setDomain("example.com");

        Response response = mock(Response.class);

        when(client.post(anyString(), any(CompanyDomainWhitelist.class), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(response.readEntity(CompanyDomainWhitelist.class)).thenReturn(responseEntity);

        CompanyDomainWhitelist result = domainWhitelistService.addCompanyDomainWhitelist(inttraCompanyId, businessEmail);

        assertNotNull(result);
        assertEquals((123), result.getInttraCompanyId());
        assertEquals("example.com", result.getDomain());
        verify(client).post(anyString(), any(CompanyDomainWhitelist.class), eq(Response.class));
    }

    @Test(expected = RuntimeException.class)
    public void testAddCompanyDomainWhitelist_ErrorResponse() {
        String inttraCompanyId = "456";
        String businessEmail = "user@fail.com";
        Response response = mock(Response.class);
        ExceptionResponse exceptionResponse = new ExceptionResponse();
        exceptionResponse.setErrorMessages(java.util.Arrays.asList("Some error"));

        when(client.post(anyString(), any(CompanyDomainWhitelist.class), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.BAD_REQUEST.getStatusCode());
        when(response.readEntity(ExceptionResponse.class)).thenReturn(exceptionResponse);

        try {
            domainWhitelistService.addCompanyDomainWhitelist(inttraCompanyId, businessEmail);
        } finally {
            verify(client).post(anyString(), any(CompanyDomainWhitelist.class), eq(Response.class));
        }
    }
}
