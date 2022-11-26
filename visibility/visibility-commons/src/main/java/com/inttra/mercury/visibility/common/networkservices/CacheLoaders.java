package com.inttra.mercury.visibility.common.networkservices;

import com.google.common.cache.CacheLoader;

import java.util.Map;

public interface CacheLoaders{
    public Map<String, CacheLoader<?,?>> getCacheLoaders();
}
