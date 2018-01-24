package com.inttra.mercury.cam.contract.csv;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class CommitmentsGrouperTest {
    private final CommitmentsGrouper commitmentsGrouper = new CommitmentsGrouper();

    @Test
    public void shouldReduceContractsToSingle() {
        //given
        Contract contract1 = createSingleCommitmentContract("Same Contract");
        Commitment commitment1 = createCommitment(RateType.NAC, 20);
        contract1.setCommitments(ImmutableList.of(commitment1));

        Contract contract2 = createSingleCommitmentContract("Same Contract");
        Commitment commitment2 = createCommitment(RateType.FAK, 10);
        contract2.setCommitments(ImmutableList.of(commitment2));

        List<ContractImportCsvItem> contractImportItems = Stream.of(contract1, contract2)
                .map(contract -> new ContractImportCsvItem(null, null, contract))
                .collect(Collectors.toList());

        //when
        List<ContractImportCsvItem> reducedContracts = commitmentsGrouper.groupCommitments(contractImportItems);

        //then
        assertThat(reducedContracts).hasSize(2);
        ContractImportCsvItem firstRowContract = reducedContracts.get(0);
        ContractImportCsvItem secondRowContract = reducedContracts.get(1);
        assertThat(firstRowContract).isEqualTo(secondRowContract);
        assertThat(firstRowContract.getContract().getCommitments())
                .containsExactlyElementsOf(secondRowContract.getContract().getCommitments());
    }

    @Test
    public void shouldReduceDifferentContracts() {
        //given
        Contract contract1 = createSingleCommitmentContract("Contract #1");
        Commitment commitment1 = createCommitment(RateType.NAC, 20);
        contract1.setCommitments(ImmutableList.of(commitment1));

        Contract contract2 = createSingleCommitmentContract("Contract #2");
        Commitment commitment2 = createCommitment(RateType.FAK, 10);
        contract2.setCommitments(ImmutableList.of(commitment2));

        List<ContractImportCsvItem> contractImportItems = Stream.of(contract1, contract2)
                .map(contract -> new ContractImportCsvItem(null, null, contract))
                .collect(Collectors.toList());

        //when
        List<ContractImportCsvItem> reducedContracts = commitmentsGrouper.groupCommitments(contractImportItems);

        //then
        assertThat(reducedContracts).hasSize(2);
        ContractImportCsvItem firstRowContract = reducedContracts.get(0);
        ContractImportCsvItem secondRowContract = reducedContracts.get(1);
        assertThat(firstRowContract).isNotEqualTo(secondRowContract);
        assertThat(firstRowContract.getContract().getCommitments())
                .doesNotContainAnyElementsOf(secondRowContract.getContract().getCommitments());
    }

    private Commitment createCommitment(RateType rateType, int mqc) {
        Commitment commitment = new Commitment();
        commitment.setAccountKey("191");
        commitment.setAccountName("Account A");
        commitment.setMqcsInTEUs(mqc);
        commitment.setRateType(rateType);
        return commitment;
    }

    private Contract createSingleCommitmentContract(String contractNumber) {
        Contract contract = new Contract();
        contract.setGlobalParticipantId(1);
        contract.setContractNumber(contractNumber);
        contract.setCarrierName("Maersk");
        contract.setCarrierParticipantId(120);
        contract.setComments("Comments on " + contractNumber);
        contract.setEffectiveFrom(LocalDate.of(2017, 10, 30));
        contract.setEffectiveUntil(LocalDate.of(2018, 10, 30));
        contract.setVersion(1);
        contract.setAudit(new Audit());
        return contract;
    }
}
