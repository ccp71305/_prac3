package com.inttra.mercury.cam.contract.upload;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractsNormalizerTest {
    private final ContractsNormalizer normalizer = new ContractsNormalizer();

    @Test
    public void shouldNormalizeContractsToSingle() {
        //given
        Contract contract1 = createSingleCommitmentContract("Same Contract");
        Commitment commitment1 = createCommitment(RateType.NAC, 20);
        contract1.setCommitments(ImmutableList.of(commitment1));

        Contract contract2 = createSingleCommitmentContract("Same Contract");
        Commitment commitment2 = createCommitment(RateType.FAK, 10);
        contract2.setCommitments(ImmutableList.of(commitment2));

        List<Contract> contracts = ImmutableList.of(contract1, contract2);

        //when
        List<Contract> normalizedContracts = normalizer.apply(contracts);

        //then
        assertThat(normalizedContracts).hasSize(1);
        assertThat(normalizedContracts).first()
                .isEqualTo(contract1).isEqualTo(contract2);
        List<Commitment> commitments = normalizedContracts.get(0).getCommitments();
        assertThat(commitments).hasSize(2).contains(commitment1, commitment2);
    }

    @Test
    public void shouldNormalizeDifferentContracts() {
        //given
        Contract contract1 = createSingleCommitmentContract("Contract #1");
        Commitment commitment1 = createCommitment(RateType.NAC, 20);
        contract1.setCommitments(ImmutableList.of(commitment1));

        Contract contract2 = createSingleCommitmentContract("Contract #2");
        Commitment commitment2 = createCommitment(RateType.FAK, 10);
        contract2.setCommitments(ImmutableList.of(commitment2));

        List<Contract> contracts = ImmutableList.of(contract1, contract2);

        //when
        List<Contract> normalizedContracts = normalizer.apply(contracts);

        //then
        assertThat(normalizedContracts).hasSize(2);
        assertThat(normalizedContracts).contains(contract1, contract2);
    }

    private Commitment createCommitment(RateType rateType, int mqc) {
        Commitment commitment = new Commitment();
        commitment.setAccountId(191);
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
