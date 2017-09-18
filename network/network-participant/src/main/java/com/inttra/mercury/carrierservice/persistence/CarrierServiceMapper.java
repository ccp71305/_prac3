package com.inttra.mercury.carrierservice.persistence;

import com.inttra.mercury.carrierservice.model.CarrierService;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CarrierServiceMapper {
    @Results(id = "CarrierServiceResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "networkParticipantId", column = "networkParticipantId")
    })
    @Select("SELECT * FROM CarrierService WHERE networkParticipantId = #{networkParticipantId}")
    List<CarrierService> getCarrierServices(@Param("networkParticipantId") final int networkParticipantId);
}
