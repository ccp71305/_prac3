package com.inttra.mercury.providers.ebl.wavebl.registration.client;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.ResponseProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.security.interfaces.RSAPrivateKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_SERVER_ERROR_CODE;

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

    public Optional<WaveBLResponse> registerWaveBlBusinessUnit(WaveBLRegistrationFormRequestDto payload) {
        Invocation.Builder request = jerseyClient.target(waveBlRegistrationUrl)
                .register(MultiPartFeature.class)
                .request(MediaType.APPLICATION_JSON_TYPE);

        FormDataMultiPart formDataMultiPart = new FormDataMultiPart().field("JWT", generateJwtToken(payload));
        Entity postEntity = Entity.entity(formDataMultiPart, formDataMultiPart.getMediaType());
        Response clientResponse = null;
        try {
            clientResponse = request.post(postEntity);
            return buildWaveBLResponse(clientResponse);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            if(e instanceof ResponseProcessingException) {
                return buildWaveBLResponse(((ResponseProcessingException)e).getResponse());
            }
            else if(e instanceof ProcessingException) {
                return Optional.ofNullable(WaveBLResponse.builder()
                        .errorCode(WAVE_BL_SERVER_ERROR_CODE)
                        .build());
            }
        }
        return Optional.empty();
    }

    private Optional<WaveBLResponse> buildWaveBLResponse(Response response) {
        WaveBLResponse result = null;
        if (response != null && response.getEntity() != null) {
            String responseStr = null;
            try {
                responseStr = response.readEntity(String.class);
                result = JsonSupport.fromJson(responseStr, WaveBLResponse.class);
            } catch (Exception ee) {
                log.error("Could not read response.getEntity() as an InputStream: {}", Strings.nullToEmpty(responseStr));
                result = WaveBLResponse.builder()
                        .errorCode(response.getStatus())
                        .errorMessage(Strings.nullToEmpty(responseStr))
                        .build();
            }
        }
        return Optional.ofNullable(result);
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
