package com.inttra.mercury.db.migration.aws.ssm;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;

import java.util.Map;

import static java.util.stream.Collectors.toMap;

public class ParamStore {

    private final AWSSimpleSystemsManagement ssmClient;

    public ParamStore() {
        this.ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();
    }

    public Map<String, String> getParameters(String... parameterKeys) {
        GetParametersRequest parametersRequest = new GetParametersRequest()
                .withNames(parameterKeys)
                .withWithDecryption(true);
        GetParametersResult parametersResult = ssmClient.getParameters(parametersRequest);
        if (!parametersResult.getInvalidParameters().isEmpty()) {
            throw new ParameterNameNotFound("Invalid SSM Parameter Store parameters: " + parametersResult.getInvalidParameters());
        }

        return parametersResult.getParameters().stream()
                .collect(toMap(Parameter::getName, Parameter::getValue));
    }
}
