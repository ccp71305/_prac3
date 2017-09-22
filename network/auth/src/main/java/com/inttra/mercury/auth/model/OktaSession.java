package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public final class OktaSession {
    private final String id;
    private final String login;
    private final String userId;
    public final String expiresAt;
    public final String status;
    public final String sessionToken;
    public final _embedded _embedded;

    @JsonCreator
    public OktaSession(@JsonProperty("id") String id, @JsonProperty("login") String login, @JsonProperty("userId") String userId,
          @JsonProperty("expiresAt") String expiresAt, @JsonProperty("status") String status,
          @JsonProperty("sessionToken") String sessionToken, @JsonProperty("_embedded") _embedded _embedded){
        this.id = id;
        this.login = login;
        this.userId = userId;
        this.expiresAt = expiresAt;
        this.status = status;
        this.sessionToken = sessionToken;
        this._embedded = _embedded;
    }

    @Data
    public static final class _embedded {
        public final User user;

        @JsonCreator
        public _embedded(@JsonProperty("user") User user){
            this.user = user;
        }

        @Data
        public static final class User {
            public final String id;
            public final String passwordChanged;
            public final Profile profile;

            @JsonCreator
            public User(@JsonProperty("id") String id, @JsonProperty("passwordChanged") String passwordChanged, @JsonProperty("profile") Profile profile){
                this.id = id;
                this.passwordChanged = passwordChanged;
                this.profile = profile;
            }

            @Data
            public static final class Profile {
                public final String login;
                public final String firstName;
                public final String lastName;
                public final String locale;
                public final String timeZone;

                @JsonCreator
                public Profile(@JsonProperty("login") String login, @JsonProperty("firstName") String firstName, @JsonProperty("lastName") String lastName, @JsonProperty("locale") String locale, @JsonProperty("timeZone") String timeZone){
                    this.login = login;
                    this.firstName = firstName;
                    this.lastName = lastName;
                    this.locale = locale;
                    this.timeZone = timeZone;
                }
            }
        }
    }
}
