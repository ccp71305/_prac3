package bb.tests.supply

import bb.BlackBoxRule
import bb.functions.ContractFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity
import com.inttra.mercury.cam.supply.model.SupplyBy
import com.inttra.mercury.cam.supply.model.SupplyDetails
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SupplyMultiWeekEditBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    private val supplyHeaderMapper = SupplyHeaderMapper()

    @Test
    fun `should save new supplies and update existing ones`() {
        //given
        ContractFunctions.save(createContract())
        val details = SupplyDetails.builder()
                .contractId("119|CONTRACT100|17600|18341")
                .tradeLane("EU-NA")
                .carrierParticipantId(171)
                .serviceId(1827)
                .supplyBy(SupplyBy.PORT)
                .build()
        val multiSupply1 = MultiSupply.builder()
                .details(details)
                .supplies(listOf(
                        RatedWeeklyQuantity(RateType.FAK, 4, 201811, 281269),
                        RatedWeeklyQuantity(RateType.FAK, 5, 201901, 281269)
                ))
                .build()
        val existingSupplies = SupplyFunctions.save(multiSupply1)
        val equivalentSupplies = SupplyFunctions.equivalent(
                supplyHeaderMapper.toHeader(existingSupplies.first()), 201801, 201908)
        assertThat(equivalentSupplies.size).isEqualTo(2)

        //when
        val multiSupply2 = MultiSupply.builder()
                .details(details)
                .supplies(listOf(
                        RatedWeeklyQuantity(RateType.FAK, 6, 201811, 281269),
                        RatedWeeklyQuantity(RateType.NAC, 7, 201812, 281269),
                        RatedWeeklyQuantity(RateType.FAK, 8, 201901, 281269),
                        RatedWeeklyQuantity(RateType.NAC, 9, 201902, 281269)
                ))
                .build()
        SupplyFunctions.save(multiSupply2)

        //then
        val suppliesInDB = SupplyFunctions.findByWeekRange(201810, 201903)
        suppliesInDB.toJson() shouldBe """
        [{
            "uniqueId": "5",
            "globalParticipantId": 119,
            "yearAndWeek": 201902,
            "details": {
                "carrierParticipantId": 171,
                "carrierName": "COSCO",
                "contractId": "119|CONTRACT100|17600|18341",
                "contractNumber": "CONTRACT100",
                "contractFrom": "2018-03-10",
                "contractUntil": "2020-03-20",
                "tradeLane": "EU-NA",
                "serviceId": 1827,
                "serviceName": "AWE1",
                "supplyBy": "PORT"
            },
            "rateType": "NAC",
            "teuQuantity": 9,
            "port": {
                "locationId": 281269,
                "unlocCode": "PAONX",
                "countryId": 2015,
                "locationName": "Colon",
                "subdivisionName": "Colón",
                "countryName": "PANAMA"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 1,
            "teuBooked": 0,
            "teuAllocated": 0
        },
        {
            "uniqueId": "1",
            "globalParticipantId": 119,
            "yearAndWeek": 201901,
            "details": {
                "carrierParticipantId": 171,
                "carrierName": "COSCO",
                "contractId": "119|CONTRACT100|17600|18341",
                "contractNumber": "CONTRACT100",
                "contractFrom": "2018-03-10",
                "contractUntil": "2020-03-20",
                "tradeLane": "EU-NA",
                "serviceId": 1827,
                "serviceName": "AWE1",
                "supplyBy": "PORT"
            },
            "rateType": "FAK",
            "teuQuantity": 8,
            "port": {
                "locationId": 281269,
                "unlocCode": "PAONX",
                "countryId": 2015,
                "locationName": "Colon",
                "subdivisionName": "Colón",
                "countryName": "PANAMA"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 2,
            "teuBooked": 0,
            "teuAllocated": 0
        },
        {
            "uniqueId": "0",
            "globalParticipantId": 119,
            "yearAndWeek": 201811,
            "details": {
                "carrierParticipantId": 171,
                "carrierName": "COSCO",
                "contractId": "119|CONTRACT100|17600|18341",
                "contractNumber": "CONTRACT100",
                "contractFrom": "2018-03-10",
                "contractUntil": "2020-03-20",
                "tradeLane": "EU-NA",
                "serviceId": 1827,
                "serviceName": "AWE1",
                "supplyBy": "PORT"
            },
            "rateType": "FAK",
            "teuQuantity": 6,
            "port": {
                "locationId": 281269,
                "unlocCode": "PAONX",
                "countryId": 2015,
                "locationName": "Colon",
                "subdivisionName": "Colón",
                "countryName": "PANAMA"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 2,
            "teuBooked": 0,
            "teuAllocated": 0
        },
        {
            "uniqueId": "3",
            "globalParticipantId": 119,
            "yearAndWeek": 201812,
            "details": {
                "carrierParticipantId": 171,
                "carrierName": "COSCO",
                "contractId": "119|CONTRACT100|17600|18341",
                "contractNumber": "CONTRACT100",
                "contractFrom": "2018-03-10",
                "contractUntil": "2020-03-20",
                "tradeLane": "EU-NA",
                "serviceId": 1827,
                "serviceName": "AWE1",
                "supplyBy": "PORT"
            },
            "rateType": "NAC",
            "teuQuantity": 7,
            "port": {
                "locationId": 281269,
                "unlocCode": "PAONX",
                "countryId": 2015,
                "locationName": "Colon",
                "subdivisionName": "Colón",
                "countryName": "PANAMA"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 1,
            "teuBooked": 0,
            "teuAllocated": 0
        }]
        """.trimIndent()
    }

    private fun createContract(): Contract {
        return """
        {
            "carrierParticipantId": 171,
            "contractNumber": "CONTRACT100",
            "effectiveFrom": "2018-03-10",
            "effectiveUntil": "2020-03-20",
            "mqcType": "CONTRACT",
            "contractLevelMqcs": "21",
            "commitments": [
                {
                    "rateType": "FAK",
                    "accounts": []
                }
            ]
        }
        """.fromJson(Contract::class.java)
    }
}