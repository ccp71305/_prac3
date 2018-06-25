package bb.functions

import com.inttra.mercury.cam.customer.model.Customer
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object CustomerFunctions {

    fun save(customer: Customer) : Customer {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(customer)
                .`when`()
                .post("/cam/customers")
                .then()
                .extract().body().`as`(Customer::class.java)
    }
}