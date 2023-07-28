package com.inttra.mercury.providers.ebl.wavebl.registration.client;

import com.amazonaws.util.IOUtils;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Singleton
public class WaveBlClient {

    private static final String WAVE_BL_SERVICE_KEY = "wavebl-registration-by-jwt";
    private final Client jerseyClient;
    private final String waveBlRegistrationUrl;
    private final ServiceDefinition serviceDefinition;

    private RSA rsa = new RSA();

    @Inject
    public WaveBlClient(Client jerseyClient, @Named(WAVE_BL_SERVICE_KEY) ServiceDefinition serviceDefinition) {
        this.jerseyClient = jerseyClient;
        this.waveBlRegistrationUrl = serviceDefinition.getUri();
        this.serviceDefinition = serviceDefinition;
    }

    public Optional<WaveBLResponse> registerWaveBlBusinessUnit(WaveBLRegistrationFormRequestDto payload, String invitationCode) {
        Invocation.Builder request = jerseyClient.target(waveBlRegistrationUrl)
                .request();
        Form form = new Form();
        String jwtToken = generateJwtToken(payload);
        form.param("JWT", jwtToken);
        form.param("invitationCode", invitationCode);

        WaveBLResponse result = null;
        try {
            result = getWaveBLResponse(request.post(Entity.entity(form, MediaType.APPLICATION_FORM_URLENCODED)));
        } catch (WebApplicationException e) {
            Response response = e.getResponse();
            if (response != null && response.getEntity() != null) {
                if (response.getEntity() instanceof InputStream) {
                    String responseStr = null;
                    try {
                        responseStr = IOUtils.toString((InputStream) response.getEntity());
                        result = JsonSupport.fromJson(responseStr, WaveBLResponse.class);
                    } catch (Exception ee) {
                        log.error("Could not read response.getEntity() as an InputStream: {}", Strings.nullToEmpty(responseStr));
                        result = WaveBLResponse.builder()
                                .errorCode(e.getResponse().getStatus())
                                .errorMessage(Strings.nullToEmpty(responseStr))
                                .exception(e.getMessage())
                                .build();
                    }
                } else {
                    result = JsonSupport.fromJson(response.readEntity(String.class), WaveBLResponse.class);
                }
            }
        }
        return Optional.ofNullable(result);
    }

    private WaveBLResponse getWaveBLResponse(Response response) {
        WaveBLResponse result = null;
        if (response.getEntity() instanceof InputStream) {
            String responseStr = null;
            try {
                responseStr = IOUtils.toString((InputStream) response.getEntity());
                result = JsonSupport.fromJson(responseStr, WaveBLResponse.class);
            } catch (Exception ee) {
                log.error("Could not read response.getEntity() as an InputStream: {}", Strings.nullToEmpty(responseStr));
                result = WaveBLResponse.builder()
                        .errorCode(response.getStatus())
                        .errorMessage(Strings.nullToEmpty(responseStr))
                        .build();
            }
        }
        return result;
    }

    private String generateJwtToken(WaveBLRegistrationFormRequestDto payload) {
        Map<String, Object> jwtHeader = new HashMap<>();
        jwtHeader.put("alg", "RS512");
        jwtHeader.put("typ", "JWT");
        String json = JsonSupport.toJsonString(payload);
        log.debug("JSON: {}", json);

        try {
            RSAPrivateKey rsaPrivateKey = rsa.getPrivateKeyFromString(serviceDefinition.getClientSecret());
            JWTCreator.Builder jwtBuilder = JWT.create();
            String jwtToken = jwtBuilder
                    .withHeader(jwtHeader)
                    .withPayload(JsonSupport.fromJson(json, HashMap.class))
                    .sign(Algorithm.RSA512(rsaPrivateKey));
            log.debug("JWT Token : {}", jwtToken);
            return jwtToken;
        } catch (Exception e) {
            throw new RuntimeException("Error when generate token", e);
        }
    }

}
