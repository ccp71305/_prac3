package com.inttra.mercury.sso.oauth.services.misc;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.ClientAuthenticationMethodType;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.util.ResourceHelper;
import net.minidev.json.JSONObject;

public class Utils {

    public static OAuthMetadata getTestOAuthMetadata(InttraPrincipal inttraPrincipal) throws Exception {
        String testProviderMetadataJson = ResourceHelper.getResourceAsString("sso/oauth/metadata/provider/metadata_google.json");
        JSONObject metadata = OAuthUtils.getJsonParser().parse(testProviderMetadataJson, JSONObject.class);
        OAuthClientInfo clientInfo = OAuthClientInfo.builder()
                .clientId("testClientId")
                .clientSecret("testClientPassword")
                .redirectUri("https://api-alpha.inttra.com/auth/oauth2")
                .idTokenSigningAlgorithmSupported("RS256")
                .authenticationMethodType(ClientAuthenticationMethodType.SECRET_BASIC)
                .scope("openid")
                .userIdentifierKeyName("sub")
                .build();
        return OAuthMetadata.builder()
                .id(OAuthUtils.parseOIDCProviderMetadata(metadata).getIssuer().getValue())
                .authenticationProviderName("GOOGLE")
                .metadataType(OAuthMetadataType.PROVIDER)
                .activeFlag(true)
                .audit(new Audit(inttraPrincipal))
                .oidcMetadata(metadata)
                .isDynamic(false)
                .clientInfo(clientInfo)
                .build();
    }
}
