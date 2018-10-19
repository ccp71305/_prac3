package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.Set;

/**
 *
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
public class Client extends InttraPrincipal {

    @JsonProperty("client_name")
    private String clientName;

    @JsonProperty("client_id")
    private String clientId;

    @JsonProperty(value = "client_secret", access = JsonProperty.Access.WRITE_ONLY)
    private String clientSecret;

    @JsonProperty("client_type")
    private String clientType;

    @JsonProperty("token_expiry_type")
    private String tokenExpiryType;

    @JsonProperty("token_ttl")
    private int tokenTtl;

    @JsonProperty("networkParticipantId")
    private Integer networkParticipantId;

    @JsonProperty("companyId")
    private Integer companyId;

    @JsonProperty("emailAddress")
    private String emailAddress;

    @JsonProperty("CORSDomain")
    private String CORSDomain;

    @JsonProperty("redirectUrl")
    private String redirectUrl;

    private String status;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;

    private Set<String> entitlements;

    private Set<String> roles;

    public Client() {
    }

    public Client(String clientName, String clientId, String clientSecret, String clientType, String tokenExpiryType,
                  int tokenTtl, Integer networkParticipantId, Integer companyId, String emailAddress, String status,
                  String CORSDomain, String redirectUrl,
                  String createdBy, Date createdDateUtc, String lastModifiedBy, Date lastModifiedByDateUtc,
                  Set<String> entitlements, Set<String> roles) {
        this.clientName = clientName;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.clientType = clientType;
        this.tokenExpiryType = tokenExpiryType;
        this.tokenTtl = tokenTtl;
        this.networkParticipantId = networkParticipantId;
        this.companyId = companyId;
        this.emailAddress = emailAddress;
        this.status = status;
        this.CORSDomain = CORSDomain;
        this.redirectUrl = redirectUrl;
        this.createdBy = createdBy;
        this.createdDateUtc = createdDateUtc;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedByDateUtc = lastModifiedByDateUtc;
        this.entitlements = entitlements;
        this.roles = roles;
    }

    @Override
    @JsonIgnore
    public String getName() {
        return this.clientName;
    }
}
