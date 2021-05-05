package com.inttra.mercury.utils.sso;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import java.net.MalformedURLException;
import java.net.URL;

import static com.inttra.mercury.sso.saml.services.common.Constants.HOST_WWW;
import static com.inttra.mercury.sso.saml.services.common.Constants.HTTP;
import static com.inttra.mercury.sso.saml.services.common.Constants.HTTPS;

@Slf4j
public class SSOHelper {

    public static String getHost(String hostUrl) {
        String host = null;
        if(!Strings.isNullOrEmpty(hostUrl)) {
            hostUrl = hostUrl.toLowerCase();
            try {
                URL url = new URL(hostUrl);
                host = url.getHost();
            } catch (MalformedURLException e) {

                // Prep manually
                hostUrl = hostUrl.replace(HTTP, "")
                        .replace(HTTPS, "")
                        .replace(HOST_WWW, "");
                host = hostUrl.contains("/") ? hostUrl.split("/")[0] : hostUrl;
            }catch (Exception ex) {
                log.error("Invalid host url: " + hostUrl, ex);
            }
        }
        return Strings.nullToEmpty(host);
    }
}
