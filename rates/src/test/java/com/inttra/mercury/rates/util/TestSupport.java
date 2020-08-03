package com.inttra.mercury.rates.util;

import com.inttra.mercury.util.JsonSupport;

import java.io.IOException;
import java.io.InputStream;

public class TestSupport {
  
  public static final <E> E getJsonResource(String resource, Class<E> clazz) {
    try {
      return JsonSupport.OBJECT_MAPPER.readValue(getResource(resource), clazz);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
  
  public static final InputStream getResource(String resource) {
    return TestSupport.class.getClassLoader().getResourceAsStream(resource);
  }
}
