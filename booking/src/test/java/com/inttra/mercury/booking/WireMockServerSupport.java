package com.inttra.mercury.booking;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@NoArgsConstructor
public class WireMockServerSupport {

    private static final Logger logger = LoggerFactory.getLogger(WireMockServerSupport.class);

    private WireMockServer wireMockServer;

    @Getter
    private int httpPort;


    public void start() {
        wireMockServer = new WireMockServer(wireMockConfig().dynamicPort().dynamicHttpsPort());
        wireMockServer.start();
        httpPort = wireMockServer.port();
        WireMock.configureFor("localhost", wireMockServer.port());
    }

    public  void stop() {
        if(wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    public void resetStubs() {
        if(wireMockServer != null) {
            wireMockServer.resetAll();
        }
    }
}
