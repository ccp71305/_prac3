package com.inttra.mercury.booking.networkservices;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionParameter;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionParameterType;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WebhookServiceTest {


    Client client;

    WebTarget target;

    WebHookService webHookService;

    Invocation.Builder builder;

    Response response;

    @BeforeEach
    public void setUp() {
        client = mock(Client.class);
        target = mock(WebTarget.class);
        builder = mock(Invocation.Builder.class);
        response = mock(Response.class);
        webHookService = new WebHookService(client);

        when(client.target(Mockito.anyString())).thenReturn(target);
        when(target.request()).thenReturn(builder);
        Mockito.doNothing().when(response).close();
    }


    @Test
    public void testPostSucess(){

        when(builder.post(Mockito.any(),Mockito.eq(Response.class))).thenReturn(response);

        Action action = new Action();
        action.setRefId("url");
        ActionParameter actionParameter = new ActionParameter();
        actionParameter.setActionParameterType(ActionParameterType.HEADER);
        actionParameter.setName("Authorization");
        actionParameter.setValue("Bearer jhfghj");
        action.setActionParameters(Collections.singletonList(actionParameter));

        webHookService.postToWebHookUrl(action,new BookingRequestContract(),null);

        verify(response, times(1)).close();

    }

    @Test
    public void testPost_400Exception(){

        when(response.getStatus()).thenReturn(400);
        when(builder.post(Mockito.any(),Mockito.eq(Response.class))).thenReturn(response);

        Action action = new Action();
        action.setRefId("url");
        ActionParameter actionParameter = new ActionParameter();
        actionParameter.setActionParameterType(ActionParameterType.HEADER);
        actionParameter.setName("Authorization");
        actionParameter.setValue("Bearer jhfghj");
        action.setActionParameters(Collections.singletonList(actionParameter));

        webHookService.postToWebHookUrl(action,new BookingRequestContract(),null);

        verify(response, times(1)).close();

    }

    @Test
    public void testPost_ForbiddenException(){

        when(builder.post(Mockito.any(),Mockito.eq(Response.class))).thenThrow(new ForbiddenException());

        Action action = new Action();
        action.setRefId("url");
        ActionParameter actionParameter = new ActionParameter();
        actionParameter.setActionParameterType(ActionParameterType.HEADER);
        actionParameter.setName("Authorization");
        actionParameter.setValue("Bearer jhfghj");
        action.setActionParameters(Collections.singletonList(actionParameter));

        Response result = webHookService.postToWebHookUrl(action,new BookingRequestContract(),null);

        Assertions.assertTrue(result==null);

    }

}
