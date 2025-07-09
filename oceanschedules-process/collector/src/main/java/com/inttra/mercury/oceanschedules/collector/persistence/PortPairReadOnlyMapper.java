package com.inttra.mercury.oceanschedules.collector.persistence;

import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.ServiceEnablement;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.sql.Date;
import java.util.List;

public interface PortPairReadOnlyMapper {


    @Select("<script>" +
            "SELECT id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, createdDate, createdBy, lastModifiedDate, lastModifiedBy,requestPayload " +
            "FROM OceanSchedules.CarrierPortPair " +
            "where requestPayload is not null and (processDate is null OR processDate &lt; #{currentDate}) and supportedByCarrier =1 and scac in " +
            "<foreach item='item' index='index' collection='scacs'" +
            " open='(' separator=',' close=')'>" +
            " #{item}" +
            "</foreach>" +
            "order by processDate asc"+
            "</script>")
    @Results(value = {
            @Result(column = "id", property = "id"),
            @Result(column = "scac", property = "scac"),
            @Result(column = "loadPortUnCode", property = "loadPortUnCode"),
            @Result(column = "destinationPortUnCode", property = "destinationPortUnCode"),
            @Result(column = "supportedByCarrier", property = "supportedByCarrier"),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "requestPayload", property = "requestPayload")

    })
    List<PortPair> collectPortPairs(@Param("scacs") List<String> scacs,@Param("currentDate") java.sql.Date currentDate);

    @Select("Select enabledFlag from OceanSchedules.ServiceEnablement where externalServiceName=#{externalServiceName}")
    Boolean isEnabled(@Param("externalServiceName") String externalServiceName);



    @Select("<script>" +
            "SELECT id, scac, loadPortUnCode, destinationPortUnCode, supportedByCarrier, createdDate, createdBy, lastModifiedDate, lastModifiedBy,requestPayload,responseStatus " +
            "FROM OceanSchedules.CarrierPortPair " +
            "where requestPayload is not null and responseStatus in " +
            "<foreach item='item' index='index' collection='errorCodes'" +
            " open='(' separator=',' close=')'>" +
            " #{item}" +
            "</foreach>" +
            "and supportedByCarrier =1 and scac in " +
            "<foreach item='item' index='index' collection='scacs'" +
            " open='(' separator=',' close=')'>" +
            " #{item}" +
            "</foreach>" +
            "</script>")
    @Results(value = {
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
            @Result(column = "responseStatus", property = "responseStatus")
    })
    List<PortPair> collectRetryPortPairs(@Param("scacs") List<String> scacs,@Param("errorCodes") List<String> errorCodes);
    @Select("Select id,externalServiceName,application,enabledFlag,description,createdDate,createdBy,lastModifiedDate,lastModifiedBy,tokenCount,tokenInterval,tokenIntervalUnit from OceanSchedules.ServiceEnablement where externalServiceName=#{externalServiceName}")
    ServiceEnablement getServiceEnablement(String externalServiceName);
}