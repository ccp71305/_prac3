package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionRemovePredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.VersionUpdatePredicate;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ConditionalStoreProcessorTest {
    private HashMapStore<String, Contract> contractsStore;
    private ConditionalStoreProcessor<String, Contract> conditionalStoreProcessor;

    @Before
    public void setUp() {
        contractsStore = new HashMapStore<>();
        conditionalStoreProcessor = new ConditionalStoreProcessor<>(contractsStore, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
    }

    @Test
    public void shouldIgnoreLessOrEqualVersionsOnUpdate() {
        //given
        Contract initialContract = createContract("abc", 10, 20);
        conditionalStoreProcessor.onAdd(initialContract);

        //when
        Contract olderUpdate = createContract("abc", 4, 50);
        Contract oldUpdate = createContract("abc", 10, 60);
        conditionalStoreProcessor.onUpdate(oldUpdate, olderUpdate);

        // then
        assertThat(contractsStore.getItem("abc"))
                .isPresent().hasValue(initialContract);
    }

    @Test
    public void shouldUpdateToHigherVersion() {
        //given
        Contract initialContract = createContract("abc", 1, 20);
        conditionalStoreProcessor.onAdd(initialContract);

        //when
        Contract recentUpdate = createContract("abc", 3, 50);
        Contract oldUpdate = createContract("abc", 2, 60);
        conditionalStoreProcessor.onUpdate(oldUpdate, recentUpdate);

        // then
        assertThat(contractsStore.getItem("abc"))
                .isPresent().hasValue(recentUpdate);
    }

    @Test
    public void shouldUpdateToHigherFromNullVersion() {
        //given
        Contract initialContract = createContract("abc", null, 20);
        conditionalStoreProcessor.onAdd(initialContract);

        //when
        Contract recentUpdate = createContract("abc", 1, 50);
        Contract oldUpdate = createContract("abc", null, 60);
        conditionalStoreProcessor.onUpdate(oldUpdate, recentUpdate);

        // then
        assertThat(contractsStore.getItem("abc"))
                .isPresent().hasValue(recentUpdate);
    }

    @Test
    public void shouldIgnoreOldVersionOnRemove() {
        //given
        Contract initialContract = createContract("xyz", 10, 20);
        conditionalStoreProcessor.onAdd(initialContract);

        //when
        Contract remove = createContract("xyz", 9, 60);
        conditionalStoreProcessor.onRemove(remove);

        // then
        assertThat(contractsStore.getItem("xyz"))
                .isPresent().hasValue(initialContract);
    }

    @Test
    public void shouldRemoveCurrentVersion() {
        //given
        Contract initialContract = createContract("xyz", 10, 20);
        conditionalStoreProcessor.onAdd(initialContract);

        //when
        Contract remove = createContract("xyz", 10, 100);
        conditionalStoreProcessor.onRemove(remove);

        // then
        assertThat(contractsStore.getItem("xyz"))
                .isNotPresent();
    }

    private Contract createContract(String contractId, Integer version, int totalMqc) {
        Contract aContract = new Contract();
        aContract.setUniqueId(contractId);
        aContract.setVersion(version);
        aContract.setContractLevelMqcs(totalMqc);
        return aContract;
    }
}
