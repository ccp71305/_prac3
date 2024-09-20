package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class SamlSessionService {
    private HostEvaluationService hostEvaluationService;
    private SpService spService;

    @Inject
    public SamlSessionService(HostEvaluationService hostEvaluationService, SpService spService) {
        this.hostEvaluationService = hostEvaluationService;
        this.spService = spService;
    }

    public boolean isSamlHost(String host) {
        return hostEvaluationService.isSAMLHost(host);
    }

    public void getUserSession(HttpServletResponse response,
                               String refererUrlBase64Encoded,
                               String destinationUrlBase64Encoded) throws Exception {
        spService.sendAuthNRequest(response, refererUrlBase64Encoded, destinationUrlBase64Encoded);
    }
}
