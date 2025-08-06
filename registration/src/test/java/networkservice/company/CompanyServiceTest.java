package networkservice.company;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.model.ExceptionResponse;
import com.inttra.mercury.registration.networkservices.company.CompanyService;
import com.inttra.mercury.registration.networkservices.company.model.CompanyCreationRequest;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.contains;

public class CompanyServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private CompanyService companyService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        companyService = new CompanyService(serviceDefinition, client);
    }

    @Test
    public void testGenerateInttraCompanyId_ReturnsId() {
        Long expectedId = 12345L;
        when(client.get(anyString(), isNull(), eq(Long.class))).thenReturn(Optional.of(expectedId));

        Long result = companyService.generateInttraCompanyId();

        assertEquals(expectedId, result);
        verify(client).get(contains("/generateinttracompanyId"), isNull(), eq(Long.class));
    }

    @Test
    public void testGenerateInttraCompanyId_ReturnsNull() {
        when(client.get(anyString(), isNull(), eq(Long.class))).thenReturn(Optional.empty());

        Long result = companyService.generateInttraCompanyId();

        assertNull(result);
    }

    @Test
    public void testCreateCompany_Success() throws Exception {
        CompanyCreationRequest request = new CompanyCreationRequest();
        Response response = mock(Response.class);

        when(client.post(anyString(), eq(request), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.NO_CONTENT.getStatusCode());

        companyService.createCompany(request);

        verify(client).post(anyString(), eq(request), eq(Response.class));
        verify(response).close();
    }

    @Test
    public void testCreateCompany_Failure_ThrowsException() {
        CompanyCreationRequest request = new CompanyCreationRequest();
        Response response = mock(Response.class);
        ExceptionResponse exceptionResponse = new ExceptionResponse();
        exceptionResponse.setErrorMessages(Arrays.asList("Error1", "Error2"));

        when(client.post(anyString(), eq(request), eq(Response.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(Response.Status.BAD_REQUEST.getStatusCode());
        when(response.readEntity(ExceptionResponse.class)).thenReturn(exceptionResponse);

        try {
            companyService.createCompany(request);
            fail("Expected Exception to be thrown");
        } catch (Exception ex) {
            assertTrue(ex.getMessage().contains("Error1"));
            assertTrue(ex.getMessage().contains("Error2"));
        }
    }
}
