package com.inttra.mercury.cfast.dashboards.carrier.resource;

import org.glassfish.jersey.test.DeploymentContext;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.glassfish.jersey.test.spi.TestContainer;

import java.net.ServerSocket;
import java.net.URI;
import java.net.URISyntaxException;

public class SocketUtils {

    public static int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * To run grizzly container on free port.
     */
    public static GrizzlyWebTestContainerFactory createTestContainerFactory() {
        return new GrizzlyWebTestContainerFactory() {
            @Override
            public TestContainer create(URI baseUri, DeploymentContext context) {
                try {
                    baseUri = new URI(baseUri.getScheme(), baseUri.getUserInfo(), baseUri.getHost(), findFreePort(),
                            baseUri.getPath(), baseUri.getQuery(), baseUri.getFragment());
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
                return super.create(baseUri, context);
            }
        };
    }
}