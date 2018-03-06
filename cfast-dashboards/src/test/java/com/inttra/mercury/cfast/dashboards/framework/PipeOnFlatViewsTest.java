package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class PipeOnFlatViewsTest {
    private FlatView<String, Contract> flatView1;
    private HashMapStore<String, Contract> contractStore1;
    private HashMapStore<String, Contract> contractStore2;

    @Before
    public void setUp() {
        contractStore1 = new HashMapStore<>();
        flatView1 = new FlatView<>(contractStore1);

        contractStore2 = new HashMapStore<>();
        FlatView<String, Contract> flatView2 = new FlatView<>(contractStore2);

        flatView1.streamEventsTo(new Pipe<>(Function.identity(), flatView2));
    }

    @Test
    public void shouldMirrorFlatViewsAddition() {
        //given
        Contract contract = createContract("abc", 100);

        //when
        flatView1.add(contract);

        //then
        assertThat(contractStore1.getItem(contract.getKey())).hasValue(contract);
        assertThat(contractStore2.getItem(contract.getKey())).hasValue(contract);
    }

    @Test
    public void shouldMirrorFlatViewsUpdates() {
        //given
        Contract contract = createContract("abc", 100);
        Contract contractUpdated1 = createContract("abc", 150);
        Contract contractUpdated2 = createContract("abc", 200);

        //when
        flatView1.add(contract);
        flatView1.update(contractUpdated1);
        flatView1.update(contractUpdated2);

        //then
        assertThat(contractStore1.getItem(contract.getKey())).hasValue(contractUpdated2);
        assertThat(contractStore2.getItem(contract.getKey())).hasValue(contractUpdated2);
    }

    @Test
    public void shouldMirrorFlatViewsRemoves() {
        //given
        Contract contract = createContract("abc", 100);
        Contract contractRemoved = createContract("abc", 0);

        //when
        flatView1.add(contract);
        flatView1.remove(contractRemoved);

        //then
        assertThat(contractStore1.getItem(contract.getKey()))
                .isNotPresent();
        assertThat(contractStore2.getItem(contractRemoved.getKey()))
                .isNotPresent();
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
