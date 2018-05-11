package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.carrierservice.model.ServiceByPortsPredicate;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarrierServiceMapper {

    List<CarrierService> getAllCarrierServices();

    List<CarrierService> getCarrierServices(@Param("carrierParticipantId") int carrierParticipantId);

    CarrierService getCarrierServiceById(@Param("id") int id);

    List<CarrierService> getCarrierServicesByTradeLane(@Param("carrierParticipantId") int carrierParticipantId,
                                                       @Param("from") Continent from, @Param("to") Continent to);

    List<CarrierService> getCarrierServiceByName(@Param("carrierParticipantId") Integer carrierParticipantId,
                                                 @Param("serviceName") String serviceName);

    List<CarrierService> getCarrierServicesByPorts(ServiceByPortsPredicate predicate);
}
