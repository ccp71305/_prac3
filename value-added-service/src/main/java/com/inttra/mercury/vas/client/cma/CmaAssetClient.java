package com.inttra.mercury.vas.client.cma;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.client.utils.URIUtils;
import org.apache.http.client.utils.URLEncodedUtils;
import org.eclipse.jetty.util.URIUtil;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class CmaAssetClient {
    private static final String SERVICE_KEY_NAME = "cmaAsset";
    private final ExternalValueAddedServiceDefinition serviceDefinition;

    @Inject
    public CmaAssetClient(@Named(SERVICE_KEY_NAME) ExternalValueAddedServiceDefinition serviceDefinition) {
        this.serviceDefinition = serviceDefinition;
    }

    private String encode(String value) {
        try {
            return (value == null)
                ? null
                : URLEncoder.encode(value, StandardCharsets.UTF_8.toString()).replaceAll("\\+", "%20");
        } catch (UnsupportedEncodingException e) {
            log.warn("URL encoding error for value {} - {}", value, e.getMessage());
            return value;
        }
    }

    public String transformToUrl(String locale, String asset) {
        if (Strings.isNullOrEmpty(asset)) {
            return null;
        }
        if (Strings.isNullOrEmpty(locale)) {
            log.warn("Locale cannot be null, defaulting to English");
            locale = Locale.en_US.name();
        }
        return SharedUtil.joinWithSlash(
                SharedUtil.joinWithSlash(serviceDefinition.getUri(), locale),
                encode(asset));
    }

}
