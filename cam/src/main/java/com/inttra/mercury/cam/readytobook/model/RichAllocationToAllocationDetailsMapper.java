package com.inttra.mercury.cam.readytobook.model;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.RichAllocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import java.util.function.Function;

public class RichAllocationToAllocationDetailsMapper implements Function<RichAllocation, AllocationDetails> {

    @Override
    public AllocationDetails apply(RichAllocation richAllocation) {
        Allocation allocation = richAllocation.getAllocation();
        Forecast forecast = richAllocation.getForecast();
        Supply supply = richAllocation.getSupply();
        SupplyBy supplyBy = supply.getDetails().getSupplyBy();

        //TODO: Add alias and controlling branch for customer
        return AllocationDetails.builder()
                .allocationId(allocation.getAllocationId())
                .supplyId(supply.getUniqueId())
                .forecastId(forecast.getUniqueId())
                .yearAndWeek(forecast.getYearAndWeek())
                .quantity(forecast.getQuantity())
                .teuQuantity(allocation.getQuantity())
                .bookedTeu(allocation.getBookedTeu())
                .rateType(supply.getRateType())
                .containerType(forecast.getDetails().getContainerType())
                .containerTypeDescription(forecast.getDetails().getContainerTypeDescription())
                .customerId(forecast.getDetails().getCustomerParticipantId())
                .customerName(forecast.getDetails().getCustomerName())
                .portOfLoad(supplyBy == SupplyBy.PORT ? supply.getPort() : forecast.getDetails().getPortOfLoad())
                .portOfDischarge(forecast.getDetails().getPortOfDischarge())
                .carrierId(supply.getDetails().getCarrierParticipantId())
                .carrierName(supply.getDetails().getCarrierName())
                .contractNumber(supply.getDetails().getContractNumber())
                .tradeLane(supply.getDetails().getTradeLane())
                .carrierServiceName(supply.getDetails().getServiceName())
                .audit(allocation.getAudit())
                .build();
    }
}
