package com.inttra.mercury.registration.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanyAccessPassword {
    private String password;
    private String dbPassword;
}
