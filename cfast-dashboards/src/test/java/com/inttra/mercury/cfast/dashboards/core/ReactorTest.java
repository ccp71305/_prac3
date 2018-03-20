package com.inttra.mercury.cfast.dashboards.core;

import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ReactorTest {

    @Test
    public void shouldProcessEventByAllHandlers() {
        // given
        AllocationEventHandler allocationEventHandler = mock(AllocationEventHandler.class);
        ContractEventHandler contractEventHandler = mock(ContractEventHandler.class);
        Reactor reactor = new Reactor(null, allocationEventHandler, contractEventHandler);

        //when
        AllocationAddedEvent event = new AllocationAddedEvent(LightAllocation.builder().build());
        reactor.processNextEvent(event);

        //then
        verify(allocationEventHandler).handleEvent(eq(event));
        verify(contractEventHandler).handleEvent(eq(event));
    }
}
