package bb

import bb.functions.CustomerFunctions
import com.inttra.mercury.cam.customer.model.Customer
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import java.util.concurrent.TimeUnit
import java.util.stream.Collectors.toList

object JasCsvCustomerImport {
    val basePath = "C:\\Users\\ibo001\\Documents\\cfast-customer-2-load--18-09-2018\\"
    val file = "USACustomersCreated2018.txt"


    @JvmStatic
    fun main(args: Array<String>) {
        RestAssured.baseURI = "https://api.inttra.com/"
        RestAssured.defaultParser = Parser.JSON

        val customers = CustomerFunctions.parseJasCsvFile(basePath + file)

        var count = 0
        customers.subList(count, customers.size)
                .chunked(32)
                .forEach {
                    val processedCounts = it.parallelStream()
                            .map(this::processCustomer)
                            .collect(toList())
                    count += processedCounts.sum()
                    drop(customers.size, count)
                }

    }

    private fun drop(size: Int, count: Int) {
        print(">>>>>>>>> Start drop $count/$size")
        print("")
        TimeUnit.SECONDS.sleep(1)
        print("")
        TimeUnit.SECONDS.sleep(1)
        print("")
        TimeUnit.SECONDS.sleep(1)
        print("")
        TimeUnit.SECONDS.sleep(1)
        print("")
        TimeUnit.SECONDS.sleep(1)
        println()
        println(">>>>>>>> End drop")
    }

    private fun processCustomer(it: Customer): Int {
        var i = 0
        CustomerFunctions.resolveAlias(it.alias) {
            if (extract().response().statusCode == 200) {
                val customer = extract().body().`as`(Customer::class.java)
                println("Resolved! ${customer.alias}")
            } else {
                println("No such customer: ${it.alias}.")
                CustomerFunctions.submitCustomer(it) {
                    if (extract().response().statusCode == 200) {
                        val saved = extract().body().`as`(Customer::class.java)
                        println("Saved customer ${it.alias} -> ${saved.customerKey}.")
                    } else {
                        println("Error saving customer ${it.alias}: " + extract().body().asString())
                    }
                }
            }
            i++
        }
        return i
    }
}
