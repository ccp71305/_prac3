package com.inttra.atlantida.network.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CachingConfigs {
    private CachingConfig containerTypeConfig;
    private CachingConfig countryConfig;
    private CachingConfig geographyConfig;
    private CachingConfig networkParticipantByCompanyIdConfig;
    private CachingConfig networkParticipantByScacConfig;
}
