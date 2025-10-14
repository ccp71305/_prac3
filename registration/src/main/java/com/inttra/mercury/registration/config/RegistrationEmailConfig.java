package com.inttra.mercury.registration.config;

import lombok.Data;
import java.util.List;

@Data
public class RegistrationEmailConfig {
    private String sourceEmail;
    private List<String> internalEmails;
    
   
}

