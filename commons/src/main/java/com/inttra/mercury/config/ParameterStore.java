package com.inttra.mercury.config;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.function.Consumer;

/**
 * SSM - Simple System Manager, allows to keep encrypted sensitive data in Parameter Store (ec2 -> Parameter Store)
 * For retrieving sensitive data AWS role should have an access to IAM -> Encrypted Key.
 * <p>
 * If parameter starts with PARAMETER_PREFIX then it is managed by AWS Parameter Store,
 * value will be fetched and callback called with the value.
 * <p>
 * If parameter is not prefixed, it is considered as bare and callback is also called.
 */
public class ParameterStore {
    public static final String PARAMETER_PREFIX = "awsps:";
    private final AWSSimpleSystemsManagement ssmClient;

    public ParameterStore() {
        this.ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();
    }

    public ParameterStore(AWSSimpleSystemsManagement ssmClient) {
        this.ssmClient = ssmClient;
    }

    /**
     * @param parameterName            - If parameter starts with PARAMETER_PREFIX then parameter value passed to callback.
     *                                 Otherwise callback is called with bare parameterName
     * @param onParameterValueCallback - callback called always
     */
    public void process(String parameterName, Consumer<String> onParameterValueCallback) {
        if (StringUtils.isBlank(parameterName)) {
            return;
        }
        if (!parameterName.startsWith(PARAMETER_PREFIX)) {
            onParameterValueCallback.accept(parameterName);
            return;
        }
        final String parameterKey = parameterName.substring(PARAMETER_PREFIX.length());
        List<Parameter> parameters = fetchParameters(parameterKey);
        final String parameterValue = parameters.stream()
                .findFirst().map(Parameter::getValue)
                .orElseThrow(() -> new RuntimeException("AWS Parameter Store didn't return any value"));

        onParameterValueCallback.accept(parameterValue);
    }

    private List<Parameter> fetchParameters(String parameterKey) {
        GetParametersRequest parametersRequest = new GetParametersRequest()
                .withNames(parameterKey)
                .withWithDecryption(true);
        GetParametersResult parametersResult = ssmClient.getParameters(parametersRequest);
        if (!parametersResult.getInvalidParameters().isEmpty()) {
            throw new RuntimeException("Invalid parameters requested from AWS Parameter Store: " + parametersResult.getInvalidParameters());
        }
        return parametersResult.getParameters();
    }
}
