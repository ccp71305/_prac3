package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.auth.config.ServiceCache;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Set;

import static com.inttra.mercury.auth.config.LocalCacheModule.REFERRER_HOSTS_CACHE;

@Slf4j
public class HostEvaluationService {

    private static final String REFERRER_HOST_CACHE_KEY = "REFERRER_HOST_KEY";
    private static final String HTTP = "http://";
    private static final String HTTPS = "https://";
    private static final String REGEX_FORMAT1 = "^(.*)(\\.){1}%s$";
    private static final String REGEX_FORMAT2 = "^%s$";

    private ServiceCache<String, Set<String>> referrerHostCache;

    @Inject
    public HostEvaluationService(@Named(REFERRER_HOSTS_CACHE) ServiceCache<String, Set<String>> referrerHostCache) {
        this.referrerHostCache = referrerHostCache;
    }

    public boolean isSAMLHost(String hostname) {
        Set<String>  referrerHostSet = referrerHostCache.getValue(REFERRER_HOST_CACHE_KEY).get();
        String prepdHost = prepHost(hostname.toLowerCase());
        return referrerHostSet.stream().anyMatch(storedHost -> prepdHost.matches(prepStoredHost(storedHost, REGEX_FORMAT1)) || prepdHost.matches(prepStoredHost(storedHost, REGEX_FORMAT2)));
    }

    private String prepHost(String hostUrl) {
        try {
            URL url = new URL(hostUrl);
            return url.getHost();
        } catch (MalformedURLException e) {

            // Prep manually
            hostUrl = hostUrl.replace(HTTP, "").replace(HTTPS, "");
            return hostUrl.contains("/") ? hostUrl.split("/")[0] : hostUrl;
        }
    }

    private String prepStoredHost(String storedHost, String regex) {
        String tempStr = new String(storedHost.getBytes());
        tempStr = tempStr.replace(".", "\\.");
        tempStr = String.format(regex, tempStr);
        return tempStr;
    }
}
