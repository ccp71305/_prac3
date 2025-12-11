package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CommonClientTest {
    @Mock
    private Client client;

    private CommonClient commonClient;

    @BeforeEach
    public void setUp() throws Exception {
        commonClient = new CommonClient(client){
            @Override
            protected <T> T handleRequestAndResponse(final WebTarget webTarget,
                                                     final String method,
                                                     final int retries,
                                                     final MultivaluedMap<String, Object> headers,
                                                     final Function<Invocation.Builder, T> function,
                                                     final long startTime) {
                Exception lastException = null;
                for (int i = 0; i < retries; i++) {
                    final Invocation.Builder request = prepareRequest(webTarget, headers);
                    try {
                        return function.apply(request);
                    } catch (NotAuthorizedException | ServerErrorException | NotFoundException wae) {
                        lastException = wae;
                    } catch (WebApplicationException wae) {
                        return null;
                    } catch (Exception wae) {
                        throw wae;
                    }
                }
                throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
            }

        };
    }

}