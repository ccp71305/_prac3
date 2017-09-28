package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CarrierServiceMapper {

    List<CarrierService> getCarrierServices(@Param("carrierParticipantId") int carrierParticipantId);

    CarrierService getServiceById(@Param("id") int id);

    List<CarrierService> getServicesByTradeLane(@Param("carrierParticipantId") int carrierParticipantId,
                                                @Param("from") Continent from, @Param("to") Continent to);
}
