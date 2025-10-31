package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.geography.model.Continent;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface TestDataMapper {

    @Insert({
            "INSERT IGNORE INTO CountryContinents (countryId, continentCode) VALUES (#{countryId}, #{continentCode})" })
    void setupCountryToContinent(@Param("countryId") int countryId, @Param("continentCode") Continent continent);

    @Insert({
            "INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES (#{id}, #{name}, #{carrierParticipantId})" })
    void insert(CarrierService service);

    @Insert({ "INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime)",
            "VALUES (#{serviceId}, #{countryId}, #{locationId}, #{direction}, #{portOrder}, #{transitTime})" })
    void insertPort(ServicePort servicePort);

    @Delete({ "DELETE FROM CarrierService" })
    void truncateServices();

    @Delete({ "DELETE FROM CarrierServicePort" })
    void truncatePorts();
}
