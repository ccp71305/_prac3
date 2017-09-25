package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CarrierServiceMapper {
    @Results(id = "CarrierServiceBasicResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "carrierParticipantId", column = "carrierParticipantId")
    })
    @Select("SELECT id, name, carrierParticipantId  FROM CarrierService WHERE carrierParticipantId = #{carrierParticipantId}")
    List<CarrierService> getCarrierServices(@Param("carrierParticipantId") final int carrierParticipantId);

    @Results(id = "CarrierServiceFullResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "carrierParticipantId", column = "carrierParticipantId"),
            @Result(property = "ports", column = "id", javaType = List.class,
                    many = @Many(select = "getServicePorts"))
    })
    @Select("SELECT id, name, carrierParticipantId FROM CarrierService WHERE id = #{id}")
    CarrierService getServiceById(@Param("id") int id);

    @Select({"SELECT serviceId, locationId, direction, portOrder, transitTime",
            "FROM CarrierServicePort",
            "WHERE serviceId = #{serviceId}"})
    @Results(id="NetworkParticipantFunctionCodeResult", value = {
            @Result(column = "serviceId", property = "serviceId"),
            @Result(column = "locationId", property = "locationId"),
            @Result(column = "direction", property = "direction", javaType = Direction.class),
            @Result(column = "portOrder", property = "portOrder"),
            @Result(column = "transitTime", property = "transitTime"),
    })
    List<ServicePort> getServicePorts(@Param("serviceId") int serviceId);
}
