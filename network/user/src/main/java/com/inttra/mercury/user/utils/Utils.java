package com.inttra.mercury.user.utils;

import com.inttra.mercury.util.JsonSupport;

public class Utils {

    public static <T> T clone(Object obj, Class<T> clazz) {
        return JsonSupport.fromJson(JsonSupport.toJson(obj), clazz);
    }
}
