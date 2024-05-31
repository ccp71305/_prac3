package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

import static com.inttra.mercury.connections.persistence.mapper.CarrierConnectionsSQLBuilder.CARRIER_CONNECTION_REQUEST_COLUMNS;

public interface CarrierConnectionMapper {

    // Get Minimal NetworkParticipant Details
    @Select("SELECT np.Id, np.inttraCompanyId, np.globalId, np.name, np.name1, np.name2, np.registered, np.headquarter, " +
            " np.globalParentId, np.status, np.createdDate, np.createdBy, np.lastModifiedDate, np.lastModifiedBy FROM " +
            " Network.NetworkParticipant np WHERE np.status = 'Active' AND " +
                // Exclude all the Networks Participants which has customer country as excluded countries.
                // And Connection Rules Enabled (if disabled all countries are applied)
            "     (NOT EXISTS " +
            "          ( SELECT 1 FROM ParticipantAttributes pa INNER JOIN Country c ON pa.name = 'CARRIER_CONNECTION_RULE_EXCLUDED_COUNTRY' " +
            "            AND c.Id = CAST(pa.value AS UNSIGNED) WHERE c.standardName = #{customerRegisteredCountry, jdbcType=VARCHAR} " +
            "            AND np.Id = pa.networkParticipantId " +
            "            AND IFNULL(Network.udf_getNetworkParticipantAttribute(np.Id, 'REQUIRES_LOA'), 'true') = 'true' " +
            "           )" +
            "     ) " +
            "       AND " +
                // Filter out only Carriers
            "    EXISTS (SELECT 1 FROM NetworkFunction nf WHERE nf.networkParticipantId = np.Id AND nf.functionCode " +
            "           IN ('Carrier_VO', 'Carrier_NVO')" +
            "           ) ORDER BY np.name")
    @Results(id = "MinimalNetworkParticipantResult", value = {
            @Result(column = "Id", property = "id", id = true),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "globalId", property = "globalId"),
            @Result(column = "name", property = "name"),
            @Result(column = "name1", property = "name1"),
            @Result(column = "name2", property = "name2"),
            @Result(column = "registered", property = "registered", javaType = Boolean.class),
            @Result(column = "globalParentId", property = "globalParentId"),
            @Result(column = "status", property = "status"),
            @Result(column = "createdDate", property = "createdDateUtc"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<NetworkParticipant> getAvailableCarriers(@Param("customerRegisteredCountry") String customerRegisteredCountry);


    @Select("SELECT id, file, fileName, fileSize, createdBy, createdDt, lastModifiedBy, lastModifiedDt " +
            " FROM Network.CarrierConnection_LOAFile where id = #{id, jdbcType=NUMERIC}")
    @Results(id = "LOAFileResult", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "file", property = "file"),
            @Result(column = "fileName", property = "fileName"),
            @Result(column = "fileSize", property = "fileSize"),
            @Result(column = "createdBy", property = "createdBy"),
            @Result(column = "createdDt", property = "createdDate"),
            @Result(column = "lastModifiedBy", property = "lastModifiedBy"),
            @Result(column = "lastModifiedDt", property = "lastModifiedDate")
    })
    LOAFile getLOAFile(@Param("id") int id);

    @Insert(" INSERT INTO Network.CarrierConnection_LOAFile " +
            " (file, fileName, fileSize, createdBy, lastModifiedBy) " +
            " VALUES " +
            " (#{loaFile.file, jdbcType=BLOB}, #{loaFile.fileName, jdbcType=VARCHAR}, #{loaFile.fileSize, jdbcType=NUMERIC}, " +
            " #{loaFile.createdBy, jdbcType=VARCHAR}, #{loaFile.lastModifiedBy, jdbcType=VARCHAR})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertLoaFile(@Param("loaFile") LOAFile loaFile);

    @Update("UPDATE Network.CarrierConnection_LOAFile " +
            " SET file=#{loaFile.file, jdbcType=BLOB}, fileName=#{loaFile.fileName, jdbcType=VARCHAR}, " +
            " fileSize=#{loaFile.fileSize, jdbcType=NUMERIC}, " +
            " lastModifiedBy=#{loaFile.lastModifiedBy, jdbcType=VARCHAR}, lastModifiedDt=CURRENT_TIMESTAMP WHERE id= #{loaFile.id, jdbcType=NUMERIC}")
    void updateLoaFile(@Param("loaFile") LOAFile loaFile);

    @Delete("DELETE FROM Network.CarrierConnection_LOAFile WHERE id=#{id, jdbcType=NUMERIC}")
    void deleteLoaFile(@Param("id") int id);


    @SelectProvider(type = CarrierConnectionsSQLBuilder.class, method = "buildGetCarrierConnectionByCustomerQuery")
    @Results(id = "carrierConnectionRequestResult", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "status", property = "status", javaType = ConnectionRequestStatus.class, one = @One(select = "getConnectionRequestStatus")),
            @Result(column = "customerNetworkParticipantId", property = "customerNetworkParticipantId"),
            @Result(column = "customerNetworkParticipantId", property = "customerInfo", javaType = CompanyInfo.class, one = @One(select = "getCompanyInfo")),
            @Result(column = "carrierNetworkParticipantId", property = "carrierNetworkParticipantId"),
            @Result(column = "carrierNetworkParticipantId", property = "carrierInfo", javaType = CompanyInfo.class, one = @One(select = "getCompanyInfo")),
            @Result(column = "loaId", property = "loaId"),
            @Result(column = "loaId", property = "loaFile", javaType = LOAFile.class, one = @One(select = "getLOAFile")),
            @Result(column = "sendNotification", property = "sendNotification", javaType = Boolean.class),
            @Result(column = "notificationEmailAddresses", property = "notificationEmailAddressesAsString"),
            @Result(column = "auditTrailId", property = "auditTrailId"),
            @Result(column = "active", property = "active", javaType = Boolean.class),
            @Result(column = "connectionRuleId", property = "connectionRuleId"),
            @Result(column = "notifiedByInstanceId", property = "notifiedByInstanceId"),
            @Result(column = "timesCarrierNotified", property = "timesCarrierNotified"),
            @Result(column = "id", property = "fields", javaType = List.class, many = @Many(select = "getConnectionRequestDataFields")),
            @Result(column = "id", property = "modules", javaType = List.class, many = @Many(select = "getConnectionRequestModules")),
            @Result(column = "createdDate", property = "createdDate"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "id", property = "reasonIds", javaType = List.class, many = @Many(select = "getCarrierConnectionRequestStatusReasons")),
            @Result(column = "id", property = "mappingStatusReasons", javaType = List.class, many = @Many(select = "getConnectionStatusReasonDescriptions"))
    })
    List<CarrierConnectionRequest> getCarrierConnectionRequestsByCustomer(@Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantId,
                                                                          @Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                                          @Param("sortByFieldNames") List<String> sortByFieldNames,
                                                                          @Param("carrierName") String carrierName,
                                                                          @Param("status") String status,
                                                                          @Param("loaStatus") String loaStatus,
                                                                          @Param("sortOrder") String sortOrder,
                                                                          @Param("offset") int offset,
                                                                          @Param("batchSize") int batchSize);



    @SelectProvider(type = CarrierConnectionsSQLBuilder.class, method = "buildGetCarrierConnectionByCarrierQuery")
    @ResultMap("carrierConnectionRequestResult")
    List<CarrierConnectionRequest> getCarrierConnectionRequestsCarrier(@Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                                       @Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                                       @Param("status") String status,
                                                                       @Param("fromDate") LocalDate fromDate,
                                                                       @Param("toDate") LocalDate toDate,
                                                                       @Param("customerCountryName") String customerCountryName,
                                                                       @Param("sortByFieldNames") List<String> sortByFieldNames,
                                                                       @Param("sortOrder") String sortOrder,
                                                                       @Param("offset") int offset,
                                                                       @Param("batchSize") int batchSize);

    @Select("SELECT np.Id, np.name, np.inttraCompanyId, a.country , a.city, a.postalCode, a.subdivision, " +
            " Network.udf_getNetworkParticipantAddressAsString(np.id) address " +
            " FROM Network.NetworkParticipant np " +
            " INNER JOIN Network.Address a ON np.id = a.NetworkParticipantId " +
            " WHERE np.id = #{id} and a.`type`  = 'Primary' LIMIT 1")
    @Results(id = "companyInfoResults", value = {
            @Result(column = "Id", property = "networkParticipantId"),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "name", property = "companyName"),
            @Result(column = "country", property = "countryName"),
            @Result(column = "city", property = "cityName"),
            @Result(column = "postalCode", property = "postCode"),
            @Result(column = "subdivision", property = "subDivision"),
            @Result(column = "address", property = "address"),
            @Result(column = "Id", property = "companyFunctions", javaType = List.class, many = @Many(select = "getNetworkFunction"))
    })
    CompanyInfo getCompanyInfo(@Param("id") int networkParticipantId);


    @Select("SELECT functionCode FROM NetworkFunction nf WHERE nf.networkParticipantId = #{networkParticipantId} AND active = 1")
    List<String> getNetworkFunction(@Param("networkParticipantId") int networkParticipantId);

    @SelectProvider(type = CarrierConnectionsSQLBuilder.class, method = "buildGetCarrierConnectionByCustomerQueryForCount")
    int getCarrierConnectionRequestsCountByCustomer(@Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                    @Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                    @Param("carrierName") String carrierName,
                                                    @Param("status") String status,
                                                    @Param("loaStatus") String loaStatus);

    @SelectProvider(type = CarrierConnectionsSQLBuilder.class, method = "buildGetCarrierConnectionByCarrierQueryForCount")
    int getCarrierConnectionRequestsCountByCarrier(@Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                   @Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                   @Param("status") String status,
                                                   @Param("fromDate") LocalDate fromDate,
                                                   @Param("toDate") LocalDate toDate,
                                                   @Param("customerCountryName") String customerCountryName);

    @Select("SELECT "+ CARRIER_CONNECTION_REQUEST_COLUMNS +" FROM Network.CarrierConnection_Request ccr " +
            " WHERE id = #{id}")
    @ResultMap("carrierConnectionRequestResult")
    @Options(flushCache = Options.FlushCachePolicy.TRUE, useCache = false)
    CarrierConnectionRequest getCarrierConnectionRequestById(@Param("id") int id);

    @Select("SELECT "+ CARRIER_CONNECTION_REQUEST_COLUMNS + " FROM Network.CarrierConnection_Request ccr " +
            " WHERE customerNetworkParticipantId = #{customerNetworkParticipantId} and " +
            " carrierNetworkParticipantId = #{carrierNetworkParticipantId} and active = 1 LIMIT 1")
    @ResultMap("carrierConnectionRequestResult")
    CarrierConnectionRequest getCarrierConnectionRequestByPartnership(@Param("customerNetworkParticipantId") int customerNetworkParticipantId, @Param("carrierNetworkParticipantId") int carrierNetworkParticipantId);

    @Select("SELECT #{status, jdbcType=VARCHAR} AS status")
    @Results(id = "connectionRequestStatusResults", value = {
            @Result(column = "status", property = "type", javaType = ConnectionRequestStatusType.class)
    })
    ConnectionRequestStatus getConnectionRequestStatus(@Param("status") String status);


    @Select("SELECT distinct module FROM Network.CarrierConnection_Request_ServiceModule WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    List<ModuleType> getConnectionRequestModules(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Select("SELECT fieldName, customFieldId, displayName, fieldType, fieldValue FROM Network.CarrierConnection_Request_DataField" +
            " WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    @Results(id = "connectionReqDFields", value = {
            @Result(column = "fieldName", property = "fieldName"),
            @Result(column = "customFieldId", property = "customFieldId"),
            @Result(column = "displayName", property = "displayName"),
            @Result(column = "fieldType", property = "fieldType", javaType = DataFieldType.class),
            @Result(column = "fieldValue", property = "fieldValue")
    })
    List<DataField> getConnectionRequestDataFields(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);


    @Insert("INSERT INTO Network.CarrierConnection_Request (status, customerNetworkParticipantId, " +
            " carrierNetworkParticipantId, loaId, sendNotification, notificationEmailAddresses, " +
            " auditTrailId, active, connectionRuleId, createdDate, lastModifiedDate) " +
            " VALUES (#{ccRequest.status.type, jdbcType=VARCHAR}, #{ccRequest.customerNetworkParticipantId, jdbcType=NUMERIC}," +
            " #{ccRequest.carrierNetworkParticipantId, jdbcType=NUMERIC}, #{ccRequest.loaId, jdbcType=NUMERIC}, #{ccRequest.sendNotification, jdbcType=BOOLEAN}," +
            " #{ccRequest.notificationEmailAddressesAsString, jdbcType=VARCHAR}, #{ccRequest.auditTrailId, jdbcType=VARCHAR}, " +
            " #{ccRequest.active, jdbcType=BOOLEAN}, #{ccRequest.connectionRuleId, jdbcType=VARCHAR}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)")
    @Options(useGeneratedKeys = true, keyColumn = "id", keyProperty = "id")
    int insertCarrierConnectionRequest(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);

    @Update("UPDATE Network.CarrierConnection_Request SET status=#{ccRequest.status.type, jdbcType=VARCHAR}, " +
            " loaId=#{ccRequest.loaId, jdbcType=NUMERIC}, sendNotification=#{ccRequest.sendNotification, jdbcType=BOOLEAN}, " +
            " notificationEmailAddresses=#{ccRequest.notificationEmailAddressesAsString, jdbcType=VARCHAR}, " +
            " active=#{ccRequest.active, jdbcType=BOOLEAN}, lastModifiedDate=CURRENT_TIMESTAMP  WHERE id=#{ccRequest.id, jdbcType=NUMERIC}")
    void updateCarrierConnectionRequest(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);

    @Update(" UPDATE Network.CarrierConnection_Request SET status=#{status, jdbcType=VARCHAR},  lastModifiedDate=CURRENT_TIMESTAMP " +
            " WHERE id=#{carrierConnectionRequestId, jdbcType=NUMERIC}")
    void updateCarrierConnectionRequestStatus(@Param("carrierConnectionRequestId") int carrierConnectionRequestId, @Param("status") ConnectionRequestStatusType statusType);


    @Insert({
            "<script>",
                "INSERT INTO Network.CarrierConnection_Request_DataField (carrierconnection_request_id, fieldName, customFieldId, displayName, fieldType, fieldValue, createdDate) VALUES ",
                " <foreach item='dField' collection='ccRequest.fields' open='' separator=',' close=''>",
                    "(",
                        "#{ccRequest.id, jdbcType=NUMERIC}, #{dField.fieldName, jdbcType=VARCHAR}, " +
                                "#{dField.customFieldId, jdbcType=NUMERIC}, #{dField.displayName, jdbcType=VARCHAR}, " +
                                "  #{dField.fieldType, jdbcType=VARCHAR}, #{dField.fieldValue, jdbcType=VARCHAR}, CURRENT_TIMESTAMP " ,
                    ")",
                "</foreach>",
            "</script>",
    })
    void insertCarrierConnectionRequestDataFields(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);

    @Insert({
            "<script>",
            "INSERT INTO Network.CarrierConnection_Request_ServiceModule (carrierconnection_request_id, module, createdDate) VALUES ",
            " <foreach item='serviceModule' collection='ccRequest.modules' open='' separator=',' close=''>",
                "(",
                    "#{ccRequest.id, jdbcType=NUMERIC}, #{serviceModule, jdbcType=VARCHAR, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, CURRENT_TIMESTAMP " ,
                ")",
            "</foreach>",
            "</script>",
    })
    void insertCarrierConnectionRequestServiceModules(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);

    @Delete("DELETE FROM Network.CarrierConnection_Request_ServiceModule WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteServiceModuleForRequest(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Delete("DELETE FROM Network.CarrierConnection_Request_DataField WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteDataFieldsForRequest(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Select("SELECT ccms.status mappingStatus, ccms.legacy_status_id mappingStatusId, ccmsr.legacy_status_reason_id reasonId," +
            " ccmsr.reason_description reasonDescription FROM Network.CarrierConnection_Mapping_Status ccms INNER JOIN " +
            " Network.CarrierConnection_Mapping_Status_Reason ccmsr ON ccms.id  = ccmsr.status_id WHERE ccms.status = #{mappingStatus, jdbcType=VARCHAR}")
    List<StatusReason> getStatusReasonList(@Param("mappingStatus") String mappingStatus);

    @Delete("DELETE FROM Network.CarrierConnection_Request_Status_Reason WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteStatusReasonForRequest(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Insert({
            "<script>",
                " INSERT INTO Network.CarrierConnection_Request_Status_Reason (carrierconnection_request_id, reason_id, createdDate) VALUES ",
                " <foreach item='reasonId' collection='ccRequest.reasonIds' open='' separator=',' close=''>",
                    "(",
                        "#{ccRequest.id, jdbcType=NUMERIC}, #{reasonId, jdbcType=NUMERIC}, CURRENT_TIMESTAMP " ,
                    ")",
                "</foreach>",
            "</script>",
    })
    void insertCarrierConnectionRequestStatusReasons(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);


    @Select("SELECT DISTINCT ccr.carrierNetworkParticipantId  FROM Network.CarrierConnection_Request ccr " +
            " WHERE ccr.customerNetworkParticipantId = #{customerNetworkParticipantId, jdbcType=NUMERIC}")
    List<Integer> getExistingAssociatedCarrierNpIdList(@Param("customerNetworkParticipantId") int customerNetworkParticipantId);

    @Select("SELECT reason_id FROM Network.CarrierConnection_Request_Status_Reason ccrsr WHERE ccrsr.carrierconnection_request_id = #{carrierConnectionRequestId}")
    List<Integer> getCarrierConnectionRequestStatusReasons(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Select("SELECT DISTINCT msr.reason_description FROM Network.CarrierConnection_Mapping_Status_Reason msr INNER JOIN " +
            "Network.CarrierConnection_Request_Status_Reason rsr ON msr.id = rsr.reason_id " +
            "WHERE rsr.carrierconnection_request_id = #{carrierConnectionRequestId}")
    List<String> getConnectionStatusReasonDescriptions(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Update("UPDATE Network.CarrierConnection_Request " +
            "SET createdDate=#{ccRequest.createdDate, jdbcType=TIMESTAMP}, lastModifiedDate=#{ccRequest.lastModifiedDate, jdbcType=TIMESTAMP} WHERE id = #{ccRequest.id, jdbcType=NUMERIC} ")
    void updateAudit(@Param("ccRequest") CarrierConnectionRequest carrierConnectionRequest);

    @Delete("DELETE FROM Network.CarrierConnection_Request_Status_Reason WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteConnectionStatusReason(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Delete("DELETE FROM Network.CarrierConnection_Request_ServiceModule WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteConnectionServices(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Delete("DELETE FROM Network.CarrierConnection_Request_DataField WHERE carrierconnection_request_id = #{carrierConnectionRequestId}")
    void deleteConnectionDataFields(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);

    @Delete("DELETE FROM Network.CarrierConnection_LOAFile WHERE id=#{loaId}")
    void deleteConnectionLOA(@Param("loaId") int loaId);

    @Delete("DELETE FROM Network.CarrierConnection_Request WHERE id = #{carrierConnectionRequestId}")
    void deleteConnectionRequest(@Param("carrierConnectionRequestId") int carrierConnectionRequestId);
}
