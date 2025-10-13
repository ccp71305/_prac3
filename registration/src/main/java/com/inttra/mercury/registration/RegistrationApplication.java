package com.inttra.mercury.registration;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.registration.common.CloudSdkEmailSenderModule;
import com.inttra.mercury.registration.common.ApplicationModule;
import com.inttra.mercury.registration.common.CloudSdkDynamoModule;
import com.inttra.mercury.registration.common.ServiceDefinitionModule;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.dynamodb.DynamoDBCommand;
import com.inttra.mercury.registration.resources.RegistrationResource;

import java.util.List;

/**
 * Represents a DropWizard web service that operates on Registration resources using cloud-sdk.
 */
public class RegistrationApplication {
    
    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        
        List<Class<?>> resourceList = List.of(RegistrationResource.class);
        InttraServer<RegistrationConfig> server = InttraServer.<RegistrationConfig>builder()
            .configurationClass(RegistrationConfig.class)
            .command(new DynamoDBCommand())
            .resources(resourceList)
            .moduleGenerator(CloudSdkDynamoModule::new)
            .moduleGenerator((c, e) -> new ServiceDefinitionModule(c))
            .moduleGenerator(ApplicationModule::new)
            .moduleGenerator(CloudSdkEmailSenderModule::new)
            .build();
        server.run(args);
    }
}