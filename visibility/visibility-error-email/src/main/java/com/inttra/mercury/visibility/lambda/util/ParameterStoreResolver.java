package com.inttra.mercury.visibility.lambda.util;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.google.common.base.Strings;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;

import java.util.List;

public class ParameterStoreResolver {
    private final AWSSimpleSystemsManagement ssmClient;

    public ParameterStoreResolver() {
        this.ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();
    }

    /**
     * @param parameterName - If parameter starts with PARAMETER_PREFIX then parameter value passed to back.
     *                      Otherwise returned parameterName
     */
    public String lookup(String parameterName) {
        if (Strings.isNullOrEmpty(parameterName)) {
            throw new ProcessingException("AWS Parameter Store managed variable cannot be blank");
        }
        List<Parameter> parameters = fetchParameters(parameterName);
        return parameters.stream()
                .findFirst().map(Parameter::getValue)
                .orElseThrow(() -> new RuntimeException("AWS Parameter Store didn't return any value"));
    }

    private List<Parameter> fetchParameters(String parameterKey) {
        if (parameterKey.contains("${awsps:")) {
            parameterKey = parameterKey.replace("${awsps:", "").replaceAll("}$", "");
            System.out.println(parameterKey);
        }
        GetParametersRequest parametersRequest = new GetParametersRequest()
                .withNames(parameterKey)
                .withWithDecryption(true);
        GetParametersResult parametersResult = ssmClient.getParameters(parametersRequest);
        validateResult(parametersResult);
        return parametersResult.getParameters();
    }

    private void validateResult(GetParametersResult parametersResult) {
        List<String> invalidParameters = parametersResult.getInvalidParameters();
        if (invalidParameters != null && !invalidParameters.isEmpty()) {
            throw new RuntimeException("Invalid parameters requested from AWS Parameter Store: " + invalidParameters);
        }
    }
}
