package com.inttra.mercury.webbl.config;

import lombok.Data;

import java.util.List;

/**
 * Configuration for SES email sending.
 * Replaces the legacy com.inttra.mercury.email.module.EmailSenderConfig from the email-sender library.
 * Mapped from the {@code emailSenderConfig} section in config.yaml.
 */
@Data
public class EmailSenderConfig {

    private String sourceEmail;
    private List<String> internalEmails;
}
