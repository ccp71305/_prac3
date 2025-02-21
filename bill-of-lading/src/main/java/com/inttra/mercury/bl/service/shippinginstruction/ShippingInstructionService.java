package com.inttra.mercury.bl.service.shippinginstruction;

import com.google.inject.Singleton;
import com.inttra.mercury.bl.service.shippinginstruction.model.SIDetailForBillOfLading;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Slf4j
@Singleton
public class ShippingInstructionService {

    private final ServiceDefinition serviceDefinition;
    private final ServiceClient client;

    @Inject
    public ShippingInstructionService(@Named("si4bl") ServiceDefinition serviceDefinition, ServiceClient client) {
        this.serviceDefinition = serviceDefinition;
        this.client = client;
    }

    public SIDetailForBillOfLading getSIInfoByBL(Integer carrierCompanyId, String blNumber) {
        try {
            MultivaluedMap<String, List<String>> params = new MultivaluedHashMap<>();
            params.add("carrierId", List.of(String.valueOf(carrierCompanyId)));
            params.add("blNumber", List.of(blNumber));
            log.info("Calling Shipping Instruction Service to get SI information for CarrierID# {} and BL# {}", carrierCompanyId,  blNumber);
            return client.get(serviceDefinition.getUri() , null, SIDetailForBillOfLading.class)
                    .orElse(null);
        }
        catch (Exception e) {
            log.error("Exception occurred while calling Shipping Instruction Service to get SI information for CarrierID# {} and BL# {}", carrierCompanyId,  blNumber, e);
        }
        return null;
    }
}
