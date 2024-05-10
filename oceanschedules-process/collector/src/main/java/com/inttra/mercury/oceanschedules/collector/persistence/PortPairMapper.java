package com.inttra.mercury.oceanschedules.collector.persistence;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.sql.Date;


public interface PortPairMapper {


    @Update("UPDATE OceanSchedules.CarrierPortPair " +
            "SET processStatus = #{processStatus}, errorMessage = #{errorMessage},processDate=#{currentDate},responseStatus=#{responseStatus} " +
            " WHERE id = #{id}")
    int updatePortPair(@Param("id") Integer id, @Param("processStatus") String processStatus, @Param("errorMessage") String errorMessage,@Param("currentDate") Date currentDate,@Param("responseStatus") String responseStatus );

}