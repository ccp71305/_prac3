package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.services.cloudformation.AmazonCloudFormation;
import com.amazonaws.services.cloudformation.AmazonCloudFormationClientBuilder;
import com.amazonaws.services.cloudformation.model.AmazonCloudFormationException;
import com.amazonaws.services.cloudformation.model.CreateStackRequest;
import com.amazonaws.services.cloudformation.model.CreateStackResult;
import com.amazonaws.services.cloudformation.model.DescribeStacksRequest;
import com.amazonaws.services.cloudformation.model.Parameter;
import com.amazonaws.services.cloudformation.model.UpdateStackRequest;
import com.amazonaws.services.cloudformation.model.UpdateStackResult;
import com.amazonaws.util.IOUtils;
import com.amazonaws.waiters.Waiter;
import com.amazonaws.waiters.WaiterParameters;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class CloudFormationCommand extends ConfiguredCommand<SIApplicationConfig> {
    private final AmazonCloudFormation cloudFormationClient;
    public CloudFormationCommand() {
        super("create-cloudformation", "Create or Update CloudFormation For SI DDB to S3 persistence");
        cloudFormationClient = AmazonCloudFormationClientBuilder.standard().build();
    }

    @Override
    public void run(Bootstrap<SIApplicationConfig> bootstrap,
                    Namespace namespace,
                    SIApplicationConfig applicationConfig) throws InterruptedException {
        CloudFormationConfig cloudFormationConfig = applicationConfig.getCloudFormationConfig();

        String template = getResource(cloudFormationConfig.getTemplateFileResource());
        Collection<Parameter> requestParameters = buildParameters(cloudFormationConfig.getParameters());
        log.debug("Parameters :{}", requestParameters);
        String stackName = cloudFormationConfig.getStackName();

        Waiter<DescribeStacksRequest> waiter;
        if (stackExists(stackName)) {
            updateStack(stackName, template, requestParameters);
            waiter = cloudFormationClient.waiters().stackUpdateComplete();
        } else {
            createStack(stackName, template, requestParameters);
            waiter = cloudFormationClient.waiters().stackCreateComplete();
        }

        waitForCompletion(stackName, waiter);
    }

    private boolean stackExists(String stackName) {
        DescribeStacksRequest describe = new DescribeStacksRequest();
        describe.setStackName(stackName);
        //If stack does not exist, an exception will be thrown
        try {
            cloudFormationClient.describeStacks(describe).getStacks();
        } catch (AmazonCloudFormationException e) {
            return false;
        }
        return true;
    }

    private String getResource(String resourceName) {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (inputStream == null) {
                throw new FileNotFoundException(String.format("Resource file %s was not found", resourceName));
            }
            return IOUtils.toString(inputStream);
        } catch (IOException e) {
            throw new IllegalArgumentException(String.format("Error loading resource file %s", resourceName), e);
        }
    }

    private Collection<Parameter> buildParameters(Map<String, String> parameters) {
        return (parameters == null)
                ? null
                : parameters
                .entrySet()
                .stream()
                .map(entry -> {
                    Parameter parameter = new Parameter();
                    parameter.setParameterKey(entry.getKey());
                    parameter.setParameterValue(entry.getValue());
                    return parameter;
                })
                .collect(Collectors.toList());
    }

    private void createStack(String stackName, String template, Collection<Parameter> parameters) {
        CreateStackRequest createRequest = new CreateStackRequest();
        createRequest.setStackName(stackName);
        createRequest.setParameters(parameters);
        createRequest.setTemplateBody(template);
        CreateStackResult result = cloudFormationClient.createStack(createRequest);
        log.info("Created stack {} with ID {}", stackName, result.getStackId());
    }

    private void updateStack(String stackName, String template, Collection<Parameter> parameters) {
        UpdateStackRequest updateRequest = new UpdateStackRequest();
        updateRequest.setStackName(stackName);
        updateRequest.setParameters(parameters);
        updateRequest.setTemplateBody(template);
        UpdateStackResult result = cloudFormationClient.updateStack(updateRequest);
        log.info("Updated stack {} with ID {}", stackName, result.getStackId());
    }

    private void waitForCompletion(String stackName, Waiter<DescribeStacksRequest> waiter) {
        log.info("Waiting for completion...");
        DescribeStacksRequest describe = new DescribeStacksRequest();
        describe.setStackName(stackName);
        waiter.run(new WaiterParameters<>(describe));
        log.info("Successfully completed!");
    }

}
