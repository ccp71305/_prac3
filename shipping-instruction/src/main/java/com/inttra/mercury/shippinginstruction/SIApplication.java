package com.inttra.mercury.shippinginstruction;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.shippinginstruction.config.SIApplicationConfig;
import com.inttra.mercury.shippinginstruction.config.SIApplicationInjector;
import com.inttra.mercury.shippinginstruction.resources.SIResource;
import com.inttra.mercury.util.CollectionSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SIApplication {

    private static final Logger logger = LoggerFactory.getLogger(SIApplication.class);

    public static InttraServer<SIApplicationConfig> newServer() {
        return InttraServer.<SIApplicationConfig>builder()
                .configurationClass(SIApplicationConfig.class)
                .moduleGenerator(SIApplicationInjector::generator)
                .resources(CollectionSupport.list(
                        SIResource.class)) // Jersey Resources
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting shipping-instruction Application...");
        InttraServer<SIApplicationConfig> server = newServer();
        server.run(args);
    }
}
