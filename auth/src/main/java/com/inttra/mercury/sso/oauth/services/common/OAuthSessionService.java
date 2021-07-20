package com.inttra.mercury.sso.oauth.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.sso.oauth.services.HostEvaluationService;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyService;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;

@Slf4j
public class OAuthSessionService {

    private HostEvaluationService hostEvaluationService;
    private RelyingPartyService relyingPartyService;

    @Inject
    public OAuthSessionService(HostEvaluationService hostEvaluationService, RelyingPartyService relyingPartyService) {
        this.hostEvaluationService = hostEvaluationService;
        this.relyingPartyService = relyingPartyService;
    }

    public boolean isOAuthHost(String url) {
        return hostEvaluationService.isOAuthHost(url);
    }

    public void getUserSession(HttpServletResponse response,
                               String refererUrlBase64Encoded,
                               String destinationUrlBase64Encoded) {
        relyingPartyService.sendAuthorizationRequest(response, refererUrlBase64Encoded, destinationUrlBase64Encoded);
    }
}
