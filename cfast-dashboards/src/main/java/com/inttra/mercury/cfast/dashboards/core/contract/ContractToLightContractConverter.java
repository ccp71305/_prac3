package com.inttra.mercury.cfast.dashboards.core.contract;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Commitment;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.MqcType;

import java.util.function.Function;

@Singleton
public class ContractToLightContractConverter implements Function<Contract, LightContract> {

    @Override
    public LightContract apply(Contract item) {
        int totalMqc = item.getContractLevelMqcs() == null ? 0 : item.getContractLevelMqcs();
        if (item.getMqcType() == MqcType.TERM || item.getMqcType() == null) {
            totalMqc = item.getCommitments().stream()
                    .mapToInt(Commitment::getMqcsInTEUs)
                    .sum();
        }
        return LightContract.builder()
                .carrierParticipantId(item.getCarrierParticipantId())
                .contractNumber(item.getContractNumber())
                .effectiveFrom(item.getEffectiveFrom())
                .effectiveUntil(item.getEffectiveUntil())
                .globalParticipantId(item.getGlobalParticipantId())
                .uniqueId(item.getUniqueId())
                .version(item.getVersion())
                .totalMqc(totalMqc)
                .totalBooked(item.totalBookedTeu())
                .build();
    }
}
