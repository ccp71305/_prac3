package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContractService;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class LightContractServiceTest {
    @Inject
    private Store<String, LightContract> contractStore;

    @Inject
    private LightContractService lightContractService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldReturnById() {
        //given
        final LightContract contract1 = createContract("1");
        final LightContract contract2 = createContract("2");
        final LightContract contract3 = createContract("3");
        Stream.of(contract1, contract2, contract3).forEach(contractStore::putItem);

        //when
        final Optional<LightContract> returnedContract = lightContractService.getContractBy("2");

        //then
        assertThat(returnedContract).hasValue(contract2);
    }

    private LightContract createContract(String contractId) {
        return LightContract.builder()
                .uniqueId(contractId)
                .build();
    }
}
