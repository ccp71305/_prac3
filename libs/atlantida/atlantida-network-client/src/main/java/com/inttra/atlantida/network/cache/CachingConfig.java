package com.inttra.atlantida.network.cache;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CachingConfig {
    private String name;
    private int cacheMaxSize;
    private int invalidationTimeInSeconds;
}
