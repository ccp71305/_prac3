package com.inttra.mercury.sso.saml.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.utils.sso.SSOHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Set;

import static com.inttra.mercury.sso.saml.services.common.Constants.REGEX_SUB_DOMAIN_HOST_FORMAT;
import static com.inttra.mercury.sso.saml.services.common.Constants.REGEX_DOMAIN_HOST_FORMAT;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class EntityReferrer {

    @NotNull
    private String entityId;

    private Set<String> referrerHosts;

    @JsonIgnore
    public boolean hostMatched(String requestHost) {
        String prepdHost = SSOHelper.getHost(requestHost.toLowerCase());
        if(referrerHosts != null && !referrerHosts.isEmpty()) {
            return referrerHosts.stream().anyMatch(storedHost -> prepdHost.matches(prepStoredHost(storedHost, REGEX_SUB_DOMAIN_HOST_FORMAT))
                                                              || prepdHost.matches(prepStoredHost(storedHost, REGEX_DOMAIN_HOST_FORMAT)));
        }
        return false;
    }

    @JsonIgnore
    private String prepStoredHost(String storedHost, String regex) {
        String tempStr = new String(storedHost.getBytes());
        tempStr = tempStr.replace(".", "\\.");
        tempStr = String.format(regex, tempStr);
        return tempStr;
    }
}
