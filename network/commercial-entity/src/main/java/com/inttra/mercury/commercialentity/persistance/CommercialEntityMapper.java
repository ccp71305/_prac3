package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CommercialEntityMapper {

    @Select({
	    "SELECT ce.id, ce.companyLegalName, ce.enterpriseCode, ce.taxId, ce.status, ce.additionalInfo, ce.createdBy, ce.createdOn, ce.updatedBy, ce.updatedOn",
	    "FROM CommercialEntity ce",
	    "WHERE ce.id = #{id}"
    })
    @Results(id = "commercialEntityResult", value = {
	    @Result(column = "id", property = "id", id = true),
	    @Result(column = "companyLegalName", property = "companyLegalName"),
	    @Result(column = "enterpriseCode", property = "enterpriseCode"),
	    @Result(column = "taxId", property = "taxId"),
	    @Result(column = "status", property = "status"),
	    @Result(column = "additionalInfo", property = "additionalInfo"),
	    @Result(column = "createdBy", property = "createdBy"),
	    @Result(column = "createdOn", property = "createdOn"),
	    @Result(column = "updatedBy", property = "updatedBy"),
	    @Result(column = "updatedOn", property = "updatedOn"),
	    @Result(property = "addresses", column = "id", javaType = List.class,
		    many = @Many(select = "getCommercialEntityAddresses")),
	    @Result(property = "contacts", column = "id", javaType = List.class,
		    many = @Many(select = "getCommercialEntityContacts")),
	    @Result(property = "networkParticipants", column = "id", javaType = List.class,
		    many = @Many(select = "getCommercialEntityNetworkParticipants")),
	    @Result(property = "contracts", column = "id", javaType = List.class,
		    many = @Many(select = "getCommercialEntityContracts"))
    })
    CommercialEntity getCommercialEntity(@Param("id") Integer id);

    @Select("<script>"
		    + "SELECT DISTINCT ce.id, ce.companyLegalName, ce.enterpriseCode, ce.taxId, ce.status, ce.additionalInfo, ce.createdBy, ce.createdOn, ce.updatedBy, ce.updatedOn "
            + "FROM CommercialEntity ce "
            + "<if test='inttraCompanyId != null'>"
            + "INNER JOIN CommercialEntityNetworkParticipantMap cenpm ON ce.id = cenpm.commercialEntityId "
            + "INNER JOIN NetworkParticipant np ON np.Id = cenpm.networkParticipantId AND np.inttraCompanyId = #{inttraCompanyId} "
            + "</if>"
            + "<if test='country != null or city != null'>"
            + "INNER JOIN CommercialEntityAddressMap ceam ON ce.id = ceam.commercialEntityId "
			+ "INNER JOIN CommercialEntityAddress cea ON cea.id = ceam.addressId AND UPPER(cea.addressType) = 'BILLING' "
            + "</if>"
            + "<where>"
			+ "<if test='companyLegalName != null and companyLegalName != \"\"'>UPPER(ce.companyLegalName) LIKE CONCAT('%', UPPER(#{companyLegalName}), '%') </if>"
			+ "<if test='country != null and country != \"\"'>AND UPPER(cea.country) = UPPER(#{country}) </if>"
			+ "<if test='city != null and city != \"\"'>AND UPPER(cea.city) LIKE CONCAT('%', UPPER(#{city}), '%') </if>"
            + "</where>"
            + "</script>")
    @ResultMap("commercialEntityResult")
    List<CommercialEntity> searchCommercialEntity(@Param("inttraCompanyId") Integer inttraCompanyId,
                                                  @Param("companyLegalName") String companyLegalName,
                                                  @Param("country") String country,
                                                  @Param("city") String city);

   @Select("<script>"
		    + "SELECT ce.id, ce.companyLegalName, ce.enterpriseCode, ce.taxId, ce.status, ce.additionalInfo, ce.createdBy, ce.createdOn, ce.updatedBy, ce.updatedOn "
			+ "FROM CommercialEntity ce "
			+ "<where>"
			+ "<if test='commercialEntityIds != null and !commercialEntityIds.isEmpty()'>"
			+ "ce.id IN "
			+ "<foreach item='id' collection='commercialEntityIds' open='(' separator=',' close=')'>"
			+ "#{id}"
			+ "</foreach>"
			+ "</if>"
			+ "</where>"
			+ "</script>")
    @ResultMap("commercialEntityResult")
	List<CommercialEntity> exportCommercialEntities(@Param("commercialEntityIds") List<Integer> commercialEntityIds);

									  
	    @Select("<script>"
		    + "SELECT DISTINCT cect.id, cect.contractNumber, cect.contractName, cect.startDate, cect.endDate, cect.contractStatus, cect.createdBy, cect.createdOn, cect.updatedBy, cect.updatedOn "
		    + "FROM CommercialEntityContract cect "
		    + "<where>"
		    + "<if test='contractNameOrNumber != null and contractNameOrNumber != \"\"'>(UPPER(cect.contractName) LIKE CONCAT('%', UPPER(#{contractNameOrNumber}), '%') OR UPPER(cect.contractNumber) LIKE CONCAT('%', UPPER(#{contractNameOrNumber}), '%')) </if>"
		    + "</where>"
		    + "</script>")
	    @ResultMap("commercialEntityContractResult")
	    List<CommercialEntityContract> searchContracts(@Param("contractNameOrNumber") String contractNameOrNumber);

    @Insert({
	    "INSERT INTO CommercialEntity",
	    "(companyLegalName, enterpriseCode, taxId, status, additionalInfo, createdBy, createdOn, updatedBy, updatedOn)",
	    "VALUES (#{companyLegalName}, #{enterpriseCode}, #{taxId}, #{status}, #{additionalInfo},",
	    "#{createdBy}, #{createdOn}, #{updatedBy}, #{updatedOn})"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCommercialEntity(CommercialEntity commercialEntity);

    @Update({
	    "UPDATE CommercialEntity",
	    "SET companyLegalName = #{companyLegalName},",
	    "enterpriseCode = #{enterpriseCode},",
	    "taxId = #{taxId},",
	    "status = #{status},",
	    "additionalInfo = #{additionalInfo},",
	    "updatedBy = #{updatedBy},",
	    "updatedOn = #{updatedOn}",
	    "WHERE id = #{id}"
    })
    void updateCommercialEntity(CommercialEntity commercialEntity);

    @Insert({
	    "INSERT INTO CommercialEntityAddress",
	    "(street, city, stateProvinceSubdivision, postalCode, country, addressType, isPrimary, createdBy, createdOn, updatedBy, updatedOn)",
	    "VALUES (#{street}, #{city}, #{stateProvinceSubdivision}, #{postalCode}, #{country}, #{addressType},",
	    "#{isPrimary}, #{createdBy}, #{createdOn}, #{updatedBy}, #{updatedOn})"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCommercialEntityAddress(CommercialEntityAddress address);

    @Insert({
	    "INSERT INTO CommercialEntityContact",
	    "(contactName, contactEmail, contactType, isPrimary, createdBy, createdOn, updatedBy, updatedOn)",
	    "VALUES (#{contactName}, #{contactEmail}, #{contactType}, #{isPrimary}, #{createdBy}, #{createdOn}, #{updatedBy}, #{updatedOn})"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCommercialEntityContact(CommercialEntityContact contact);

	@Insert({
	    "INSERT INTO CommercialEntityContract",
	    "(contractNumber, contractName, startDate, endDate, contractStatus, createdBy, createdOn, updatedBy, updatedOn)",
	    "VALUES (#{contractNumber}, #{contractName}, #{startDate}, #{endDate}, #{contractStatus},",
	    "#{createdBy}, #{createdOn}, #{updatedBy}, #{updatedOn})"
	})
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insertCommercialEntityContract(CommercialEntityContract contract);

	@Update({
	    "UPDATE CommercialEntityContract",
	    "SET contractNumber = #{contractNumber},",
	    "contractName = #{contractName},",
	    "startDate = #{startDate},",
	    "endDate = #{endDate},",
	    "contractStatus = #{contractStatus},",
	    "updatedBy = #{updatedBy},",
	    "updatedOn = #{updatedOn}",
	    "WHERE id = #{id}"
	})
	void updateCommercialEntityContract(CommercialEntityContract contract);

    @Insert({
	    "INSERT INTO CommercialEntityAddressMap",
	    "(commercialEntityId, addressId, createdBy, createdOn)",
	    "VALUES (#{commercialEntityId}, #{addressId}, #{createdBy}, #{createdOn})"
    })
    void insertCommercialEntityAddressMap(@Param("commercialEntityId") Integer commercialEntityId,
					  @Param("addressId") Integer addressId,
					  @Param("createdBy") String createdBy,
                      @Param("createdOn") Date createdOn);

    @Insert({
	    "INSERT INTO CommercialEntityContactMap",
	    "(commercialEntityId, contactId, createdBy, createdOn)",
	    "VALUES (#{commercialEntityId}, #{contactId}, #{createdBy}, #{createdOn})"
    })
    void insertCommercialEntityContactMap(@Param("commercialEntityId") Integer commercialEntityId,
					  @Param("contactId") Integer contactId,
					  @Param("createdBy") String createdBy,
                      @Param("createdOn") Date createdOn);

	@Delete({
	    "DELETE FROM CommercialEntityAddressMap WHERE commercialEntityId = #{commercialEntityId} AND addressId = #{addressId}"
	})
	void deleteCommercialEntityAddressMap(@Param("commercialEntityId") Integer commercialEntityId, @Param("addressId") Integer addressId);

	@Delete({
	    "DELETE FROM CommercialEntityContactMap WHERE commercialEntityId = #{commercialEntityId} AND contactId = #{contactId}"
	})
	void deleteCommercialEntityContactMap(@Param("commercialEntityId") Integer commercialEntityId, @Param("contactId") Integer contactId);

    @Insert({
	    "<script>",
	    "INSERT INTO CommercialEntityNetworkParticipantMap",
	    "(commercialEntityId, networkParticipantId, createdBy, createdOn)",
	    "VALUES",
	    "<foreach item='networkParticipant' collection='commercialEntity.networkParticipants' separator=','>",
	    "(#{commercialEntityId}, #{networkParticipant.id}, #{createdBy}, #{createdOn})",
	    "</foreach>",
	    "</script>"
    })
    void mapCompanies(@Param("commercialEntityId") Integer commercialEntityId,
		      @Param("commercialEntity") CommercialEntity commercialEntity, @Param("createdBy") String createdBy, @Param("createdOn") Date createdOn);

    @Insert({
	    "<script>",
	    "INSERT INTO CommercialEntityContractMap",
	    "(commercialEntityId, contractId, createdBy, createdOn)",
	    "VALUES",
	    "<foreach item='contract' collection='commercialEntity.contracts' separator=','>",
	    "(#{commercialEntityId}, #{contract.id}, #{createdBy}, #{createdOn})",
	    "</foreach>",
	    "</script>"
    })
    void mapContracts(@Param("commercialEntityId") Integer commercialEntityId,
		      @Param("commercialEntity") CommercialEntity commercialEntity, @Param("createdBy") String createdBy, @Param("createdOn") Date createdOn);

    @Delete({
	    "DELETE FROM CommercialEntityNetworkParticipantMap",
	    "WHERE commercialEntityId = #{commercialEntityId}",
	    "AND networkParticipantId = #{networkParticipantId}"
    })
    void demapCompanies(@Param("commercialEntityId") Integer commercialEntityId,
		      @Param("networkParticipantId") Integer networkParticipantId);

    @Delete({
	    "DELETE FROM CommercialEntityContractMap",
	    "WHERE commercialEntityId = #{commercialEntityId}",
	    "AND contractId = #{contractId}"
    })
    void demapContracts(@Param("commercialEntityId") Integer commercialEntityId,
		      @Param("contractId") Integer contractId);

    @Select({
	    "SELECT commercialEntityId",
	    "FROM CommercialEntityNetworkParticipantMap",
	    "WHERE networkParticipantId = #{networkParticipantId}"
    })
    List<Integer> getMappedCommercialEntityIdsByNetworkParticipantId(@Param("networkParticipantId") Integer networkParticipantId);

    @Select({
	    "SELECT commercialEntityId",
	    "FROM CommercialEntityContractMap",
	    "WHERE contractId = #{contractId}"
    })
    List<Integer> getMappedCommercialEntityIdsByContractId(@Param("contractId") Integer contractId);

    @Select({
	    "SELECT cea.id, cea.street, cea.city, cea.stateProvinceSubdivision, cea.postalCode, cea.country, cea.addressType,",
	    "cea.isPrimary, cea.createdBy, cea.createdOn, cea.updatedBy, cea.updatedOn",
	    "FROM CommercialEntityAddress cea",
	    "INNER JOIN CommercialEntityAddressMap ceam ON cea.id = ceam.addressId",
	    "WHERE ceam.commercialEntityId = #{commercialEntityId}"
    })
    @Results(id = "commercialEntityAddressResult", value = {
	    @Result(column = "id", property = "id", id = true),
	    @Result(column = "street", property = "street"),
	    @Result(column = "city", property = "city"),
	    @Result(column = "stateProvinceSubdivision", property = "stateProvinceSubdivision"),
	    @Result(column = "postalCode", property = "postalCode"),
	    @Result(column = "country", property = "country"),
	    @Result(column = "addressType", property = "addressType"),
	    @Result(column = "isPrimary", property = "isPrimary"),
	    @Result(column = "createdBy", property = "createdBy"),
	    @Result(column = "createdOn", property = "createdOn"),
	    @Result(column = "updatedBy", property = "updatedBy"),
	    @Result(column = "updatedOn", property = "updatedOn")
    })
    List<CommercialEntityAddress> getCommercialEntityAddresses(@Param("commercialEntityId") Integer commercialEntityId);

    @Select({
	    "SELECT cec.id, cec.contactName, cec.contactEmail, cec.contactType, cec.isPrimary, cec.createdBy, cec.createdOn, cec.updatedBy, cec.updatedOn",
	    "FROM CommercialEntityContact cec",
	    "INNER JOIN CommercialEntityContactMap cecm ON cec.id = cecm.contactId",
	    "WHERE cecm.commercialEntityId = #{commercialEntityId}"
    })
    @Results(id = "commercialEntityContactResult", value = {
	    @Result(column = "id", property = "id", id = true),
	    @Result(column = "contactName", property = "contactName"),
	    @Result(column = "contactEmail", property = "contactEmail"),
	    @Result(column = "contactType", property = "contactType"),
	    @Result(column = "isPrimary", property = "isPrimary"),
	    @Result(column = "createdBy", property = "createdBy"),
	    @Result(column = "createdOn", property = "createdOn"),
	    @Result(column = "updatedBy", property = "updatedBy"),
	    @Result(column = "updatedOn", property = "updatedOn")
    })
    List<CommercialEntityContact> getCommercialEntityContacts(@Param("commercialEntityId") Integer commercialEntityId);

    @Select({
	    "SELECT np.Id, np.inttraCompanyId, np.globalId, np.name, np.name1, np.name2, np.registered, np.headquarter, np.globalParentId, np.status,",
	    "np.createdDate, np.createdBy, np.lastModifiedDate, np.lastModifiedBy",
	    "FROM NetworkParticipant np",
	    "INNER JOIN CommercialEntityNetworkParticipantMap cenpm ON np.Id = cenpm.networkParticipantId",
	    "WHERE cenpm.commercialEntityId = #{commercialEntityId}"
    })
    @Results(id = "commercialEntityNetworkParticipantResult", value = {
	    @Result(column = "Id", property = "id", id = true),
	    @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
	    @Result(column = "globalId", property = "globalId"),
	    @Result(column = "name", property = "name"),
	    @Result(column = "name1", property = "name1"),
	    @Result(column = "name2", property = "name2"),
	    @Result(column = "registered", property = "registered"),
	    @Result(column = "headquarter", property = "headquarter"),
	    @Result(column = "globalParentId", property = "globalParentId"),
	    @Result(property = "address", column = "Id", javaType = List.class,
		    many = @Many(select = "getCommercialEntityNetworkParticipantAddresses")),
	    @Result(column = "status", property = "status"),
	    @Result(column = "createdDate", property = "createdDateUtc"),
	    @Result(column = "createdBy", property = "createdBy"),
	    @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
	    @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<NetworkParticipant> getCommercialEntityNetworkParticipants(@Param("commercialEntityId") Integer commercialEntityId);

    @Select({
	    "SELECT a.Id, a.NetworkParticipantId, a.type, a.street1, a.street2, a.street3, a.postalCode, a.city,",
	    "a.subdivision, a.country, a.latitude, a.longitude, a.geoLocationId, a.url, a.lastModifiedDate, a.lastModifiedBy",
	    "FROM Address a",
	    "WHERE a.NetworkParticipantId = #{networkParticipantId}"
    })
    @Results(id = "commercialEntityNetworkParticipantAddressResult", value = {
	    @Result(column = "Id", property = "id", id = true),
	    @Result(column = "NetworkParticipantId", property = "networkParticipantId"),
	    @Result(column = "type", property = "type"),
	    @Result(column = "street1", property = "street1"),
	    @Result(column = "street2", property = "street2"),
	    @Result(column = "street3", property = "street3"),
	    @Result(column = "postalCode", property = "postalCode"),
	    @Result(column = "city", property = "city"),
	    @Result(column = "subdivision", property = "subdivision"),
	    @Result(column = "country", property = "country"),
	    @Result(column = "latitude", property = "latitude"),
	    @Result(column = "longitude", property = "longitude"),
	    @Result(column = "geoLocationId", property = "geoLocationId"),
	    @Result(column = "url", property = "url"),
	    @Result(column = "lastModifiedDate", property = "lastModifiedDateUtc"),
	    @Result(column = "lastModifiedBy", property = "lastModifiedBy")
    })
    List<Address> getCommercialEntityNetworkParticipantAddresses(@Param("networkParticipantId") Integer networkParticipantId);

    @Select({
	    "SELECT cect.id, cect.contractNumber, cect.contractName, cect.startDate, cect.endDate, cect.contractStatus, cect.createdBy, cect.createdOn, cect.updatedBy, cect.updatedOn",
	    "FROM CommercialEntityContract cect",
	    "INNER JOIN CommercialEntityContractMap cectm ON cect.id = cectm.contractId",
	    "WHERE cectm.commercialEntityId = #{commercialEntityId}"
    })
    @Results(id = "commercialEntityContractResult", value = {
	    @Result(column = "id", property = "id", id = true),
	    @Result(column = "contractNumber", property = "contractNumber"),
	    @Result(column = "contractName", property = "contractName"),
	    @Result(column = "startDate", property = "startDate"),
	    @Result(column = "endDate", property = "endDate"),
	    @Result(column = "contractStatus", property = "contractStatus"),
	    @Result(column = "createdBy", property = "createdBy"),
	    @Result(column = "createdOn", property = "createdOn"),
	    @Result(column = "updatedBy", property = "updatedBy"),
	    @Result(column = "updatedOn", property = "updatedOn")
    })
    List<CommercialEntityContract> getCommercialEntityContracts(@Param("commercialEntityId") Integer commercialEntityId);

    @Select({
	    "SELECT COUNT(*) FROM CommercialEntityContract",
	    "WHERE UPPER(contractNumber) = UPPER(#{contractNumber})"
    })
    Long countCommercialEntityContractsByContractNumber(@Param("contractNumber") String contractNumber);

    @Select({
	    "SELECT COUNT(*) FROM CommercialEntityContract",
	    "WHERE UPPER(contractNumber) = UPPER(#{contractNumber})",
	    "AND id != #{contractId}"
    })
    Long countCommercialEntityContractsByContractNumberExcludingId(@Param("contractNumber") String contractNumber,
	    @Param("contractId") Integer contractId);

    @Select({
	    "SELECT cect.id, cect.contractNumber, cect.contractName, cect.startDate, cect.endDate, cect.contractStatus, cect.createdBy, cect.createdOn, cect.updatedBy, cect.updatedOn",
	    "FROM CommercialEntityContract cect",
	    "WHERE cect.id = #{id}"
    })
    @ResultMap("commercialEntityContractResult")
    CommercialEntityContract getCommercialEntityContractById(@Param("id") Integer id);

    @Update({
	    "UPDATE CommercialEntityAddress",
	    "SET street = #{street},",
	    "city = #{city},",
	    "stateProvinceSubdivision = #{stateProvinceSubdivision},",
	    "postalCode = #{postalCode},",
	    "country = #{country},",
	    "addressType = #{addressType},",
	    "isPrimary = #{isPrimary},",
	    "updatedBy = #{updatedBy},",
	    "updatedOn = #{updatedOn}",
	    "WHERE id = #{id}"
    })
    void updateCommercialEntityAddress(CommercialEntityAddress address);

    @Delete({
	    "DELETE FROM CommercialEntityAddress WHERE id = #{id}"
    })
    void deleteCommercialEntityAddress(@Param("id") Integer addressId);

    @Update({
	    "UPDATE CommercialEntityContact",
	    "SET contactName = #{contactName},",
	    "contactEmail = #{contactEmail},",
	    "contactType = #{contactType},",
	    "isPrimary = #{isPrimary},",
	    "updatedBy = #{updatedBy},",
	    "updatedOn = #{updatedOn}",
	    "WHERE id = #{id}"
    })
    void updateCommercialEntityContact(CommercialEntityContact contact);

    @Delete({
	    "DELETE FROM CommercialEntityContact WHERE id = #{id}"
    })
    void deleteCommercialEntityContact(@Param("id") Integer contactId);

	@Delete({
	    "DELETE FROM CommercialEntityContractMap WHERE commercialEntityId = #{commercialEntityId}"
	})
	void deleteCommercialEntityContractMapByCommercialEntityId(@Param("commercialEntityId") Integer commercialEntityId);

	@Delete({
	    "DELETE FROM CommercialEntityNetworkParticipantMap WHERE commercialEntityId = #{commercialEntityId}"
	})
	void deleteCommercialEntityParticipantMapByCommercialEntityId(@Param("commercialEntityId") Integer commercialEntityId);

}





