package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.amazonaws.util.StringUtils;

public class SSMParameterLookUp {
    final static AWSSimpleSystemsManagement ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();

    public static String lookup(String parameterName) {
        if (StringUtils.isNullOrEmpty(parameterName)) {
            throw new RuntimeException("AWS Parameter Store managed variable cannot be blank");
        }

        GetParametersResult parametersResult = ssmClient.getParameters(new GetParametersRequest()
                .withNames(parameterName).withWithDecryption(true));

        if (parametersResult != null && parametersResult.getInvalidParameters() != null && !parametersResult.getInvalidParameters().isEmpty()) {
            throw new RuntimeException("Invalid parameters requested from AWS Parameter Store: " + parametersResult.getInvalidParameters());
        }
        return parametersResult.getParameters().stream().map(Parameter::getValue).findFirst().orElse(null);

    }

}
