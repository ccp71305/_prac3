package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.inttra.mercury.providers.common.model.ProviderInvocation;
import org.junit.Assert;
import org.junit.Test;
import java.util.Optional;


public class IntegrationTypeMappingTest {

    @Test
    public void getIntegrationTypeStatusForOraganizationStatusAsNotConnected() {
        Assert.assertEquals(IntegrationType.Register, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.empty(), Optional.empty()));
        Assert.assertEquals(IntegrationType.None, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.empty(), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name()).build())));
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.empty(), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.CONNECTED.name()).build())));
        Assert.assertEquals(IntegrationType.Register, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.empty(), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.ERROR.name()).build())));
        Assert.assertEquals(IntegrationType.Register, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.empty(), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.CONNECTION_REQUESTED.name()).build())));
    }

    @Test
    public void getIntegrationTypeStatusForOraganizationStatusAsConnected() {
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.of(ProviderInvocation.builder().build()), Optional.empty()));
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.of(ProviderInvocation.builder().build()), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.REGISTRATION_SUBMITTED.name()).build())));
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.of(ProviderInvocation.builder().build()), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.CONNECTED.name()).build())));
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.of(ProviderInvocation.builder().build()), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.ERROR.name()).build())));
        Assert.assertEquals(IntegrationType.Connect, IntegrationTypeMapping.getIntegrationTypeStatus(Optional.of(ProviderInvocation.builder().build()), Optional.of(ProviderInvocation.builder().status(WaveBLInvocationStatus.CONNECTION_REQUESTED.name()).build())));
    }

}