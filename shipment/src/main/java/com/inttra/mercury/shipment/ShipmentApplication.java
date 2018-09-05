package com.inttra.mercury.shipment;

import com.google.common.collect.Lists;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.shipment.command.DynamoShipmentTableCommand;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import com.inttra.mercury.shipment.controller.RequestExceptionMapper;
import com.inttra.mercury.shipment.controller.SecurityExceptionMapper;
import com.inttra.mercury.shipment.controller.ServiceExceptionMapper;
import com.inttra.mercury.shipment.controller.ShipmentWebApplicationExceptionMapper;
import com.inttra.mercury.shipment.controller.UnrecognizedPropertyExceptionMapper;
import com.inttra.mercury.shipment.resource.BookingDataResource;
import com.inttra.mercury.shipment.resource.ShipmentResource;
import com.inttra.mercury.shipment.resource.ShippingInstructionResource;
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
        resourceList.add(ShipmentResource.class);
        resourceList.add(ShippingInstructionResource.class);
        resourceList.add(BookingDataResource.class);

        List<ExceptionMapper> exceptionMappers = Lists.newArrayList(
                new RequestExceptionMapper(),
                new ServiceExceptionMapper(),
                new SecurityExceptionMapper(),
                new UnrecognizedPropertyExceptionMapper(),
                new ShipmentWebApplicationExceptionMapper());

        InttraServer<ShipmentConfig> server = InttraServer.<ShipmentConfig>builder()
                .configurationClass(ShipmentConfig.class)
                .resources(resourceList)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .command(new DynamoShipmentTableCommand())
                .exceptionMappers(exceptionMappers)
                .build();

        server.run(args);
    }
}
