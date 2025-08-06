package com.inttra.mercury.oceanschedules.persistence.portpair;

import com.inttra.mercury.oceanschedules.persistence.portpair.model.PortPair;
import com.inttra.mercury.oceanschedules.persistence.serviceenablement.ServiceEnablement;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Set;

public interface PortPairMapper {

    @Select("SELECT id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, " +
            " createdDate, createdBy, lastModifiedDate, lastModifiedBy, " +
            " requestPayload, processDate, processStatus, errorMessage " +
            "FROM OceanSchedules.CarrierPortPair ")
    @Results(id = "CarrierPortPairResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "scac", property = "scac"),
            @Result(column = "loadPortUnCode", property = "loadPortUnCode"),
            @Result(column = "destinationPortUnCode", property = "destinationPortUnCode"),
            @Result(column = "supportedByCarrier", property = "supportedByCarrier"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "requestPayload", property = "requestPayload"),
            @Result(column = "processDate", property = "processDate"),
            @Result(column = "processStatus", property = "processStatus"),
            @Result(column = "errorMessage", property = "errorMessage")
    })
    List<PortPair> selectAll();

    
    @SelectProvider(type = PortPairSQLBuilder.class, method = "buildPortPairSearchQuery")
    @ResultMap("CarrierPortPairResult")
    List<PortPair> select(@Param("scac") String scac, @Param("loadPortUnCode") String loadPortUnCode,
                          @Param("destinationPortUnCode") String destinationPortUnCode, @Param("supportedByCarrier") Boolean supportedByCarrier);


    @Select("SELECT id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, " +
            " createdDate, createdBy, lastModifiedDate, lastModifiedBy, " +
            " requestPayload, processDate, processStatus, errorMessage " +
            "FROM OceanSchedules.CarrierPortPair " +
            "WHERE id = #{id} ")
    @ResultMap("CarrierPortPairResult")
    PortPair selectById(@Param("id") Integer id);


    @Insert("INSERT INTO OceanSchedules.CarrierPortPair ( " + 
            "id, scac, loadPortUnCode, destinationPortUnCode, " +
            "supportedByCarrier, createdDate, createdBy, lastModifiedDate, lastModifiedBy, " +
            "requestPayload, processDate, processStatus, errorMessage ) " +
            "VALUES (#{id}, #{scac}, #{loadPortUnCode}, #{destinationPortUnCode}, #{supportedByCarrier}, " +
            "CURRENT_TIMESTAMP, #{createdBy}, CURRENT_TIMESTAMP, #{lastModifiedBy}, " +
            "#{requestPayload}, #{processDate}, #{processStatus}, #{errorMessage}) ")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertPortPair(PortPair portPair);


    @Update("UPDATE OceanSchedules.CarrierPortPair SET supportedByCarrier = #{supportedByCarrier}, " +
            "lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateSupportedByCarrier(PortPair portPair);

    @Update("UPDATE OceanSchedules.CarrierPortPair SET requestPayload = #{requestPayload}, " +
            "lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateRequestPayload(PortPair portPair);

    @Delete("DELETE FROM OceanSchedules.CarrierPortPair " +
            "WHERE id = #{id}")
    int delete(@Param("id") Integer id);
    @Select("SELECT  distinct (scac) FROM OceanSchedules.CarrierPortPair where scac is not null and scac != ''")
    Set<String> selectUniqueScacsFromPortpair();

   @Select("SELECT id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy,tokenCount,tokenInterval, tokenIntervalUnit " +
            "FROM OceanSchedules.ServiceEnablement ")
    List<ServiceEnablement> getServiceEnablements();
    @Insert("INSERT INTO OceanSchedules.ServiceEnablement (id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy,tokenCount,tokenInterval, tokenIntervalUnit) " +
            " VALUES (null, #{externalServiceName}, #{application}, #{enabledFlag}, #{description}, #{createdDate}, #{createdBy}, #{lastModifiedDate}, #{lastModifiedBy}, #{tokenCount}, #{tokenInterval}, #{tokenIntervalUnit}) ")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addServiceEnablement(ServiceEnablement serviceEnablement);
    @Update("UPDATE OceanSchedules.ServiceEnablement SET externalServiceName = #{externalServiceName}, application = #{application} , enabledFlag = #{enabledFlag} , description = #{description} , lastModifiedDate = #{lastModifiedDate} ,lastModifiedBy = #{lastModifiedBy} ,tokenCount = #{tokenCount},tokenInterval= #{tokenInterval} ,tokenIntervalUnit= #{tokenIntervalUnit} " +
            " WHERE id = #{id}")
    int updateServiceEnablement(ServiceEnablement serviceEnablement);
}
