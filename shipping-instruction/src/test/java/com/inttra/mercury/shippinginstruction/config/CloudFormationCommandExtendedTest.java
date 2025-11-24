package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.services.cloudformation.AmazonCloudFormation;
import com.amazonaws.services.cloudformation.model.AmazonCloudFormationException;
import com.amazonaws.services.cloudformation.model.CreateStackRequest;
import com.amazonaws.services.cloudformation.model.CreateStackResult;
import com.amazonaws.services.cloudformation.model.DescribeStacksRequest;
import com.amazonaws.services.cloudformation.model.DescribeStacksResult;
import com.amazonaws.services.cloudformation.model.Stack;
import com.amazonaws.services.cloudformation.model.UpdateStackRequest;
import com.amazonaws.services.cloudformation.model.UpdateStackResult;
import com.amazonaws.waiters.Waiter;
import com.amazonaws.waiters.WaiterParameters;
import com.amazonaws.waiters.WaiterHandler;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Extended tests for {@link CloudFormationCommand} covering private helper
 * logic
 * via reflection with mocked AWS client to avoid real network calls.
 */
class CloudFormationCommandExtendedTest {

    @Test
    @DisplayName("getResource missing resource wraps IllegalArgumentException in InvocationTargetException")
    void testGetResourceMissing() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        Method m = CloudFormationCommand.class.getDeclaredMethod("getResource", String.class);
        m.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class,
                () -> m.invoke(cmd, "no_such_resource.yaml"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("no_such_resource.yaml"));
    }

    @Test
    @DisplayName("stackExists returns true when describeStacks succeeds")
    void testStackExistsTrue() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        AmazonCloudFormation mockClient = mock(AmazonCloudFormation.class);
        DescribeStacksResult result = new DescribeStacksResult();
        result.setStacks(List.of(new Stack().withStackName("MyStack")));
        when(mockClient.describeStacks(any(DescribeStacksRequest.class))).thenReturn(result);
        injectClient(cmd, mockClient);
        Method m = CloudFormationCommand.class.getDeclaredMethod("stackExists", String.class);
        m.setAccessible(true);
        Object exists = m.invoke(cmd, "MyStack");
        assertEquals(Boolean.TRUE, exists);
    }

    @Test
    @DisplayName("stackExists returns false when describeStacks throws exception")
    void testStackExistsFalse() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        AmazonCloudFormation mockClient = mock(AmazonCloudFormation.class);
        when(mockClient.describeStacks(any(DescribeStacksRequest.class)))
                .thenThrow(new AmazonCloudFormationException("not found"));
        injectClient(cmd, mockClient);
        Method m = CloudFormationCommand.class.getDeclaredMethod("stackExists", String.class);
        m.setAccessible(true);
        Object exists = m.invoke(cmd, "MissingStack");
        assertEquals(Boolean.FALSE, exists);
    }

    @Test
    @DisplayName("createStack invokes client with provided parameters")
    void testCreateStackInvocation() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        AmazonCloudFormation mockClient = mock(AmazonCloudFormation.class);
        CreateStackResult createResult = new CreateStackResult();
        createResult.setStackId("stack-123");
        when(mockClient.createStack(any(CreateStackRequest.class))).thenReturn(createResult);
        injectClient(cmd, mockClient);
        Method buildParams = CloudFormationCommand.class.getDeclaredMethod("buildParameters", Map.class);
        buildParams.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<?> params = (Collection<?>) buildParams.invoke(cmd, Map.of("Param1", "Value1"));
        Method create = CloudFormationCommand.class.getDeclaredMethod("createStack", String.class, String.class,
                Collection.class);
        create.setAccessible(true);
        create.invoke(cmd, "TestStack", "TemplateBody", params);
        verify(mockClient, times(1)).createStack(any(CreateStackRequest.class));
    }

    @Test
    @DisplayName("updateStack invokes client with provided parameters")
    void testUpdateStackInvocation() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        AmazonCloudFormation mockClient = mock(AmazonCloudFormation.class);
        UpdateStackResult updateResult = new UpdateStackResult();
        updateResult.setStackId("stack-456");
        when(mockClient.updateStack(any(UpdateStackRequest.class))).thenReturn(updateResult);
        injectClient(cmd, mockClient);
        Method buildParams = CloudFormationCommand.class.getDeclaredMethod("buildParameters", Map.class);
        buildParams.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<?> params = (Collection<?>) buildParams.invoke(cmd, Map.of("ParamA", "ValueA"));
        Method update = CloudFormationCommand.class.getDeclaredMethod("updateStack", String.class, String.class,
                Collection.class);
        update.setAccessible(true);
        update.invoke(cmd, "UpdateStack", "TemplateBody2", params);
        verify(mockClient, times(1)).updateStack(any(UpdateStackRequest.class));
    }

    @Test
    @DisplayName("waitForCompletion delegates to waiter run")
    void testWaitForCompletion() throws Exception {
        CloudFormationCommand cmd = new CloudFormationCommand();
        AtomicBoolean invoked = new AtomicBoolean(false);
        Waiter<DescribeStacksRequest> waiter = new Waiter<>() {
            @Override
            public void run(WaiterParameters<DescribeStacksRequest> param) {
                invoked.set(true);
            }

            @Override
            public Future<Void> runAsync(WaiterParameters<DescribeStacksRequest> param,
                    WaiterHandler handler) {
                invoked.set(true);
                return CompletableFuture.completedFuture(null);
            }
        };
        Method waitMethod = CloudFormationCommand.class.getDeclaredMethod("waitForCompletion", String.class,
                Waiter.class);
        waitMethod.setAccessible(true);
        waitMethod.invoke(cmd, "AnyStack", waiter);
        assertTrue(invoked.get());
    }

    private void injectClient(CloudFormationCommand cmd, AmazonCloudFormation mockClient) throws Exception {
        Field f = CloudFormationCommand.class.getDeclaredField("cloudFormationClient");
        f.setAccessible(true);
        f.set(cmd, mockClient);
    }
}
