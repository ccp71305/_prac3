package com.inttra.mercury.registration;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.registration.common.ApplicationModule;
import com.inttra.mercury.registration.common.ServiceDefinitionModule;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.dynamodb.DynamoDBCommand;
import com.inttra.mercury.registration.resources.RegistrationResource;

import java.util.Arrays;
import java.util.List;

/**
 * Represents a DropWizard web service that operates on
 * {@link Registration} resources.
 */
public class RegistrationApplication {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = Arrays.asList(RegistrationResource.class);
        InttraServer<RegistrationConfig> server = InttraServer.<RegistrationConfig>builder()
                .configurationClass(RegistrationConfig.class)
                .command(new DynamoDBCommand())
                .resources(resourceList)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new ServiceDefinitionModule(c))
                .moduleGenerator((c, e) -> new ApplicationModule(c, e))
                .moduleGenerator((c, e) -> new EmailSenderModule(c.getEmailSenderConfig(), e))
                .build();
        server.run(args);
    }
}
