package com.inttra.mercury.utils.sso;

import lombok.extern.slf4j.Slf4j;

import java.net.MalformedURLException;
import java.net.URL;

import static com.inttra.mercury.sso.saml.services.common.Constants.HTTP;
import static com.inttra.mercury.sso.saml.services.common.Constants.HTTPS;

@Slf4j
public class SSOHelper {

    public static String getHost(String hostUrl) {
        try {
            URL url = new URL(hostUrl);
            return url.getHost();
        } catch (MalformedURLException e) {

            // Prep manually
            hostUrl = hostUrl.replace(HTTP, "").replace(HTTPS, "");
            return hostUrl.contains("/") ? hostUrl.split("/")[0] : hostUrl;
        }catch (Exception ex) {
            log.error("Invalid host url: " + hostUrl, ex);
            return null;
        }
    }
}
