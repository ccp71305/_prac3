package bb.functions

import com.inttra.mercury.cam.customer.model.Address
import com.inttra.mercury.cam.customer.model.Customer
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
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

    fun submitCustomer(customer: Customer, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(customer)
                .`when`()
                .post("/cam/customers")
                .then()
        then.apply(assertBlock)
    }

    fun resolveAlias(alias: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .log().ifValidationFails()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/customers/alias/$alias")
                .then()
        then.apply(assertBlock)
    }

    fun parseJasCsvFile(filePath: String): List<Customer> {
        val customers: ArrayList<Customer> = ArrayList()
        if (File(filePath).exists()) {
            val allLines = Files.readAllLines(Paths.get(filePath), Charsets.UTF_8)
            for (line in allLines) {
                val split = line.split("|")
                val name = split[0]
                val address1 = split[1]
                val address2 = split[2]
                val city = split[3]
                val sub = split[4]
                val hq = "yes" == split[5]
                val country = split[7]
                val alias = split[10]

                val customer = Customer()
                customer.alias = alias.trim()
                customer.name = name.trim()
                customer.address = Address()
                customer.address.street1 = address1.trim()
                customer.address.street2 = address2.trim()
                customer.address.city = city.trim()
                customer.address.subdivision = sub.trim()
                customer.address.country = country.trim()
                customer.isGlobalParent = hq
                customers.add(customer)
            }
        } else {
            println("File not found $filePath.")
        }
        return customers
    }
}