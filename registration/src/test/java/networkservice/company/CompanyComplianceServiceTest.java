package networkservice.company;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.company.CompanyComplianceService;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceRequest;
import com.inttra.mercury.registration.networkservices.company.model.NPComplianceResponse;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;


public class CompanyComplianceServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private CompanyComplianceService companyComplianceService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        companyComplianceService = new CompanyComplianceService(serviceDefinition, client);
    }

    @Test
    public void testDoCompanyCompliance_ReturnsResponse() {
        NPComplianceRequest request = new NPComplianceRequest();
        NPComplianceResponse expectedResponse = new NPComplianceResponse();

        when(client.post(anyString(), eq(request), eq(NPComplianceResponse.class))).thenReturn(expectedResponse);

        NPComplianceResponse result = companyComplianceService.doCompanyCompliance(request);

        assertNotNull(result);
        assertEquals(expectedResponse, result);
        verify(client).post(eq("http://dummy-uri"), eq(request), eq(NPComplianceResponse.class));
    }

    @Test
    public void testDoCompanyCompliance_ReturnsNull() {
        NPComplianceRequest request = new NPComplianceRequest();

        when(client.post(anyString(), eq(request), eq(NPComplianceResponse.class))).thenReturn(null);

        NPComplianceResponse result = companyComplianceService.doCompanyCompliance(request);

        assertNull(result);
        verify(client).post(eq("http://dummy-uri"), eq(request), eq(NPComplianceResponse.class));
    }
}
