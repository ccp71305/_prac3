package bb.functions

import com.inttra.mercury.cam.contract.model.Contract
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object ContractFunctions {

    fun save(contract: Contract) : Contract {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(contract)
                .`when`()
                .post("/cam/contracts")
                .then()
                .extract().body().`as`(Contract::class.java)
    }

    fun findAll() : Array<Contract> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/contracts")
                .`as`(Array<Contract>::class.java)
    }
}