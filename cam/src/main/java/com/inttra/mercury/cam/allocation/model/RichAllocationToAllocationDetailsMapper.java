package com.inttra.mercury.cam.allocation.model;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import java.util.Optional;
import java.util.function.Function;

@Singleton
public class RichAllocationToAllocationDetailsMapper implements Function<RichAllocation, AllocationDetails> {
    private final CachingContainerTypeService cachingContainerTypeService;

    @Inject
    public RichAllocationToAllocationDetailsMapper(CachingContainerTypeService cachingContainerTypeService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
    }

    @Override
    public AllocationDetails apply(RichAllocation richAllocation) {
        Allocation allocation = richAllocation.getAllocation();
        Forecast forecast = richAllocation.getForecast();
        Supply supply = richAllocation.getSupply();
        SupplyBy supplyBy = supply.getDetails().getSupplyBy();

        final String containerType = forecast.getDetails().getContainerType();
        return AllocationDetails.builder()
                .allocationId(allocation.getAllocationId())
                .supplyId(supply.getUniqueId())
                .forecastId(forecast.getUniqueId())
                .yearAndWeek(forecast.getYearAndWeek())
                .containerQuantity(calculateContainerQuantity(allocation.getQuantity(), containerType).orElse(null))
                .allocatedTeu(allocation.getQuantity())
                .bookedTeu(allocation.getBookedTeu())
                .rateType(supply.getRateType())
                .containerType(containerType)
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

    private Optional<Integer> calculateContainerQuantity(int allocatedQty, String containerCode) {
        Optional<ContainerType> containerTypeOptional = cachingContainerTypeService.getContainerType(containerCode);
        if (containerTypeOptional.isPresent()) {
            ContainerType containerType = containerTypeOptional.get();
            double quantityAllocated = allocatedQty / containerType.getTeu();
            return Optional.of((int) Math.ceil(quantityAllocated));
        }
        return Optional.empty();
    }
}
