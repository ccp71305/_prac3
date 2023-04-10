package com.inttra.mercury.bl;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.bl.config.EblProviderDocumentConfig;
import com.inttra.mercury.bl.resources.EblProviderDocumentResource;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;

import java.util.ArrayList;
import java.util.List;

public class BillOfLadingApplication {

    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(EblProviderDocumentResource.class);

//        List<ExceptionMapper> exceptionMappers = Lists.newArrayList(
//                new RequestExceptionMapper(),
//                new ServiceExceptionMapper(),
//                new SecurityExceptionMapper(),
//                new UnrecognizedPropertyExceptionMapper(),
//                new ShipmentWebApplicationExceptionMapper());

        InttraServer<EblProviderDocumentConfig> server = InttraServer.<EblProviderDocumentConfig>builder()
                .configurationClass(EblProviderDocumentConfig.class)
                .resources(resourceList)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
//                .command(new DynamoShipmentTableCommand())
//                .exceptionMappers(exceptionMappers)
                .build();

        server.run(args);
    }
}
