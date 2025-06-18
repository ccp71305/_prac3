package com.inttra.mercury.booking.carrierrule;

import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsServiceImpl;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class OptionalValidationServiceTest {

    @Test
    public void getOptionalValidations_returnsEmptyListWhenCompanyIdIsNull() {
        NetworkServiceClient client = mock(NetworkServiceClient.class);
        ServiceDefinition serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://example.com");

        OptionalValidationsServiceImpl service = new OptionalValidationsServiceImpl(serviceDefinition, client);
        List<OptionalValidation> result = service.getOptionalValidations(null);

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void getOptionalValidations_returnsEmptyListWhenClientReturnsEmptyOptional() {
        NetworkServiceClient client = mock(NetworkServiceClient.class);
        ServiceDefinition serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(Mockito.anyString(), Mockito.any(), Mockito.any(GenericType.class))).thenReturn(Optional.empty());

        OptionalValidationsServiceImpl service = new OptionalValidationsServiceImpl(serviceDefinition, client);
        List<OptionalValidation> result = service.getOptionalValidations("companyId");

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void getOptionalValidations_returnsValidationsWhenClientReturnsData() {
        NetworkServiceClient client = mock(NetworkServiceClient.class);
        ServiceDefinition serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://example.com");

        List<OptionalValidation> validations = List.of(new OptionalValidation(123, ModuleType.Booking,"rule1",null,null,null,null),
                new OptionalValidation(456, ModuleType.Booking,"rule2",null,null,null,null));
        when(client.get(Mockito.anyString(), Mockito.any(), Mockito.any(GenericType.class))).thenReturn(Optional.of(validations));

        OptionalValidationsServiceImpl service = new OptionalValidationsServiceImpl(serviceDefinition, client);
        List<OptionalValidation> result = service.getOptionalValidations("companyId");

        Assertions.assertEquals(validations, result);
    }

    @Test
    public void listOptionalValidations_returnsEmptySetWhenNoValidationsExist() {
        NetworkServiceClient client = mock(NetworkServiceClient.class);
        ServiceDefinition serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://example.com");
        when(client.get(Mockito.anyString(), Mockito.any(), Mockito.any(GenericType.class))).thenReturn(Optional.empty());

        OptionalValidationsServiceImpl service = new OptionalValidationsServiceImpl(serviceDefinition, client);
        Set<String> result = service.listOptionalValidations("carrierId");

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void listOptionalValidations_filtersOutNullValues() {
        NetworkServiceClient client = mock(NetworkServiceClient.class);
        ServiceDefinition serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://example.com");

        List<OptionalValidation> validations = List.of(
                new OptionalValidation(123, ModuleType.Booking,"rule1",null,null,null,null),
                new OptionalValidation(123, ModuleType.Booking,null,null,null,null,null),
                new OptionalValidation(123, ModuleType.Booking,"rule2",null,null,null,null)
        );
        when(client.get(Mockito.anyString(), Mockito.any(), Mockito.any(GenericType.class))).thenReturn(Optional.of(validations));

        OptionalValidationsServiceImpl service = new OptionalValidationsServiceImpl(serviceDefinition, client);
        Set<String> result = service.listOptionalValidations("carrierId");

        Assertions.assertEquals(Set.of("rule1", "rule2"), result);
    }
    
}
