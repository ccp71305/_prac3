package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarrierServiceMapper {

    List<CarrierService> getCarrierServices(@Param("carrierParticipantId") int carrierParticipantId);

    CarrierService getCarrierServiceById(@Param("id") int id);

    List<CarrierService> getCarrierServicesByTradeLane(@Param("carrierParticipantId") int carrierParticipantId,
                                                       @Param("from") Continent from, @Param("to") Continent to);

    List<CarrierService> getCarrierServiceByName(@Param("carrierParticipantId") Integer carrierParticipantId,
                                           @Param("serviceName") String serviceName);

    List<CarrierService> getCarrierServicesByPorts(@Param("loadLocationId") int loadLocationId,
                                                   @Param("dischargeLocationId") int dischargeLocationId,
                                                   @Param("carrierParticipantId") Integer carrierParticipantId);
}
