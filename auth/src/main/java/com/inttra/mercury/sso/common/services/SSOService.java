package com.inttra.mercury.sso.common.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.sso.oauth.services.common.OAuthSessionService;
import com.inttra.mercury.sso.saml.services.common.SamlSessionService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.WebApplicationException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
public class SSOService {
    private UrlMappingService urlMappingService;
    private SamlSessionService samlSessionService;
    private EnvironmentConfig environmentConfig;
    private OAuthSessionService oAuthSessionService;

    private static final String LOGIN_URL_FORMAT = "%s?redirect_url=%s";

    @Inject
    public SSOService(SamlSessionService samlSessionService,
                      UrlMappingService urlMappingService,
                      OAuthSessionService oAuthSessionService,
                      @NonNull EnvironmentConfig environmentConfig) {
        this.samlSessionService = samlSessionService;
        this.urlMappingService = urlMappingService;
        this.environmentConfig = environmentConfig;
        this.oAuthSessionService = oAuthSessionService;
    }

    public String getMappedUrl(String urlParamsBase64Encoded) {
        return urlMappingService.getMappedUrl(urlParamsBase64Encoded);
    }

    public void getUserSession(HttpServletResponse response,
                               String refererHostBas64Encoded,
                               String destinationParamBase64Encoded){
        try {
            String refererDecoded = new String(Base64.getDecoder().decode(refererHostBas64Encoded));
            String mappedUrl = urlMappingService.getMappedUrl(destinationParamBase64Encoded);
            String mappedUrlBase64Encoded = Base64.getUrlEncoder().encodeToString(mappedUrl.getBytes(StandardCharsets.UTF_8));
            // encode mappedUrl
            if(samlSessionService.isSamlHost(refererDecoded)) {
                log.debug("SAML Host, hence redirecting to SSO flow: " + refererDecoded);
                samlSessionService.getUserSession(response, refererHostBas64Encoded, mappedUrlBase64Encoded);
            } else if(oAuthSessionService.isOAuthHost(refererDecoded)) {
                log.debug("OAuth Host, hence redirecting to SSO flow: " + refererDecoded);
                oAuthSessionService.getUserSession(response, refererHostBas64Encoded, mappedUrlBase64Encoded);
            } else {
                log.debug("Non SSO Referer host, hence redirecting to INTTRA login");
                String loginUrl = String.format(LOGIN_URL_FORMAT, environmentConfig.getLoginPortalUrl(), mappedUrlBase64Encoded);
                response.sendRedirect(loginUrl);
            }
        } catch (Exception ex) {
            log.error("Error while getting user session. ", ex );
            throw new WebApplicationException(ex);
        }
    }
}
