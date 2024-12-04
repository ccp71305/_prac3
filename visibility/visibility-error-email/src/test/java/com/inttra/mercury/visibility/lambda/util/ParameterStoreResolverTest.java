package com.inttra.mercury.visibility.lambda.util;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class ParameterStoreResolverTest {

    @Mock
    AWSSimpleSystemsManagement ssmClient;

    @Mock
    GetParametersResult result;

    @Test
    void lookup() {
        try(MockedStatic<AWSSimpleSystemsManagementClientBuilder> builder = mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            builder.when(AWSSimpleSystemsManagementClientBuilder::defaultClient).thenReturn(ssmClient);
            ParameterStoreResolver resolver = new ParameterStoreResolver();
            assertThrows(ProcessingException.class, ()->resolver.lookup(null));

            List<String> invalidParameters = List.of("param", "param");
            doReturn(result).when(ssmClient).getParameters(any());
            doReturn(invalidParameters).when(result).getInvalidParameters();
            assertThrows(RuntimeException.class, ()->resolver.lookup("test"));

            doReturn(null).when(result).getInvalidParameters();
            Parameter parameter = new Parameter();
            parameter.setValue("testValue");
            doReturn(List.of(parameter)).when(result).getParameters();
            assertEquals(resolver.lookup("test"), "testValue");
        }
    }
}