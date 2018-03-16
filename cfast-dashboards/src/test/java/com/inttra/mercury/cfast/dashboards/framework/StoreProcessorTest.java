package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class StoreProcessorTest {
    @Mock
    private HashMapStore<String, Contract> store;
    @Mock
    private Subscriber<Contract> subscriber;
    @InjectMocks
    private StoreProcessor<String, Contract> storeProcessor;

    @Before
    public void setUp() {
        storeProcessor.subscribe(subscriber);
    }

    @Test
    public void shouldHandleAddition() {
        //given
        Contract contract = createContract("ContractNumber", 40);

        //when
        storeProcessor.add(contract);

        //then
        verify(store).getItem(eq(contract.getKey()));
        verify(store).putItem(eq(contract));
        verify(subscriber).onAdd(eq(contract));
    }

    @Test
    public void shouldHandleAdditionAsUpdateIfItemExists() {
        //given
        Contract contract = createContract("ContractNumber", 40);
        Contract contractUpdate = createContract("ContractNumber", 55);
        given(store.getItem(contract.getKey())).willReturn(Optional.of(contract));

        //when
        storeProcessor.add(contractUpdate);

        //then
        verify(store, times(2)).getItem(eq(contract.getKey()));
        verify(store).putItem(eq(contractUpdate));
        verify(subscriber).onUpdate(eq(contract), eq(contractUpdate));
    }

    @Test
    public void shouldHandleUpdates() {
        //given
        Contract contract = createContract("ContractNumber", 40);
        Contract contractUpdate = createContract("ContractNumber", 55);
        given(store.getItem(contract.getKey())).willReturn(Optional.of(contract));

        //when
        storeProcessor.update(contractUpdate);

        //then
        verify(store).getItem(eq(contract.getKey()));
        verify(store).putItem(eq(contractUpdate));
        verify(subscriber).onUpdate(eq(contract), eq(contractUpdate));
    }

    @Test
    public void shouldHandleRemoves() {
        //given
        Contract contract = createContract("ContractNumber", 40);
        given(store.getItem(contract.getKey())).willReturn(Optional.of(contract));

        //when
        storeProcessor.remove(contract);

        //then
        verify(store).getItem(eq(contract.getKey()));
        verify(store).removeItem(eq(contract.getKey()));
        verify(subscriber).onRemove(eq(contract));
    }

    @Test
    public void shouldStoreAddedItems() {
        //given
        HashMapStore<String, Contract> store = new HashMapStore<>();
        StoreProcessor<String, Contract> contractStoreProcessor = new StoreProcessor<>(store);
        Contract abcContract = createContract("ABC", 44);

        //when
        contractStoreProcessor.add(abcContract);

        //then
        assertThat(store.getItem(abcContract.getKey()))
                .isPresent()
                .hasValue(abcContract);
    }

    @Test
    public void shouldStoreUpdatedItems() {
        //given
        HashMapStore<String, Contract> store = new HashMapStore<>();
        StoreProcessor<String, Contract> contractStoreProcessor = new StoreProcessor<>(store);
        Contract abcContract = createContract("ABC", 44);
        Contract abcContractUpdated = createContract("ABC", 20);
        Contract xyzContract = createContract("XYZ", 77);

        //when
        contractStoreProcessor.add(abcContract);
        contractStoreProcessor.update(abcContractUpdated);
        contractStoreProcessor.update(xyzContract);

        //then
        assertThat(store.getItem(abcContract.getKey()))
                .isPresent()
                .hasValue(abcContractUpdated);
        assertThat(store.getItem(xyzContract.getKey()))
                .isNotPresent();
    }

    @Test
    public void shouldRemoveItems() {
        //given
        HashMapStore<String, Contract> store = new HashMapStore<>();
        StoreProcessor<String, Contract> contractStoreProcessor = new StoreProcessor<>(store);
        Contract abcContract = createContract("ABC", 44);

        //when
        contractStoreProcessor.add(abcContract);
        contractStoreProcessor.remove(abcContract);

        //then
        assertThat(store.getItem(abcContract.getKey()))
                .isNotPresent();
    }

    @Test
    public void shouldSupportCrudOpsOnItems() {
        //given
        HashMapStore<String, Contract> store = new HashMapStore<>();
        StoreProcessor<String, Contract> contractStoreProcessor = new StoreProcessor<>(store);
        Contract abcContract = createContract("ABC", 44);
        Contract xyzContract = createContract("XYZ", 44);
        Contract xyzContractUpdated = createContract("XYZ", 33);

        //when
        contractStoreProcessor.add(abcContract);
        contractStoreProcessor.add(xyzContract);
        contractStoreProcessor.update(xyzContractUpdated);
        contractStoreProcessor.remove(createContract("ABC", 0));

        //then
        assertThat(store.getItem(abcContract.getKey())).isNotPresent();
        assertThat(store.getItem(xyzContract.getKey())).isPresent()
                .hasValue(xyzContractUpdated);
    }

    private static Contract createContract(String number, int mqc) {
        Contract item = new Contract();
        item.setCarrierParticipantId(120);
        item.setUniqueId("190|" + number + "|1235|34535");
        item.setContractNumber(number);
        item.setEffectiveFrom(LocalDate.now().minusDays(10));
        item.setEffectiveFrom(LocalDate.now().plusDays(100));
        item.setGlobalParticipantId(190);
        item.setContractLevelMqcs(mqc);
        return item;
    }
}
