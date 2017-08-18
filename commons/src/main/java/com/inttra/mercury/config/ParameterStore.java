package com.inttra.mercury.config;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * SSM - Simple System Manager, allows to keep encrypted sensitive data in Parameter Store (ec2 -> Parameter Store)
 * For retrieving sensitive data AWS role should have an access to IAM -> Encrypted Key.
 *
 * Object fetches parameters by name and keeps in name to value map.
 */
public class ParameterStore {
    private final AWSSimpleSystemsManagement ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();
    private final Map<String, String> parametersMap;

    public ParameterStore(String... parameterNames) {
        parametersMap = getParameters(parameterNames);
    }

    public String getValue(String parameterName) {
        return parametersMap.get(parameterName);
    }

    private Map<String, String> getParameters(String... paramKeys) {
        GetParametersRequest parametersRequest = new GetParametersRequest()
                .withNames(paramKeys)
                .withWithDecryption(true);
        GetParametersResult parametersResult = ssmClient.getParameters(parametersRequest);
        if (!parametersResult.getInvalidParameters().isEmpty()) {
            throw new RuntimeException("Invalid parametersMap requested to AWS Parameter Store: " + parametersResult.getInvalidParameters());
        }
        return parametersResult.getParameters().stream()
                .collect(Collectors.toMap(Parameter::getName, Parameter::getValue));
    }
}
