package com.inttra.mercury.sso.common.services;

import com.google.inject.Inject;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.oauth.services.common.OAuthSessionService;
import com.inttra.mercury.sso.saml.services.common.SamlSessionService;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.WebApplicationException;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;


import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class SSOService {
    private UrlMappingService urlMappingService;
    private SamlSessionService samlSessionService;
    private EnvironmentConfig environmentConfig;
    private OAuthSessionService oAuthSessionService;
    private OAuthMetadataService oAuthMetadataService;
    private MetadataService samlMetadataService;

    private static final String LOGIN_URL_FORMAT = "%s?redirect_url=%s";

    @Inject
    public SSOService(SamlSessionService samlSessionService,
                      UrlMappingService urlMappingService,
                      OAuthSessionService oAuthSessionService,
                      OAuthMetadataService oAuthMetadataService,
                      MetadataService samlMetadataService,
                      @NonNull EnvironmentConfig environmentConfig) {
        this.samlSessionService = samlSessionService;
        this.urlMappingService = urlMappingService;
        this.environmentConfig = environmentConfig;
        this.oAuthSessionService = oAuthSessionService;
        this.oAuthMetadataService = oAuthMetadataService;
        this.samlMetadataService = samlMetadataService;
    }

    public String getMappedUrl(String urlParamsBase64Encoded) {
        return urlMappingService.getMappedUrl(urlParamsBase64Encoded);
    }

    public void getUserSession(HttpServletResponse response,
                               String refererHostBas64Encoded,
                               String destinationParamBase64Encoded){
        try {
            log.info("SSOService: getUserSession refererHostBas64Encoded {} destinationParamBase64Encoded {}",refererHostBas64Encoded,destinationParamBase64Encoded);
            String refererDecoded = new String(Base64.getDecoder().decode(refererHostBas64Encoded));
            String mappedUrl = urlMappingService.getMappedUrl(destinationParamBase64Encoded);
            String mappedUrlBase64Encoded = Base64.getEncoder().encodeToString(mappedUrl.getBytes(StandardCharsets.UTF_8));
            log.info("Mapped URL for refererDecoded {} is {} - After encoding {}",refererDecoded,mappedUrl, mappedUrlBase64Encoded);
            // encode mappedUrl
            if(samlSessionService.isSamlHost(refererDecoded)) {
                log.info("SAML Host, hence redirecting to SSO flow: " + refererDecoded);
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

    public List<String> getAuthProviderNames() {
        List<String> providerList = new ArrayList<>();
        providerList.addAll(samlMetadataService.fetchAllExternalIDPProviderNames());
        providerList.addAll(oAuthMetadataService.fetchAllAuthenticationProviderNames());
        return providerList.stream().distinct().collect(Collectors.toList());
    }
}
