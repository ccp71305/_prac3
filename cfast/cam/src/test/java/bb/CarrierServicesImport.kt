package bb

import bb.functions.CarrierServicesFunctions
import bb.functions.GeographyFunctions
import com.inttra.mercury.cam.forecast.validator.PortValidator
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.FileInputStream
import java.util.*

object CarrierServicesImport {
    val basePath = "C:\\Users\\ibo001\\Documents\\Carrier Services\\incremental"
//
//    val file = "Maersk_Service_incremental.xlsx"
//    val scac = "MAEU"
//    val carrierId = 120
//////
//
//    val file = "CMA-CGM_Service incremental.xlsx"
//    val scac = "CMDU"
//    val carrierId = 124
//
//    val file = "EVERGREEN Service Incremental.xlsx"
//    val scac = "EGLV"
//    val carrierId = 170

////
//
//    val file = "Hamburg_Sud_service Incremental.xlsx"
//    val scac = "SUDU"
//    val carrierId = 121
//
//    val file = "MSC-Service Incremental.xlsx"
//    val scac = "MSCU"
//    val carrierId = 125
//
//    val file = "ONE_Service incremental.xlsx"
//    val scac = "ONEY"
//    val carrierId = 1425
    //
    val file = "ZIM_Service incremental.xlsx"
    val scac = "ZIMU"
    val carrierId = 172

//    val file = "APL_Service Incremental.xlsx"
//    val scac = "APLU"
//    val carrierId = 175


    var serviceId = 677
    val formatter = DataFormatter()
    val validatePorts = true

    @JvmStatic
    fun main(args: Array<String>) {
        RestAssured.baseURI = "https://api-alpha.inttra.com/"
        RestAssured.defaultParser = Parser.JSON

        val inputStream = FileInputStream(basePath + "/" + file)
        val workbook = WorkbookFactory.create(inputStream)
        val sheet = workbook.getSheetAt(0)

        val serviceNameIdx = colIdx(sheet, "Service name")
        val unlocIdx = colIdx(sheet, "UNLOCODE")
        val portIdIdx = colIdx(sheet, "Location ID")
        val transitIdx = colIdx(sheet, "Transit")
        val directionIdx = colIdx(sheet, "Direction")
        val orderOfPortsIdx = colIdx(sheet, "Order of ports")

        val map = TreeMap<String, ArrayList<ServicePort>>()
        sheet.forEachIndexed loop@{ index, row ->
            if (index != 0) {
                val serviceName = str(row, serviceNameIdx)
                val portId = str(row, portIdIdx)
                if (serviceName.isBlank() || portId.startsWith("#N/A")) {
                    return@loop
                }
                if (portId.isBlank()) {
                    println("Port blank line ${row.rowNum}")
                }
                val element = ServicePort(portId.toInt())
                element.unloc = str(row, unlocIdx)
                if (element.unloc!!.startsWith("#N/A")) {
                    return@loop
                }
                element.transitTime = if (!str(row, transitIdx).isBlank()) str(row, transitIdx).toInt() else -1
                element.direction = if (!str(row, directionIdx).isBlank()) str(row, directionIdx) else "X"

                val geo = GeographyFunctions.findByUnloc(element.unloc!!)
                element.countryId = geo.first().countryId

                val portOrderSrt = str(row, orderOfPortsIdx)
                if (portOrderSrt.isBlank()) {
                    println("Port order blank line ${row.rowNum}")
                }
                element.portOrder = portOrderSrt.toInt()

                if (map.containsKey(serviceName)) {
                    map.get(serviceName)!!.add(element)
                } else {
                    map.put(serviceName, arrayListOf(element))
                }
            }
        }

        println("Total services in file: " + map.size)


        val findAll = CarrierServicesFunctions.findByCarrier(carrierId)
        findAll.forEach { service ->
            service.name = service.name!!.replace("\u00A0", " ").replace("\u2013", "-")
        }
        println("Total services in prod: " + findAll.size)

        if (validatePorts) {
            println("Validating")
            map.values.flatten().map {
                Pair(it.unloc, it.locationId)
            }.distinct().forEach {
                val geos = GeographyFunctions.findByUnloc(it.first!!)
                if (geos.isEmpty()) {
                    println("ERROR Not found geo ${it.first}")
                } else {
                    val geography = geos.first()
                    if (geography.locationId != it.second) {
                        println("ERROR Unloc ${it.first} is not ${it.second}, but ${geography.locationId}")
                    }
                    if (!PortValidator().isSeaPort(geography)) {
                        println("ERROR ${geography.unLocode} is not a seaport.")
                    }
                }
            }
            println("Done validation.")
        }

        map.forEach {
            val serviceName = it.key
            val serviceCode = serviceName.split(" ").first()
            val portsNew = it.value
            val dupPortOrders = portsNew.size - portsNew.map { p -> p.portOrder }.distinct().size != 0
            val found = findAll.filter { service ->
                service.name!! == serviceName
            }
            if (found.size > 1) {
                println("Conflict '$serviceName' with existing: ")
                found.forEach {
                    analyze(it, portsNew, dupPortOrders)
                }
            }
            if (found.isEmpty()) {
                println("New service '$serviceName' with #${portsNew.size} ports. "
                        + (if (dupPortOrders) "Ports order duplicated." else ">>OK!"))
                val similar = findAll.filter { service -> service.name!!.contains(serviceCode) }
                if (similar.isNotEmpty()) {
                    println("\t Similar ${similar.map { it.name }.joinToString(", ", "'", "'")}")
                }
            }
            if (found.size == 1) {
                println("1 to 1 Match.")
                analyze(found.first(), portsNew, dupPortOrders)
            }
        }


        map.forEach { serviceName, servicePorts ->
            println("INSERT INTO CarrierService (id, name, carrierParticipantId) VALUES ($serviceId, '$serviceName', @carrier);")
            servicePorts.forEach { port ->
                println("INSERT INTO CarrierServicePort (serviceId, countryId, locationId, direction, portOrder, transitTime) VALUES ($serviceId, ${port.countryId}, ${port.locationId}, '${port.direction}', ${port.portOrder}, ${port.transitTime});")
            }
            serviceId++
        }

    }

    private fun analyze(service: CarrierServicesFunctions.CarrierService, portsNew: ArrayList<ServicePort>, firstPortsCount: Boolean) {
        print("\t " + service.id + "> " + service.name + " ")
        val existingService = CarrierServicesFunctions.findByService(service.id)
        if (existingService.ports!!.size != portsNew.size) {
            print("Ports count is different. ${existingService.ports!!.size} vs ${portsNew.size}. ")
            val s = portsNew.filter { p1 -> existingService.ports!!.map { port -> port.locationId }.contains(p1.locationId) }.size
            print("New ports contains $s of old. ")
            print(if (firstPortsCount) "Ports order duplicated. " else ">>OK!")
        } else {
            existingService.ports!!.forEachIndexed { index, servicePort ->
                val portNew = portsNew.get(index)
                if (portNew.locationId != servicePort.locationId) {
                    print("diff port ${portNew.locationId} vs ${servicePort.locationId}. ")
                }
            }
        }
        println()
    }

    private fun str(row: Row, cellIdx: Int): String {
        return formatter.formatCellValue(row.getCell(cellIdx)).trim()
                .replace("\u00A0", " ")
                .replace("\u2013", "-")
    }

    private fun colIdx(sheet: Sheet, prefix: String): Int {
        return sheet.first().filter { col ->
            col.stringCellValue.toUpperCase().contains(prefix.toUpperCase())
        }.first().columnIndex
    }

    data class ServicePort(val locationId: Int = 0) {
        var serviceId: Int? = null
        var countryId: Int = 0
        var direction: String? = null
        var portOrder: Int = 0
        var transitTime: Int = 0
        var continent: String? = null
        var unloc: String? = null
    }
}
