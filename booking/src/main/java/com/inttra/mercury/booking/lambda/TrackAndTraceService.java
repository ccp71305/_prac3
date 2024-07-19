package com.inttra.mercury.booking.lambda;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.MediaType;

class TrackAndTraceService {

    static void sendToTNT(String bookingDetail, String tntApi, String token) {

        final Invocation.Builder request = ClientBuilder.newClient().target(tntApi)
                .request(MediaType.APPLICATION_JSON_TYPE);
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
