package com.inttra.atlantida.network.cache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CachingConfig {
    private int cacheMaxSize;
    private int invalidationTimeInSeconds;
}
