package com.inttra.mercury.externalservice.module;

import jakarta.xml.ws.BindingProvider;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SoapClientFactory {

  public static <T> T configureTimeouts(T port, int connectTimeout, int requestTimeout) {
    try {
      BindingProvider bindingProvider = (BindingProvider) port;
      Map<String, Object> context = bindingProvider.getRequestContext();

      context.put("javax.xml.ws.client.connectionTimeout", connectTimeout);
      context.put("javax.xml.ws.client.receiveTimeout", requestTimeout);
    } catch (Exception ex) {
      log.error("Error configuring timeouts for SOAP client: {}", ex.getMessage(), ex);
    }

    return port;
  }
}
