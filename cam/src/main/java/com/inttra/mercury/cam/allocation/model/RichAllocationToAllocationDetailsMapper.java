package com.inttra.mercury.cam.allocation.model;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Singleton
public class RichAllocationToAllocationDetailsMapper implements Function<RichAllocation, AllocationDetails> {
    private final CachingContainerTypeService cachingContainerTypeService;
    private final LoadingCache<String, Optional<Customer>> customerCache;


    @Inject
    public RichAllocationToAllocationDetailsMapper(CachingContainerTypeService cachingContainerTypeService,
                                                   CustomerService customerService) {
        this.cachingContainerTypeService = cachingContainerTypeService;
        this.customerCache = CacheBuilder.newBuilder()
                .expireAfterAccess(10, TimeUnit.SECONDS)
                .build(new CacheLoader<String, Optional<Customer>>() {
                    public Optional<Customer> load(String customerKey) {
                        return customerService.getByKey(customerKey);
                    }
                });
    }

    @Override
    public AllocationDetails apply(RichAllocation richAllocation) {
        Allocation allocation = richAllocation.getAllocation();
        Forecast forecast = richAllocation.getForecast();
        Supply supply = richAllocation.getSupply();
        SupplyBy supplyBy = supply.getDetails().getSupplyBy();

        final String containerType = forecast.getDetails().getContainerType();
        String customerKey = forecast.getDetails().getCustomerKey();
        AllocationDetails allocationDetails = AllocationDetails.builder()
                .allocationId(allocation.getAllocationId())
                .supplyId(supply.getUniqueId())
                .forecastId(forecast.getUniqueId())
                .fFReferenceNumbers(allocation.getFFReferenceNumbers())
                .yearAndWeek(forecast.getYearAndWeek())
                .containerQuantity(calculateContainerQuantity(allocation.getQuantity(), containerType).orElse(null))
                .allocatedTeu(allocation.getQuantity())
                .bookedTeu(allocation.getBookedTeu())
                .rateType(supply.getRateType())
                .containerType(containerType)
                .containerTypeDescription(forecast.getDetails().getContainerTypeDescription())
                .customerKey(customerKey)
                .customerAlias(forecast.getDetails().getCustomerAlias())
                .customerName(forecast.getDetails().getCustomerName())
                .portOfLoad(supplyBy == SupplyBy.PORT ? supply.getPort() : forecast.getDetails().getPortOfLoad())
                .portOfDischarge(forecast.getDetails().getPortOfDischarge())
                .carrierId(supply.getDetails().getCarrierParticipantId())
                .carrierName(supply.getDetails().getCarrierName())
                .contractNumber(supply.getDetails().getContractNumber())
                .tradeLane(supply.getDetails().getTradeLane())
                .carrierServiceId(supply.getDetails().getServiceId())
                .carrierServiceName(supply.getDetails().getServiceName())
                .audit(allocation.getAudit())
                .build();

        enrichWithCustomerData(customerKey, allocationDetails);
        return allocationDetails;
    }

    private void enrichWithCustomerData(String customerKey, AllocationDetails allocationDetails) {
        if (allocationDetails.getCustomerAlias() == null || allocationDetails.getCustomerName() == null) {
            Optional<Customer> customerOptional = customerCache.getUnchecked(customerKey);
            if (customerOptional.isPresent()) {
                Customer customer = customerOptional.get();
                if (allocationDetails.getCustomerName() == null) {
                    allocationDetails.setCustomerName(customer.getName());
                }
                if (allocationDetails.getCustomerAlias() == null) {
                    allocationDetails.setCustomerAlias(customer.getAlias());
                }
            }
        }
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
