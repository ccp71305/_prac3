package com.inttra.mercury.partnerintegration;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.amazonaws.util.StringUtils;
import com.google.common.base.Strings;

public class Utils {

    public static String genEnv(String keyName) {
        String value = System.getenv(keyName);
        if(Strings.isNullOrEmpty(value)) {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", keyName));
        }
        return value;
    }

    public static String ssmParameterlookup(String parameterName) {
        if (StringUtils.isNullOrEmpty(parameterName)) {
            throw new IllegalArgumentException("AWS Parameter Store managed variable cannot be blank");
        }

        GetParametersResult parametersResult = AWSSimpleSystemsManagementClientBuilder.defaultClient().
            getParameters(new GetParametersRequest().withNames(parameterName).withWithDecryption(true));

        if (parametersResult != null && parametersResult.getInvalidParameters() != null && !parametersResult.getInvalidParameters().isEmpty()) {
            throw new IllegalArgumentException("Invalid parameters requested from AWS Parameter Store: " + parametersResult.getInvalidParameters());
        }
        return parametersResult.getParameters().stream().map(Parameter::getValue).findFirst().orElse(null);
    }
}
