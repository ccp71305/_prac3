package com.inttra.mercury.booking.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Configuration for booking email settings.
 * Replaces the legacy {@code EmailSenderConfig} from the old email-sender library (AWS SDK 1.x).
 * <p>
 * YAML structure (under {@code emailSenderConfig}):
 * <pre>
 * emailSenderConfig:
 *   sourceEmail: no-reply@booking-alpha.inttra.com
 *   internalEmails:
 *     - appianway@inttra.com
 * </pre>
 *
 * @since 1.0
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingEmailConfig {

    @NotNull
    @JsonProperty("sourceEmail")
    private String sourceEmail;

    @JsonProperty("internalEmails")
    private List<String> internalEmails;
}
