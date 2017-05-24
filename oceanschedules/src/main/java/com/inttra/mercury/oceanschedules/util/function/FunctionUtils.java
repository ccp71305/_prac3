package com.inttra.mercury.oceanschedules.util.function;

import java.util.Map;
import java.util.function.BiPredicate;


/**
 * contains helper utility functions used throughout this application
 *
 */
public class FunctionUtils {

    private static final BiPredicate<Map, String> mapContainsKey = (map, key) -> null != map && null != map.get(key);
    
    public static boolean mapContainsKey(Map map, String key) {
        return mapContainsKey.test(map, key);
    }
}
