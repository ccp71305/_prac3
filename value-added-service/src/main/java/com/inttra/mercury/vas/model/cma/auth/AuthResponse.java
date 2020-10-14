package com.inttra.mercury.vas.model.cma.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String access_token;
    private String token_type;
    private Integer expires_in;
    private LocalDateTime expireTimestamp;
}
