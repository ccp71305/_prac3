package networkservice.networkparticipant;

import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.networkparticipant.NetworkParticipantService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

public class NetworkParticipantServiceTest {

    private ServiceClient client;
    private ServiceDefinition serviceDefinition;
    private NetworkParticipantService networkParticipantService;

    @Before
    public void setUp() {
        client = mock(ServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://dummy-uri");
        networkParticipantService = new NetworkParticipantService(serviceDefinition, client);
    }

    @Test
    public void checkIfScacCodeExists_returnsTrueWhenParticipantsFound() {
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(mockResponse.readEntity(List.class)).thenReturn(List.of(new Object()));
        when(client.get(anyString(), eq(null), eq(Response.class))).thenReturn(Optional.of(mockResponse));

        boolean exists = networkParticipantService.checkIfScacCodeExists("CA20");
        assert exists;
        verify(mockResponse, times(1)).close();
    }

    @Test
    public void checkIfScacCodeExists_returnsFalseWhenNoParticipantsFound() {
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(Response.Status.OK.getStatusCode());
        when(mockResponse.readEntity(List.class)).thenReturn(Collections.emptyList());
        when(client.get(anyString(), eq(null), eq(Response.class))).thenReturn(Optional.of(mockResponse));

        boolean exists = networkParticipantService.checkIfScacCodeExists("CA21");
        assert !exists;
        verify(mockResponse, times(1)).close();
    }

    @Test
    public void checkIfScacCodeExists_returnsFalseWhenResponseNotOk() {
        Response mockResponse = mock(Response.class);
        when(mockResponse.getStatus()).thenReturn(Response.Status.BAD_REQUEST.getStatusCode());
        when(client.get(anyString(), eq(null), eq(Response.class))).thenReturn(Optional.of(mockResponse));

        boolean exists = networkParticipantService.checkIfScacCodeExists("CA22");
        assert !exists;
        verify(mockResponse, times(1)).close();
    }

    @Test
    public void checkIfScacCodeExists_returnsFalseWhenNoResponse() {
        when(client.get(anyString(), eq(null), eq(Response.class))).thenReturn(Optional.empty());

        boolean exists = networkParticipantService.checkIfScacCodeExists("CA23");
        assert !exists;
    }
}