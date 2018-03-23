package com.inttra.mercury.shipment;

import com.google.common.collect.Lists;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import com.inttra.mercury.shipment.controller.RequestExceptionMapper;
import com.inttra.mercury.shipment.controller.SecurityExceptionMapper;
import com.inttra.mercury.shipment.controller.ServiceExceptionMapper;
import com.inttra.mercury.shipment.controller.UnrecognizedPropertyExceptionMapper;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.ext.ExceptionMapper;

/**
 * Main class for the Shipment application
 */
public class ShipmentApplication {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();

        List<ExceptionMapper> exceptionMappers = Lists.newArrayList(
                new RequestExceptionMapper(),
                new ServiceExceptionMapper(),
                new SecurityExceptionMapper(),
                new UnrecognizedPropertyExceptionMapper());

        InttraServer<ShipmentConfig> server = InttraServer.<ShipmentConfig>builder()
                .configurationClass(ShipmentConfig.class)
                .resources(resourceList)
                .exceptionMappers(exceptionMappers)
                .build();

        server.run(args);
    }
}
