package com.inttra.mercury.auth.config;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * Configuration entry for externally managed menu links.
 * <p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalMenuLinkConfig {

    /** Logical service name used by menu rendering (for example: blume). */
    @NonNull
    @NotEmpty
    private String serviceName;

    /** External URL rendered for the configured service name. */
    @NonNull
    @NotEmpty
    private String serviceUrl;
}
