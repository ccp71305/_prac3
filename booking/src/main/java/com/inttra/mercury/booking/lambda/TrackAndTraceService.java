package com.inttra.mercury.booking.lambda;

import com.inttra.mercury.config.ParameterStoreLookup;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;

class TrackAndTraceService {

    static void sendToTNT(String bookingDetail, String tntApi, String tokenEnv) {

        final Invocation.Builder request = ClientBuilder.newClient().target(tntApi)
                .request(MediaType.APPLICATION_JSON_TYPE);
        ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
        String token = parameterStoreLookup.lookup(tokenEnv);
        Cookie cookie = new Cookie("TOKEN", token);
        request.cookie(cookie);

        // retry 3 times , then throw exception
        int i = 0;
        while (true) {
            try {
                request.post(Entity.entity(bookingDetail, MediaType.APPLICATION_JSON), String.class);
                break;
            } catch (WebApplicationException wae ) {
                i++;
                if (i == 2) {
                    throw wae;
                }
            } catch (Exception e) {
                i++;
                if (i == 2) {
                    throw e;
                }
            }
        }
    }
}
