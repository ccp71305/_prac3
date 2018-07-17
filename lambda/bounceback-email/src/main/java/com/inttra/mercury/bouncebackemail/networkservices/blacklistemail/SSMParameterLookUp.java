package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.amazonaws.util.StringUtils;
import java.util.List;

public class SSMParameterLookUp {

    final static AWSSimpleSystemsManagement ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();

    public static String getClientSecretFromSSM() {
        String paramaterName  = System.getenv("CLIENT_SECRET_PATH");
        return lookup(paramaterName);
    }

    private static String lookup(String parameterName) {
        if (StringUtils.isNullOrEmpty(parameterName)) {
            throw new RuntimeException("AWS Parameter Store managed variable cannot be blank");
        }
        List<Parameter> parameters = fetchParameters(parameterName);
        return parameters.stream()
            .findFirst().map(Parameter::getValue)
            .orElseThrow(() -> new RuntimeException("AWS Parameter Store didn't return any value"));
    }

    private static List<Parameter> fetchParameters(String parameterKey) {
        GetParametersRequest parametersRequest = new GetParametersRequest()
            .withNames(parameterKey)
            .withWithDecryption(true);
        GetParametersResult parametersResult = ssmClient.getParameters(parametersRequest);
        validateResult(parametersResult);
        return parametersResult.getParameters();
    }

    private static void validateResult(GetParametersResult parametersResult) {
        List<String> invalidParameters = parametersResult.getInvalidParameters();
        if (invalidParameters != null && !invalidParameters.isEmpty()) {
            throw new RuntimeException("Invalid parameters requested from AWS Parameter Store: " + invalidParameters);
        }
    }

}
