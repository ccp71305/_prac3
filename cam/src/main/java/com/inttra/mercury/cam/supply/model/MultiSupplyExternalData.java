package com.inttra.mercury.cam.supply.model;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultiSupplyExternalData {
    private Integer globalParticipantId;
    private NetworkParticipant carrier;
    private Contract contract;
    private CarrierService carrierService;
    private List<Seaport> seaports;
}
