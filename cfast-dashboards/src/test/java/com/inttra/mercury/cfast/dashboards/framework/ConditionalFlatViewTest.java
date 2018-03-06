package com.inttra.mercury.cfast.dashboards.framework;

import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ConditionalFlatViewTest {
    private HashMapStore<String, Contract> contractsStore;
    private ConditionalFlatView<String, Contract> conditionalFlatView;

    @Before
    public void setUp() {
        contractsStore = new HashMapStore<>();
        conditionalFlatView = new ConditionalFlatView<>(contractsStore, new VersionUpdatePredicate<>(), new VersionRemovePredicate<>());
    }

    @Test
    public void shouldIgnoreLessOrEqualVersionsOnUpdate() {
        //given
        Contract initialContract = createContract("abc", 10, 20);
        conditionalFlatView.add(initialContract);

        //when
        Contract olderUpdate = createContract("abc", 4, 50);
        Contract oldUpdate = createContract("abc", 10, 60);
        conditionalFlatView.update(oldUpdate);
        conditionalFlatView.update(olderUpdate);

        // then
        assertThat(contractsStore.getItem("abc"))
                .isPresent().hasValue(initialContract);
    }

    @Test
    public void shouldUpdateToHigherVersion() {
        //given
        Contract initialContract = createContract("abc", 1, 20);
        conditionalFlatView.add(initialContract);

        //when
        Contract recentUpdate = createContract("abc", 3, 50);
        Contract oldUpdate = createContract("abc", 2, 60);
        conditionalFlatView.update(oldUpdate);
        conditionalFlatView.update(recentUpdate);

        // then
        assertThat(contractsStore.getItem("abc"))
                .isPresent().hasValue(recentUpdate);
    }

    @Test
    public void shouldIgnoreOldVersionOnRemove() {
        //given
        Contract initialContract = createContract("xyz", 10, 20);
        conditionalFlatView.add(initialContract);

        //when
        Contract remove = createContract("xyz", 9, 60);
        conditionalFlatView.remove(remove);

        // then
        assertThat(contractsStore.getItem("xyz"))
                .isPresent().hasValue(initialContract);
    }

    @Test
    public void shouldRemoveCurrentVersion() {
        //given
        Contract initialContract = createContract("xyz", 10, 20);
        conditionalFlatView.add(initialContract);

        //when
        Contract remove = createContract("xyz", 10, 100);
        conditionalFlatView.remove(remove);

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
