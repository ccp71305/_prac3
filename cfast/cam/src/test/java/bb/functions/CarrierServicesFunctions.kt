package bb.functions

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object CarrierServicesFunctions {

    fun findAll(): Array<CarrierServiceAutocomplete> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/network/carrier/service-autocomplete")
                .`as`(Array<CarrierServiceAutocomplete>::class.java)
    }

    fun findByCarrier(carrierId: Int): Array<CarrierService> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/network/carrier/service?participantid=$carrierId")
                .`as`(Array<CarrierService>::class.java)
    }

    fun findByService(serviceId: Int): CarrierService {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/network/carrier/service/$serviceId")
                .`as`(CarrierService::class.java)
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class CarrierServiceAutocomplete {
        var serviceId: Int? = null
        var carrierId: Int? = null
        var serviceName: String? = null
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ServicePort {
        var serviceId: Int? = null
        var countryId: Int = 0
        var locationId: Int = 0
        var direction: String? = null
        var portOrder: Int = 0
        var transitTime: Int = 0
        var continent: String? = null
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class CarrierService {
        var id: Int = 0
        var name: String? = null
        var carrierParticipantId: Int = 0

        var ports: List<ServicePort>? = null
    }

}